package com.example.data.seed

import android.content.Context
import java.io.BufferedInputStream
import java.util.zip.GZIPInputStream

/**
 * Lopukhin's Explanatory Bible (MyBible module), read offline one chapter at a time.
 * Optimized for low-RAM Android 7.0+ devices:
 * - Buffered gzip streaming + early exit (all .bin files are sorted by chapter)
 * - Tiny single-chapter cache so tapping adjacent verses is instant with minimal memory.
 */
object Lopukhin {
    private class Entry(val from: Int, val to: Int, val text: String)

    @Volatile
    private var cachedBook: Int = -1
    @Volatile
    private var cachedChapter: Int = -1
    @Volatile
    private var cachedEntries: List<Entry> = emptyList()

    private fun loadChapter(context: Context, book: Int, chapter: Int): List<Entry> {
        if (cachedBook == book && cachedChapter == chapter) {
            return cachedEntries
        }
        val entries = runCatching {
            val list = ArrayList<Entry>()
            // ".bin" keeps AAPT from unpacking the file, so the APK stays small
            BufferedInputStream(context.assets.open("lopukhin/$book.bin"), 16 * 1024).use { buffered ->
                GZIPInputStream(buffered, 8 * 1024).bufferedReader(Charsets.UTF_8).use { reader ->
                    while (true) {
                        val line = reader.readLine() ?: break
                        val p = line.split('\t', limit = 4)
                        if (p.size < 4) continue
                        val rowChapter = p[0].toIntOrNull() ?: continue
                        if (rowChapter < chapter) continue
                        if (rowChapter > chapter) break // Files are sorted by chapter
                        val from = p[1].toIntOrNull() ?: continue
                        val to = p[2].toIntOrNull() ?: from
                        if (from == 0) continue
                        list.add(Entry(from, to, p[3]))
                    }
                }
            }
            list
        }.getOrDefault(emptyList())

        cachedBook = book
        cachedChapter = chapter
        cachedEntries = entries
        return entries
    }

    /**
     * Paragraphs for [verse]. When the verse has no note of its own, returns the closest
     * note above it in the chapter and says so. Empty list: nothing to show.
     */
    fun forVerse(context: Context, book: Int, chapter: Int, verse: Int): List<String> {
        val entries = loadChapter(context, book, chapter)
        if (entries.isEmpty()) return emptyList()

        var exact: String? = null
        var earlier: String? = null
        var earlierVerse = 0
        for (e in entries) {
            if (verse in e.from..e.to) {
                exact = if (exact == null) e.text else exact + "\\n" + e.text
            } else if (e.from < verse && e.from >= earlierVerse) {
                earlier = e.text
                earlierVerse = e.from
            }
        }
        val own = exact?.split("\\n")
        return own ?: earlier?.let {
            listOf("Отдельного толкования к стиху $verse нет. Ближайшее выше, к стиху $earlierVerse:") +
                it.split("\\n")
        } ?: emptyList()
    }
}
