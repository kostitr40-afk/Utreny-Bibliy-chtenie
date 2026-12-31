package com.example.data.seed

import android.content.Context
import com.example.data.db.BibleDao
import com.example.data.db.BibleTranslationEntity
import com.example.data.db.BibleVerseEntity
import java.io.BufferedInputStream
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.util.zip.GZIPInputStream

/**
 * Low-memory streaming loader for full Bibles bundled in app assets.
 * Format: `bookNumber\tchapter\tverse\ttext\n` (UTF-8).
 *
 * IMPORTANT: Android's AAPT2 automatically decompresses `.gz` files inside `assets/`
 * and strips the `.gz` extension during APK packaging. This loader therefore resolves
 * both `.tsv` and `.tsv.gz` names and auto-detects gzip magic bytes (0x1F, 0x8B) so
 * both full Russian and Ukrainian Bibles always load 100% offline on every device.
 */
object BundledBibleLoader {

    const val UK_TRANSLATION_ID = "uk_ohienko_full"
    const val RU_ASSET_NAME = "bible_ru_full.tsv.gz"
    const val UK_ASSET_NAME = "bible_uk_full.tsv.gz"
    const val EXTRA_RU_ASSET_NAME = "bible_extra_ru.tsv.gz"

    private const val BATCH_SIZE = 1000

    fun resolveAssetName(context: Context, assetName: String): String? {
        val list = runCatching { context.assets.list("")?.toSet() }.getOrNull() ?: return null
        val withoutGz = assetName.removeSuffix(".gz")
        val withGz = if (assetName.endsWith(".gz")) assetName else "$assetName.gz"
        return when {
            withoutGz in list -> withoutGz
            withGz in list -> withGz
            assetName in list -> assetName
            else -> null
        }
    }

    fun assetExists(context: Context, assetName: String): Boolean {
        return resolveAssetName(context, assetName) != null
    }

    private fun openPlainOrGzip(rawStream: InputStream): InputStream {
        val buffered = BufferedInputStream(rawStream, 16 * 1024)
        buffered.mark(2)
        val b1 = buffered.read()
        val b2 = buffered.read()
        buffered.reset()
        return if (b1 == 0x1F && b2 == 0x8B) {
            GZIPInputStream(buffered)
        } else {
            buffered
        }
    }

    suspend fun loadIntoDatabase(
        context: Context,
        dao: BibleDao,
        translation: BibleTranslationEntity,
        assetName: String,
        extraVerses: List<BibleVerseEntity> = emptyList(),
        onProgress: ((loadedCount: Int) -> Unit)? = null
    ): Int {
        val resolvedName = resolveAssetName(context, assetName)
            ?: error("Bundled Bible asset not found: $assetName")
        val books = EthiopianCanonCatalog.toEntities(translation.id)
        dao.resetTranslationShell(translation.copy(bookCount = books.size, verseCount = 0), books)

        val batch = ArrayList<BibleVerseEntity>(BATCH_SIZE)
        var totalCount = 0
        val loadedBooks = HashSet<Int>()

        context.assets.open(resolvedName).use { rawStream ->
            openPlainOrGzip(rawStream).use { dataStream ->
                BufferedReader(InputStreamReader(dataStream, Charsets.UTF_8), 16 * 1024).use { reader ->
                    var line = reader.readLine()
                    while (line != null) {
                        val firstTab = line.indexOf('\t')
                        val secondTab = if (firstTab > 0) line.indexOf('\t', firstTab + 1) else -1
                        val thirdTab = if (secondTab > 0) line.indexOf('\t', secondTab + 1) else -1
                        if (firstTab > 0 && secondTab > firstTab && thirdTab > secondTab) {
                            val bookNumber = line.substring(0, firstTab).toIntOrNull()
                            val chapter = line.substring(firstTab + 1, secondTab).toIntOrNull()
                            val verse = line.substring(secondTab + 1, thirdTab).toIntOrNull()
                            val text = line.substring(thirdTab + 1).trim()
                            if (bookNumber != null && chapter != null && verse != null && text.isNotEmpty()) {
                                loadedBooks.add(bookNumber)
                                batch.add(
                                    BibleVerseEntity(
                                        translationId = translation.id,
                                        bookNumber = bookNumber,
                                        chapter = chapter,
                                        verse = verse,
                                        text = text
                                    )
                                )
                                if (batch.size >= BATCH_SIZE) {
                                    dao.insertVerses(batch)
                                    totalCount += batch.size
                                    batch.clear()
                                    onProgress?.invoke(totalCount)
                                }
                            }
                        }
                        line = reader.readLine()
                    }
                }
            }
        }

        if (extraVerses.isNotEmpty()) {
            extraVerses.forEach { ev ->
                if (ev.bookNumber !in loadedBooks) {
                    batch.add(ev.copy(id = 0, translationId = translation.id))
                    if (batch.size >= BATCH_SIZE) {
                        dao.insertVerses(batch)
                        totalCount += batch.size
                        batch.clear()
                    }
                }
            }
        }

        if (batch.isNotEmpty()) {
            dao.insertVerses(batch)
            totalCount += batch.size
            batch.clear()
        }

        dao.updateTranslationStats(translation.id, books.size, totalCount)
        onProgress?.invoke(totalCount)
        return totalCount
    }

