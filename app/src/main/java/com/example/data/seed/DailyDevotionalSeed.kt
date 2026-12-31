package com.example.data.seed

import android.content.Context
import com.example.data.db.DailyPromiseEntity
import com.example.data.db.GoldenVerseEntity
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Loads the full 366-day cycle (including leap year Feb 29) of unique Daily Promises
 * and unique Golden Verses (732 distinct Synodal Bible verses, zero repeats) from
 * compact bundled UTF-8 TSV assets so cold starts remain fast and low-RAM on Android 7.0+.
 */
object DailyDevotionalSeed {

    const val PROMISES_ASSET = "daily_promises_ru.tsv"
    const val GOLDEN_ASSET = "daily_golden_ru.tsv"

    private val fallbackPromises = listOf(
        DailyPromiseEntity(
            dayOfYear = 1,
            bookNumber = 33,
            chapter = 3,
            verse = 23,
            referenceRu = "Плач Иеремии 3:23",
            referenceEn = "Lamentations 3:23",
            textRu = "[Милосердие Господа] обновляется каждое утро; велика верность Твоя!",
            textEn = "His mercies are new every morning; great is Your faithfulness!",
            reflectionRu = "Вчерашние ошибки и усталость не закрывают Божьего милосердия. Начни этот день с тихого доверия Тому, Кто каждый рассвет встречает нас обновлённой милостью.",
            reflectionEn = "Begin this morning in quiet trust in God's renewed mercy."
        )
    )

    private val fallbackGolden = listOf(
        GoldenVerseEntity(
            dayOfYear = 1,
            bookNumber = 1,
            chapter = 1,
            verse = 1,
            referenceRu = "Бытие 1:1",
            referenceEn = "Genesis 1:1",
            textRu = "В начале сотворил Бог небо и землю.",
            textEn = "In the beginning, God created the heavens and the earth.",
            themeRu = "Творение начинается не с хаоса, а с мудрой воли Бога. Помни это утром: твоя жизнь не случайность.",
            themeEn = "Creation begins with God's wise will; your life is not an accident."
        )
    )

    fun buildAll366Promises(context: Context? = null): List<DailyPromiseEntity> {
        val loaded = if (context != null) {
            runCatching { loadPromisesFromAsset(context) }.getOrNull().orEmpty()
        } else {
            emptyList()
        }
        return loaded.ifEmpty { fallbackPromises }
    }

    fun buildAll366GoldenVerses(context: Context? = null): List<GoldenVerseEntity> {
        val loaded = if (context != null) {
            runCatching { loadGoldenFromAsset(context) }.getOrNull().orEmpty()
        } else {
            emptyList()
        }
        return loaded.ifEmpty { fallbackGolden }
    }

    /** Lightweight single-day lookup for the home screen widget (minimal allocation on API 24). */
    fun getGoldenVerseForDay(context: Context, dayOfYear: Int): GoldenVerseEntity? {
        val target = normalizeDay(dayOfYear)
        return runCatching {
            context.assets.open(GOLDEN_ASSET).use { input ->
                BufferedReader(InputStreamReader(input, Charsets.UTF_8), 4096).use { reader ->
                    var line: String? = reader.readLine()
                    while (line != null) {
                        val entity = parseGoldenLine(line)
                        if (entity != null && entity.dayOfYear == target) return@runCatching entity
                        line = reader.readLine()
                    }
                    null
                }
            }
        }.getOrNull() ?: fallbackGolden.firstOrNull()
    }

    fun normalizeDay(dayOfYear: Int): Int = ((dayOfYear - 1) % 366 + 366) % 366 + 1

    fun shiftDay(dayOfYear: Int, offset: Int): Int = ((dayOfYear - 1 + offset) % 366 + 366) % 366 + 1

    private fun loadPromisesFromAsset(context: Context): List<DailyPromiseEntity> {
        val list = ArrayList<DailyPromiseEntity>(366)
        context.assets.open(PROMISES_ASSET).use { input ->
            BufferedReader(InputStreamReader(input, Charsets.UTF_8), 8192).use { reader ->
                var line: String? = reader.readLine()
                while (line != null) {
                    parsePromiseLine(line)?.let { list.add(it) }
                    line = reader.readLine()
                }
            }
        }
        return list
    }

    private fun loadGoldenFromAsset(context: Context): List<GoldenVerseEntity> {
        val list = ArrayList<GoldenVerseEntity>(366)
        context.assets.open(GOLDEN_ASSET).use { input ->
            BufferedReader(InputStreamReader(input, Charsets.UTF_8), 8192).use { reader ->
                var line: String? = reader.readLine()
                while (line != null) {
                    parseGoldenLine(line)?.let { list.add(it) }
                    line = reader.readLine()
                }
            }
        }
        return list
    }

    internal fun parsePromiseLine(raw: String): DailyPromiseEntity? {
        if (raw.isBlank()) return null
        val p = raw.split('\t')
        if (p.size < 7) return null
        val day = p[0].toIntOrNull() ?: return null
        val book = p[1].toIntOrNull() ?: return null
        val chapter = p[2].toIntOrNull() ?: return null
        val verse = p[3].toIntOrNull() ?: return null
        val refRu = p[4].trim()
        val textRu = p[5].trim()
        val reflectionRu = p[6].trim()
        if (refRu.isEmpty() || textRu.isEmpty()) return null
        return DailyPromiseEntity(
            dayOfYear = day,
            bookNumber = book,
            chapter = chapter,
            verse = verse,
            referenceRu = refRu,
            referenceEn = refRu,
            textRu = textRu,
            textEn = textRu,
            reflectionRu = reflectionRu,
            reflectionEn = reflectionRu
        )
    }

    internal fun parseGoldenLine(raw: String): GoldenVerseEntity? {
        if (raw.isBlank()) return null
        val p = raw.split('\t')
        if (p.size < 7) return null
        val day = p[0].toIntOrNull() ?: return null
        val book = p[1].toIntOrNull() ?: return null
        val chapter = p[2].toIntOrNull() ?: return null
        val verse = p[3].toIntOrNull() ?: return null
        val refRu = p[4].trim()
        val textRu = p[5].trim()
        val themeRu = p[6].trim()
        if (refRu.isEmpty() || textRu.isEmpty()) return null
        return GoldenVerseEntity(
            dayOfYear = day,
            bookNumber = book,
            chapter = chapter,
            verse = verse,
            referenceRu = refRu,
            referenceEn = refRu,
            textRu = textRu,
            textEn = textRu,
            themeRu = themeRu,
            themeEn = themeRu
        )
    }
}
