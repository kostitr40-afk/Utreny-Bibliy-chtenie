package com.example.data.seed

import android.content.Context

/** Short offline theses by chapter; not the full text of Lopukhin's commentary. */
object ChapterTheses {
    private class Thesis(val book: Int, val from: Int, val to: Int, val text: String)

    @Volatile
    private var cache: List<Thesis>? = null

    private fun load(context: Context): List<Thesis> {
        cache?.let { return it }
        return synchronized(this) {
            cache ?: runCatching {
                context.assets.open("chapter_theses_ru.tsv").bufferedReader(Charsets.UTF_8).useLines { lines ->
                    lines.mapNotNull { line ->
                        val p = line.split('\t')
                        if (p.size < 5) return@mapNotNull null
                        val book = p[0].toIntOrNull() ?: return@mapNotNull null
                        val from = p[1].toIntOrNull() ?: return@mapNotNull null
                        val to = p[2].toIntOrNull() ?: return@mapNotNull null
                        Thesis(book, from, to, "${p[3]}\n${p[4]}")
                    }.toList()
                }
            }.getOrDefault(emptyList()).also { cache = it }
        }
    }

    fun forChapter(context: Context, book: Int, chapter: Int): String =
        load(context).filter { it.book == book && chapter in it.from..it.to }
            .joinToString("\n\n") { it.text }
}