    /**
     * Seamlessly inserts or upgrades bundled Ethiopian & apocryphal books (e.g. 1 Enoch, Jubilees,
     * 2 Enoch, Gospel of Thomas, Gospel of Mary, Protoevangelium of James, Nicodemus, Peter)
     * inside an existing translation WITHOUT wiping bookmarks, notes, history, or read progress.
     */
    suspend fun upgradeExtraBooksIfMissing(
        context: Context,
        dao: BibleDao,
        translationId: String,
        assetName: String
    ): Int {
        val resolvedName = resolveAssetName(context, assetName) ?: return 0
        var upgradedBooks = 0
        var currentBook = -1
        val currentVerses = ArrayList<BibleVerseEntity>(256)

        suspend fun flushCurrentBook() {
            if (currentBook <= 0 || currentVerses.isEmpty()) return
            val existingCount = dao.getVerseCountForBook(translationId, currentBook)
            if (existingCount < currentVerses.size) {
                dao.deleteVersesForBook(translationId, currentBook)
                currentVerses.chunked(BATCH_SIZE).forEach { dao.insertVerses(it) }
                upgradedBooks++
            }
            currentVerses.clear()
        }

        context.assets.open(resolvedName).use { rawStream ->
            openPlainOrGzip(rawStream).use { dataStream ->
                BufferedReader(InputStreamReader(dataStream, Charsets.UTF_8), 16 * 1024).use { reader ->
                    var line = reader.readLine()
                    while (line != null) {
                        val firstTab = line.indexOf('\t')
                        val secondTab = if (firstTab > 0) line.indexOf('\t', firstTab + 1) else -1
                        val thirdTab = if (secondTab > 0) line.indexOf('\t', secondTab + 1) else -1
                        if (firstTab > 0 && secondTab > firstTab && thirdTab > secondTab) {
                            val bookNumber = line.substring(0, firstTab).toIntOrNull()
                            val chapter = line.substring(firstTab + 1, secondTab).toIntOrNull()
                            val verse = line.substring(secondTab + 1, thirdTab).toIntOrNull()
                            val text = line.substring(thirdTab + 1).trim()
                            if (bookNumber != null && chapter != null && verse != null && text.isNotEmpty()) {
                                if (currentBook != -1 && bookNumber != currentBook) {
                                    flushCurrentBook()
                                }
                                currentBook = bookNumber
                                currentVerses.add(
                                    BibleVerseEntity(
                                        translationId = translationId,
                                        bookNumber = bookNumber,
                                        chapter = chapter,
                                        verse = verse,
                                        text = text
                                    )
                                )
                            }
                        }
                        line = reader.readLine()
                    }
                }
            }
        }
        flushCurrentBook()
        return upgradedBooks
    }
}
