package com.example.data.importer

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.db.BibleDao
import com.example.data.db.BibleTranslationEntity
import com.example.data.db.BibleVerseEntity
import com.example.data.seed.EthiopianCanonCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

sealed class ImportResult {
    data class Success(
        val translationName: String,
        val format: String,
        val verseCount: Int,
        val bookCount: Int
    ) : ImportResult()

    data class Error(val message: String) : ImportResult()
}

/**
 * Offline Bible importer supporting JSON, USFM, and SQLite files selected via SAF
 * (ACTION_OPEN_DOCUMENT). Replaces or adds a translation in Room without rebuilding the APK.
 */
class BibleImporter(
    private val context: Context,
    private val dao: BibleDao
) {

    suspend fun importFromUri(uri: Uri): ImportResult = withContext(Dispatchers.IO) {
        try {
            val fileName = resolveDisplayName(uri) ?: "imported_bible.json"
            val ext = fileName.substringAfterLast('.', "").lowercase()
            val id = "import_${UUID.randomUUID().toString().take(8)}"

            when (ext) {
                "json" -> importJson(uri, fileName, id)
                "usfm", "sfm", "txt" -> importUsfm(uri, fileName, id)
                "db", "sqlite", "sqlite3" -> importSqlite(uri, fileName, id)
                else -> {
                    // Sniff content if extension is unknown
                    val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: return@withContext ImportResult.Error("Не удалось прочитать выбранный файл.")
                    when {
                        text.trimStart().startsWith("{") || text.trimStart().startsWith("[") ->
                            parseJsonContent(text, fileName, id)
                        text.contains("\\id ") || text.contains("\\c ") ->
                            parseUsfmContent(text, fileName, id)
                        else -> ImportResult.Error(
                            "Неподдерживаемый формат ($ext). Используйте .json, .usfm или .sqlite/.db."
                        )
                    }
                }
            }
        } catch (e: Exception) {
            ImportResult.Error("Ошибка импорта: ${e.localizedMessage ?: "неизвестная ошибка"}")
        }
    }

    private suspend fun importJson(uri: Uri, fileName: String, translationId: String): ImportResult {
        val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            ?: return ImportResult.Error("Не удалось открыть JSON-файл.")
        return parseJsonContent(raw, fileName, translationId)
    }

    private suspend fun parseJsonContent(
        raw: String,
        fileName: String,
        translationId: String
    ): ImportResult {
        val trimmed = raw.trim()
        var translationName = fileName.substringBeforeLast('.')
        var language = "ru"
        var shortCode = "IMP"
        val verses = mutableListOf<BibleVerseEntity>()

        if (trimmed.startsWith("{")) {
            val root = JSONObject(trimmed)
            translationName = root.optString("name", translationName).ifBlank { translationName }
            language = root.optString("language", language).ifBlank { "ru" }
            shortCode = root.optString("shortCode", shortCode).ifBlank { "IMP" }

            val booksArray = root.optJSONArray("books")
            if (booksArray != null) {
                for (i in 0 until booksArray.length()) {
                    val bookObj = booksArray.getJSONObject(i)
                    val bookNumber = bookObj.optInt("bookNumber", 0).takeIf { it in 1..81 }
                        ?: EthiopianCanonCatalog.bookNumberForCode(bookObj.optString("code", ""))
                        ?: continue
                    val chaptersObj = bookObj.optJSONObject("chapters") ?: continue
                    val chapterKeys = chaptersObj.keys()
                    while (chapterKeys.hasNext()) {
                        val cKey = chapterKeys.next()
                        val chapterNum = cKey.toIntOrNull() ?: continue
                        val versesObj = chaptersObj.optJSONObject(cKey) ?: continue
                        val verseKeys = versesObj.keys()
                        while (verseKeys.hasNext()) {
                            val vKey = verseKeys.next()
                            val verseNum = vKey.toIntOrNull() ?: continue
                            val text = versesObj.optString(vKey, "").trim()
                            if (text.isNotEmpty()) {
                                verses.add(BibleVerseEntity(translationId = translationId, bookNumber = bookNumber, chapter = chapterNum, verse = verseNum, text = text))
                            }
                        }
                    }
                }
            }

            val flatVerses = root.optJSONArray("verses")
            if (flatVerses != null) {
                parseFlatVerseArray(flatVerses, translationId, verses)
            }
        } else if (trimmed.startsWith("[")) {
            parseFlatVerseArray(JSONArray(trimmed), translationId, verses)
        }

        if (verses.isEmpty()) {
            return ImportResult.Error("В JSON не найдены стихи. Проверьте структуру по инструкции импорта.")
        }

        return saveImportedTranslation(translationId, translationName, language, shortCode, "JSON", verses)
    }

    private fun parseFlatVerseArray(
        arr: JSONArray,
        translationId: String,
        target: MutableList<BibleVerseEntity>
    ) {
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val bookNum = obj.optInt("bookNumber", obj.optInt("book", 0))
                .takeIf { it in 1..81 }
                ?: EthiopianCanonCatalog.bookNumberForCode(obj.optString("code", ""))
                ?: continue
            val chapter = obj.optInt("chapter", 0)
            val verse = obj.optInt("verse", 0)
            val text = obj.optString("text", "").trim()
            if (chapter > 0 && verse > 0 && text.isNotEmpty()) {
                target.add(BibleVerseEntity(translationId = translationId, bookNumber = bookNum, chapter = chapter, verse = verse, text = text))
            }
        }
    }

    private suspend fun importUsfm(uri: Uri, fileName: String, translationId: String): ImportResult {
        val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            ?: return ImportResult.Error("Не удалось открыть USFM-файл.")
        return parseUsfmContent(raw, fileName, translationId)
    }

    private suspend fun parseUsfmContent(
        raw: String,
        fileName: String,
        translationId: String
    ): ImportResult {
        var currentBook = 23 // Default Psalms if no \id header is present
        var currentChapter = 1
        val verses = mutableListOf<BibleVerseEntity>()
        val verseRegex = Regex("""^\\v\s+(\d+)(?:-\d+)?\s+(.+)$""")

        raw.lineSequence().forEach { rawLine ->
            val line = rawLine.trim()
            when {
                line.startsWith("\\id ") -> {
                    val code = line.removePrefix("\\id ").trim().split(" ").firstOrNull().orEmpty()
                    EthiopianCanonCatalog.bookNumberForCode(code)?.let { currentBook = it }
                }
                line.startsWith("\\c ") -> {
                    val num = line.removePrefix("\\c ").trim().split(" ").firstOrNull()?.toIntOrNull()
                    if (num != null && num > 0) currentChapter = num
                }
                line.startsWith("\\v ") -> {
                    val match = verseRegex.find(line)
                    if (match != null) {
                        val vNum = match.groupValues[1].toIntOrNull()
                        val vText = match.groupValues[2].trim()
                        if (vNum != null && vText.isNotEmpty()) {
                            verses.add(
                                BibleVerseEntity(
                                    translationId = translationId,
                                    bookNumber = currentBook,
                                    chapter = currentChapter,
                                    verse = vNum,
                                    text = vText
                                )
                            )
                        }
                    }
                }
            }
        }

        if (verses.isEmpty()) {
            return ImportResult.Error("В файле USFM не найдены строки стихов (\\v).")
        }

        val name = fileName.substringBeforeLast('.')
        return saveImportedTranslation(translationId, name, "ru", "USFM", "USFM", verses)
    }

    private suspend fun importSqlite(uri: Uri, fileName: String, translationId: String): ImportResult {
        val tempFile = File(context.cacheDir, "import_${System.currentTimeMillis()}.db")
        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output -> input.copyTo(output) }
            } ?: return ImportResult.Error("Не удалось скопировать SQLite-файл.")

            val verses = mutableListOf<BibleVerseEntity>()
            val db = SQLiteDatabase.openDatabase(tempFile.path, null, SQLiteDatabase.OPEN_READONLY)
            db.use { sqlite ->
                val tableCandidates = listOf("verses", "bible_verses", "bible")
                val tableName = tableCandidates.firstOrNull { candidate ->
                    sqlite.rawQuery(
                        "SELECT name FROM sqlite_master WHERE type='table' AND name=?",
                        arrayOf(candidate)
                    ).use { it.moveToFirst() }
                } ?: return ImportResult.Error(
                    "В SQLite не найдена таблица verses / bible_verses / bible."
                )

                val cols = mutableSetOf<String>()
                sqlite.rawQuery("PRAGMA table_info($tableName)", null).use { c ->
                    while (c.moveToNext()) {
                        cols.add(c.getString(1).lowercase())
                    }
                }
                val bookCol = when {
                    "booknumber" in cols -> "bookNumber"
                    "book_number" in cols -> "book_number"
                    "book" in cols -> "book"
                    else -> return ImportResult.Error("Отсутствует колонка book / bookNumber в $tableName.")
                }

                sqlite.rawQuery(
                    "SELECT $bookCol, chapter, verse, text FROM $tableName",
                    null
                ).use { cursor ->
                    while (cursor.moveToNext()) {
                        val b = cursor.getInt(0)
                        val ch = cursor.getInt(1)
                        val vs = cursor.getInt(2)
                        val txt = cursor.getString(3)?.trim().orEmpty()
                        if (b in 1..81 && ch > 0 && vs > 0 && txt.isNotEmpty()) {
                            verses.add(
                                BibleVerseEntity(
                                    translationId = translationId,
                                    bookNumber = b,
                                    chapter = ch,
                                    verse = vs,
                                    text = txt
                                )
                            )
                        }
                    }
                }
            }

            if (verses.isEmpty()) {
                return ImportResult.Error("База SQLite не содержит совместимых стихов (1–81).")
            }

            val name = fileName.substringBeforeLast('.')
            return saveImportedTranslation(translationId, name, "ru", "SQL", "SQLITE", verses)
        } finally {
            runCatching { tempFile.delete() }
        }
    }

    private suspend fun saveImportedTranslation(
        id: String,
        name: String,
        language: String,
        shortCode: String,
        format: String,
        verses: List<BibleVerseEntity>
    ): ImportResult {
        val uniqueVerses = verses.distinctBy { Triple(it.bookNumber, it.chapter, it.verse) }
        val distinctBooks = uniqueVerses.map { it.bookNumber }.toSet().size

        dao.replaceTranslationContent(
            translation = BibleTranslationEntity(
                id = id,
                name = name,
                language = language,
                shortCode = shortCode.take(6).uppercase(),
                sourceFormat = format,
                bookCount = EthiopianCanonCatalog.allBooks.size,
                verseCount = uniqueVerses.size,
                isActive = true,
                importedAt = System.currentTimeMillis()
            ),
            books = EthiopianCanonCatalog.toEntities(id),
            verses = uniqueVerses
        )
        dao.setActiveTranslation(id)

        return ImportResult.Success(
            translationName = name,
            format = format,
            verseCount = uniqueVerses.size,
            bookCount = distinctBooks
        )
    }

    private fun resolveDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
        }.getOrNull()
    }
}
