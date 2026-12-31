package com.example.data.seed

data class PlanPassage(
    val bookNumber: Int,
    val startChapter: Int,
    val endChapter: Int
) {
    fun formatLabel(language: String): String {
        val bookName = EthiopianCanonCatalog.displayName(bookNumber, language)
        return if (startChapter == endChapter) {
            "$bookName $startChapter"
        } else {
            "$bookName $startChapter–$endChapter"
        }
    }
}

data class ReadingPlanDay(
    val dayNumber: Int,
    val passages: List<PlanPassage>
) {
    fun totalChapters(): Int = passages.sumOf { (it.endChapter - it.startChapter + 1).coerceAtLeast(1) }
}

data class ReadingPlanSpec(
    val id: String,
    val titleRu: String,
    val titleUk: String,
    val descriptionRu: String,
    val descriptionUk: String,
    val totalDays: Int,
    val approxChaptersPerDay: String,
    val days: List<ReadingPlanDay>
) {
    fun title(lang: String): String = if (lang == "uk") titleUk else titleRu
    fun description(lang: String): String = if (lang == "uk") descriptionUk else descriptionRu
}

/**
 * 100% offline, free Christian Bible reading plans mapped to our catalog IDs.
 * Every chapter uses the canonical 66-book chapter counts present in BOTH
 * the Russian Synodal Bible and the Ukrainian Ohienko Bible.
 */
object ReadingPlansCatalog {

    private val canonical66Books: List<Pair<Int, Int>> = listOf(
        // Old Testament (39 books, 929 chapters)
        1 to 50, 2 to 40, 3 to 27, 4 to 36, 5 to 34,
        6 to 24, 7 to 21, 8 to 4, 9 to 31, 10 to 24,
        11 to 22, 12 to 25, 13 to 29, 14 to 36, 17 to 10,
        18 to 13, 22 to 10, 30 to 42, 23 to 150, 24 to 31,
        27 to 12, 28 to 8, 31 to 66, 32 to 52, 33 to 5,
        36 to 48, 37 to 12, 38 to 14, 41 to 3, 39 to 9,
        42 to 1, 43 to 4, 40 to 7, 82 to 3, 83 to 3,
        84 to 3, 85 to 2, 86 to 14, 87 to 4,
        // New Testament (27 books, 260 chapters)
        47 to 28, 48 to 16, 49 to 24, 50 to 21, 51 to 28,
        52 to 16, 53 to 16, 54 to 13, 55 to 6, 56 to 6,
        57 to 4, 58 to 4, 59 to 5, 60 to 3, 61 to 6,
        62 to 4, 63 to 3, 64 to 1, 65 to 13, 71 to 5,
        66 to 5, 67 to 3, 68 to 5, 69 to 1, 70 to 1,
        72 to 1, 73 to 22
    )

    private val newTestamentBooks: List<Pair<Int, Int>> = canonical66Books.drop(39)

    private val gospelsBooks: List<Pair<Int, Int>> = listOf(
        47 to 28, // Matthew
        48 to 16, // Mark
        49 to 24, // Luke
        50 to 21  // John
    )

    val allPlans: List<ReadingPlanSpec> by lazy {
        listOf(
            buildGospels30(),
            buildPsalmsProverbs30(),
            buildNewTestament90(),
            buildBibleYear365()
        )
    }

    fun planById(id: String): ReadingPlanSpec? = allPlans.firstOrNull { it.id == id }

    private fun buildGospels30(): ReadingPlanSpec = ReadingPlanSpec(
        id = "gospels_30",
        titleRu = "Евангелия за 30 дней",
        titleUk = "Євангелія за 30 днів",
        descriptionRu = "Четыре Евангелия от Матфея до Иоанна спокойным шагом.",
        descriptionUk = "Чотири Євангелія від Матвія до Івана спокійним кроком.",
        totalDays = 30,
        approxChaptersPerDay = "~3 гл.",
        days = distributeBooksAcrossDays(gospelsBooks, 30)
    )

    private fun buildPsalmsProverbs30(): ReadingPlanSpec {
        val days = (1..30).map { day ->
            val psStart = (day - 1) * 5 + 1
            val psEnd = psStart + 4
            ReadingPlanDay(
                dayNumber = day,
                passages = listOf(
                    PlanPassage(bookNumber = 23, startChapter = psStart, endChapter = psEnd),
                    PlanPassage(bookNumber = 24, startChapter = day, endChapter = day)
                )
            )
        }
        return ReadingPlanSpec(
            id = "psalms_proverbs_30",
            titleRu = "Псалтирь и Притчи за 30 дней",
            titleUk = "Псалми та Приповісті за 30 днів",
            descriptionRu = "Каждый день по 5 псалмов и 1 главе мудрости из Притч.",
            descriptionUk = "Щодня по 5 псалмів та 1 розділу мудрості з Приповістей.",
            totalDays = 30,
            approxChaptersPerDay = "6 гл.",
            days = days
        )
    }

    private fun buildNewTestament90(): ReadingPlanSpec = ReadingPlanSpec(
        id = "new_testament_90",
        titleRu = "Новый Завет за 90 дней",
        titleUk = "Новий Завіт за 90 днів",
        descriptionRu = "Весь Новый Завет (260 глав) за три месяца.",
        descriptionUk = "Увесь Новий Завіт (260 розділів) за три місяці.",
        totalDays = 90,
        approxChaptersPerDay = "~3 гл.",
        days = distributeBooksAcrossDays(newTestamentBooks, 90)
    )

    private fun buildBibleYear365(): ReadingPlanSpec = ReadingPlanSpec(
        id = "bible_year_365",
        titleRu = "Вся Библия за год",
        titleUk = "Вся Біблія за рік",
        descriptionRu = "Все 66 книг (1 189 глав) на каждый день года.",
        descriptionUk = "Усі 66 книг (1 189 розділів) на кожен день року.",
        totalDays = 365,
        approxChaptersPerDay = "3–4 гл.",
        days = distributeBooksAcrossDays(canonical66Books, 365)
    )

    private fun distributeBooksAcrossDays(
        books: List<Pair<Int, Int>>,
        totalDays: Int
    ): List<ReadingPlanDay> {
        val flat = ArrayList<Pair<Int, Int>>(1200)
        books.forEach { (bookNum, chapterCount) ->
            for (ch in 1..chapterCount) {
                flat.add(bookNum to ch)
            }
        }
        val total = flat.size
        val base = total / totalDays
        val remainder = total % totalDays
        var cursor = 0
        return (1..totalDays).map { day ->
            val count = base + if (day <= remainder) 1 else 0
            val slice = flat.subList(cursor, (cursor + count).coerceAtMost(total))
            cursor += count
            ReadingPlanDay(dayNumber = day, passages = collapsePassages(slice))
        }
    }

    private fun collapsePassages(items: List<Pair<Int, Int>>): List<PlanPassage> {
        if (items.isEmpty()) return emptyList()
        val result = mutableListOf<PlanPassage>()
        var curBook = items.first().first
        var startCh = items.first().second
        var endCh = startCh
        for (i in 1 until items.size) {
            val (b, c) = items[i]
            if (b == curBook && c == endCh + 1) {
                endCh = c
            } else {
                result.add(PlanPassage(curBook, startCh, endCh))
                curBook = b
                startCh = c
                endCh = c
            }
        }
        result.add(PlanPassage(curBook, startCh, endCh))
        return result
    }
}
