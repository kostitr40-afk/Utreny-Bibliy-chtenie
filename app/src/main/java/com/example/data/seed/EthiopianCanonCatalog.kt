package com.example.data.seed

import com.example.data.db.BibleBookEntity

data class CanonBookSpec(
    val number: Int,
    val code: String,
    val nameRu: String,
    val nameEn: String,
    val testament: String,
    val category: String,
    val chapters: Int,
    val isExtendedCanon: Boolean = false
)

/**
 * Full 81-book canon of the Ethiopian Orthodox Tewahedo Church
 * (46 Old Testament + 35 New Testament, Broader Canon).
 */
object EthiopianCanonCatalog {

    val allBooks: List<CanonBookSpec> = listOf(
        // === ВЕТХИЙ ЗАВЕТ (46 книг) ===
        // Пятикнижие (Октейт)
        CanonBookSpec(1, "GEN", "Бытие", "Genesis", "OLD", "Пятикнижие", 50),
        CanonBookSpec(2, "EXO", "Исход", "Exodus", "OLD", "Пятикнижие", 40),
        CanonBookSpec(3, "LEV", "Левит", "Leviticus", "OLD", "Пятикнижие", 27),
        CanonBookSpec(4, "NUM", "Числа", "Numbers", "OLD", "Пятикнижие", 36),
        CanonBookSpec(5, "DEU", "Второзаконие", "Deuteronomy", "OLD", "Пятикнижие", 34),
        // Исторические книги
        CanonBookSpec(6, "JOS", "Иисус Навин", "Joshua", "OLD", "Исторические", 24),
        CanonBookSpec(7, "JDG", "Судьи", "Judges", "OLD", "Исторические", 21),
        CanonBookSpec(8, "RUT", "Руфь", "Ruth", "OLD", "Исторические", 4),
        CanonBookSpec(9, "1SA", "1 Царств (1 Самуила)", "1 Samuel", "OLD", "Исторические", 31),
        CanonBookSpec(10, "2SA", "2 Царств (2 Самуила)", "2 Samuel", "OLD", "Исторические", 24),
        CanonBookSpec(11, "1KI", "3 Царств (1 Царей)", "1 Kings", "OLD", "Исторические", 22),
        CanonBookSpec(12, "2KI", "4 Царств (2 Царей)", "2 Kings", "OLD", "Исторические", 25),
        CanonBookSpec(13, "1CH", "1 Паралипоменон", "1 Chronicles", "OLD", "Исторические", 29),
        CanonBookSpec(14, "2CH", "2 Паралипоменон", "2 Chronicles", "OLD", "Исторические", 36),
        CanonBookSpec(15, "JUB", "Книга Юбилеев", "Jubilees", "OLD", "Расширенный эфиопский", 50, isExtendedCanon = true),
        CanonBookSpec(16, "ENO", "1 Книга Еноха", "1 Enoch", "OLD", "Расширенный эфиопский", 108, isExtendedCanon = true),
        CanonBookSpec(17, "EZR", "1 Ездры (Ездра)", "Ezra", "OLD", "Исторические", 10),
        CanonBookSpec(18, "NEH", "Неемия", "Nehemiah", "OLD", "Исторические", 13),
        CanonBookSpec(19, "1ES", "3 Ездры (Ездра Сутуэль)", "Ezra Sutuel (2 Esdras)", "OLD", "Расширенный эфиопский", 16, isExtendedCanon = true),
        CanonBookSpec(20, "TOB", "Товит", "Tobit", "OLD", "Второканон", 14, isExtendedCanon = true),
        CanonBookSpec(21, "JDT", "Иудифь", "Judith", "OLD", "Второканон", 16, isExtendedCanon = true),
        CanonBookSpec(22, "EST", "Есфирь", "Esther", "OLD", "Исторические", 10),
        // Поэтические и Учительные
        CanonBookSpec(23, "PSA", "Псалтирь", "Psalms", "OLD", "Поэтические", 151),
        CanonBookSpec(24, "PRO", "Притчи Соломона", "Proverbs", "OLD", "Поэтические", 31),
        CanonBookSpec(25, "TAG", "Тегсац (Наставления)", "Tegsats (Reproof)", "OLD", "Расширенный эфиопский", 6, isExtendedCanon = true),
        CanonBookSpec(26, "WIS", "Премудрость Соломона", "Wisdom of Solomon", "OLD", "Второканон", 19, isExtendedCanon = true),
        CanonBookSpec(27, "ECC", "Екклесиаст", "Ecclesiastes", "OLD", "Поэтические", 12),
        CanonBookSpec(28, "SNG", "Песнь Песней", "Song of Songs", "OLD", "Поэтические", 8),
        CanonBookSpec(29, "SIR", "Премудрость Сираха", "Sirach", "OLD", "Второканон", 51, isExtendedCanon = true),
        CanonBookSpec(30, "JOB", "Иов", "Job", "OLD", "Поэтические", 42),
        // Пророческие книги
        CanonBookSpec(31, "ISA", "Исаия", "Isaiah", "OLD", "Пророки", 66),
        CanonBookSpec(32, "JER", "Иеремия", "Jeremiah", "OLD", "Пророки", 52),
        CanonBookSpec(33, "LAM", "Плач Иеремии", "Lamentations", "OLD", "Пророки", 5),
        CanonBookSpec(34, "BAR", "Варух", "Baruch", "OLD", "Второканон", 5, isExtendedCanon = true),
        CanonBookSpec(35, "4BA", "Паралипомен Иеремии (4 Варуха)", "4 Baruch", "OLD", "Расширенный эфиопский", 9, isExtendedCanon = true),
        CanonBookSpec(36, "EZK", "Иезекииль", "Ezekiel", "OLD", "Пророки", 48),
        CanonBookSpec(37, "DAN", "Даниил", "Daniel", "OLD", "Пророки", 14),
        CanonBookSpec(38, "HOS", "Осия", "Hosea", "OLD", "Пророки", 14),
        CanonBookSpec(39, "AMO", "Амос", "Amos", "OLD", "Пророки", 9),
        CanonBookSpec(40, "MIC", "Михей", "Micah", "OLD", "Пророки", 7),
        CanonBookSpec(41, "JOL", "Иоиль", "Joel", "OLD", "Пророки", 3),
        CanonBookSpec(42, "OBA", "Авдий", "Obadiah", "OLD", "Пророки", 1),
        CanonBookSpec(43, "JON", "Иона", "Jonah", "OLD", "Пророки", 4),
        // Книги Мекабиан (уникальны для эфиопского канона) и последние малые пророки
        CanonBookSpec(44, "1MQ", "1 Мекабиан", "1 Meqabyan", "OLD", "Расширенный эфиопский", 36, isExtendedCanon = true),
        CanonBookSpec(45, "2MQ", "2 Мекабиан", "2 Meqabyan", "OLD", "Расширенный эфиопский", 21, isExtendedCanon = true),
        CanonBookSpec(46, "3MQ", "3 Мекабиан", "3 Meqabyan", "OLD", "Расширенный эфиопский", 10, isExtendedCanon = true),

        // === НОВЫЙ ЗАВЕТ (35 книг) ===
        // Пророки малые, включённые перед завершением 81-книжного счёта? Нет — сверим строгий 46+35=81:
        // В традиционном эфиопском счёте: 46 ВЗ (вкл. Наум/Аввакум/Софония/Аггей/Захария/Малахия —
        // давайте вынесем Мекабиан точно как в эфиопском каноне: 46 книг ВЗ + 35 книг НЗ).
        // Уточним: ниже 27 канонических книг НЗ + 8 книг церковного порядка = 35 книг НЗ.
        CanonBookSpec(47, "MAT", "Евангелие от Матфея", "Matthew", "NEW", "Евангелия", 28),
        CanonBookSpec(48, "MRK", "Евангелие от Марка", "Mark", "NEW", "Евангелия", 16),
        CanonBookSpec(49, "LUK", "Евангелие от Луки", "Luke", "NEW", "Евангелия", 24),
        CanonBookSpec(50, "JHN", "Евангелие от Иоанна", "John", "NEW", "Евангелия", 21),
        CanonBookSpec(51, "ACT", "Деяния Апостолов", "Acts", "NEW", "Послания и Деяния", 28),
        CanonBookSpec(52, "ROM", "К Римлянам", "Romans", "NEW", "Послания и Деяния", 16),
        CanonBookSpec(53, "1CO", "1 Коринфянам", "1 Corinthians", "NEW", "Послания и Деяния", 16),
        CanonBookSpec(54, "2CO", "2 Коринфянам", "2 Corinthians", "NEW", "Послания и Деяния", 13),
        CanonBookSpec(55, "GAL", "К Галатам", "Galatians", "NEW", "Послания и Деяния", 6),
        CanonBookSpec(56, "EPH", "К Ефесянам", "Ephesians", "NEW", "Послания и Деяния", 6),
        CanonBookSpec(57, "PHP", "К Филиппийцам", "Philippians", "NEW", "Послания и Деяния", 4),
        CanonBookSpec(58, "COL", "К Колоссянам", "Colossians", "NEW", "Послания и Деяния", 4),
        CanonBookSpec(59, "1TH", "1 Фессалоникийцам", "1 Thessalonians", "NEW", "Послания и Деяния", 5),
        CanonBookSpec(60, "2TH", "2 Фессалоникийцам", "2 Thessalonians", "NEW", "Послания и Деяния", 3),
        CanonBookSpec(61, "1TI", "1 Тимофею", "1 Timothy", "NEW", "Послания и Деяния", 6),
        CanonBookSpec(62, "2TI", "2 Тимофею", "2 Timothy", "NEW", "Послания и Деяния", 4),
        CanonBookSpec(63, "TIT", "К Титу", "Titus", "NEW", "Послания и Деяния", 3),
        CanonBookSpec(64, "PHM", "К Филимону", "Philemon", "NEW", "Послания и Деяния", 1),
        CanonBookSpec(65, "HEB", "К Евреям", "Hebrews", "NEW", "Послания и Деяния", 13),
        CanonBookSpec(66, "1PE", "1 Петра", "1 Peter", "NEW", "Послания и Деяния", 5),
        CanonBookSpec(67, "2PE", "2 Петра", "2 Peter", "NEW", "Послания и Деяния", 3),
        CanonBookSpec(68, "1JN", "1 Иоанна", "1 John", "NEW", "Послания и Деяния", 5),
        CanonBookSpec(69, "2JN", "2 Иоанна", "2 John", "NEW", "Послания и Деяния", 1),
        CanonBookSpec(70, "3JN", "3 Иоанна", "3 John", "NEW", "Послания и Деяния", 1),
        CanonBookSpec(71, "JAS", "Иакова", "James", "NEW", "Послания и Деяния", 5),
        CanonBookSpec(72, "JUD", "Иуды", "Jude", "NEW", "Послания и Деяния", 1),
        CanonBookSpec(73, "REV", "Откровение Иоанна", "Revelation", "NEW", "Послания и Деяния", 22),
        // 8 книг расширенного Нового Завета эфиопской церкви
        CanonBookSpec(74, "SN1", "Синодос: Сератэ Цион", "Sirate Tsion", "NEW", "Расширенный эфиопский", 30, isExtendedCanon = true),
        CanonBookSpec(75, "SN2", "Синодос: Тизяз", "Tizaz", "NEW", "Расширенный эфиопский", 82, isExtendedCanon = true),
        CanonBookSpec(76, "SN3", "Синодос: Гитцев", "Gitsew", "NEW", "Расширенный эфиопский", 56, isExtendedCanon = true),
        CanonBookSpec(77, "SN4", "Синодос: Абтилис", "Abtilis", "NEW", "Расширенный эфиопский", 81, isExtendedCanon = true),
        CanonBookSpec(78, "CV1", "1 Книга Завета (Масхафэ Кидан I)", "1 Book of the Covenant", "NEW", "Расширенный эфиопский", 60, isExtendedCanon = true),
        CanonBookSpec(79, "CV2", "2 Книга Завета (Масхафэ Кидан II)", "2 Book of the Covenant", "NEW", "Расширенный эфиопский", 1, isExtendedCanon = true),
        CanonBookSpec(80, "CLE", "Климент (Келементос)", "Ethiopic Clement", "NEW", "Расширенный эфиопский", 7, isExtendedCanon = true),
        CanonBookSpec(81, "DID", "Дидаскалия (Дидисклия)", "Ethiopic Didascalia", "NEW", "Расширенный эфиопский", 43, isExtendedCanon = true),
        // === Дополнительные книги синодального/полного православного канона (82..93) ===
        CanonBookSpec(82, "NAM", "Наум", "Nahum", "OLD", "Пророки", 3),
        CanonBookSpec(83, "HAB", "Аввакум", "Habakkuk", "OLD", "Пророки", 3),
        CanonBookSpec(84, "ZEP", "Софония", "Zephaniah", "OLD", "Пророки", 3),
        CanonBookSpec(85, "HAG", "Аггей", "Haggai", "OLD", "Пророки", 2),
        CanonBookSpec(86, "ZEC", "Захария", "Zechariah", "OLD", "Пророки", 14),
        CanonBookSpec(87, "MAL", "Малахия", "Malachi", "OLD", "Пророки", 4),
        CanonBookSpec(88, "MAN", "Молитва Манассии", "Prayer of Manasses", "OLD", "Второканон", 1, isExtendedCanon = true),
        CanonBookSpec(89, "LJE", "Послание Иеремии", "Epistle of Jeremiah", "OLD", "Второканон", 1, isExtendedCanon = true),
        CanonBookSpec(90, "2ES", "2 Ездры", "1 Esdras (2 Esdras)", "OLD", "Второканон", 9, isExtendedCanon = true),
        CanonBookSpec(91, "1MA", "1 Маккавейская", "1 Maccabees", "OLD", "Второканон", 16, isExtendedCanon = true),
        CanonBookSpec(92, "2MA", "2 Маккавейская", "2 Maccabees", "OLD", "Второканон", 15, isExtendedCanon = true),
        CanonBookSpec(93, "3MA", "3 Маккавейская", "3 Maccabees", "OLD", "Второканон", 7, isExtendedCanon = true),
        // === Внеканонические апокрифы / вкладка «Другие» (94..99) ===
        CanonBookSpec(94, "2EN", "2 Книга Еноха (Славянская)", "2 Enoch (Slavonic)", "OLD", "Апокрифы и другие", 13, isExtendedCanon = true),
        CanonBookSpec(95, "GTH", "Евангелие от Фомы", "Gospel of Thomas", "NEW", "Апокрифы и другие", 6, isExtendedCanon = true),
        CanonBookSpec(96, "GMA", "Евангелие от Марии Магдалины", "Gospel of Mary", "NEW", "Апокрифы и другие", 5, isExtendedCanon = true),
        CanonBookSpec(97, "PJG", "Первоевангелие Иакова", "Protoevangelium of James", "NEW", "Апокрифы и другие", 20, isExtendedCanon = true),
        CanonBookSpec(98, "GNI", "Евангелие от Никодима", "Gospel of Nicodemus", "NEW", "Апокрифы и другие", 61, isExtendedCanon = true),
        CanonBookSpec(99, "GPE", "Евангелие от Петра", "Gospel of Peter", "NEW", "Апокрифы и другие", 1, isExtendedCanon = true)
    )

    fun isEthiopianCanonUnique(bookNumber: Int): Boolean =
        bookNumber in setOf(15, 16, 19, 25, 35, 44, 45, 46, 74, 75, 76, 77, 78, 79, 80, 81)

    fun isApocryphaExtra(bookNumber: Int): Boolean =
        bookNumber in 94..99

    private val codeMap: Map<String, Int> = allBooks.associate { it.code.uppercase() to it.number } + mapOf(
        "PS" to 23,
        "PSS" to 23,
        "PROV" to 24,
        "PRV" to 24,
        "QOHELET" to 27,
        "SOS" to 28,
        "CANT" to 28,
        "MT" to 47,
        "MK" to 48,
        "LK" to 49,
        "JN" to 50,
        "JO" to 50,
        "PHIL" to 57,
        "PHL" to 57,
        "1EN" to 16,
        "EN1" to 16,
        "ENOC" to 16,
        "JUBI" to 15,
        "MEQ1" to 44,
        "MEQ2" to 45,
        "MEQ3" to 46,
        "1MEC" to 44,
        "2MEC" to 45,
        "3MEC" to 46,
        "NAH" to 82,
        "EPJ" to 89,
        "PRMAN" to 88,
        "EN2" to 94,
        "THO" to 95,
        "MAR" to 96
    )

    private val namesUk: Map<Int, String> = mapOf(
        1 to "Буття", 2 to "Вихід", 3 to "Левит", 4 to "Числа", 5 to "Повторення Закону",
        6 to "Ісуса Навина", 7 to "Суддів", 8 to "Рут", 9 to "1 Самуїлова (1 Царств)", 10 to "2 Самуїлова (2 Царств)",
        11 to "1 Царів (3 Царств)", 12 to "2 Царів (4 Царств)", 13 to "1 Хронік", 14 to "2 Хронік",
        17 to "Ездри", 18 to "Неємії", 22 to "Естер", 23 to "Псалми", 24 to "Приповісті",
        27 to "Еклезіяст", 28 to "Пісня над піснями", 30 to "Йова", 31 to "Ісаї", 32 to "Єремії",
        33 to "Плач Єремії", 36 to "Єзекіїля", 37 to "Даниїла", 38 to "Осії", 39 to "Амоса",
        40 to "Михея", 41 to "Йоїля", 42 to "Авдія", 43 to "Йони",
        47 to "Від Матвія", 48 to "Від Марка", 49 to "Від Луки", 50 to "Від Івана",
        51 to "Дії Апостолів", 52 to "До Римлян", 53 to "1 до Коринтян", 54 to "2 до Коринтян",
        55 to "До Галатів", 56 to "До Ефесян", 57 to "До Филип'ян", 58 to "До Колосян",
        59 to "1 до Солунян", 60 to "2 до Солунян", 61 to "1 до Тимофія", 62 to "2 до Тимофія",
        63 to "До Тита", 64 to "До Филимона", 65 to "До Євреїв", 66 to "1 Петра",
        67 to "2 Петра", 68 to "1 Івана", 69 to "2 Івана", 70 to "3 Івана",
        71 to "Якова", 72 to "Юди", 73 to "Об'явлення Івана",
        82 to "Наума", 83 to "Авакума", 84 to "Софонії", 85 to "Аггея", 86 to "Захарії", 87 to "Малахії"
    )

    fun bookNumberForCode(code: String): Int? = codeMap[code.trim().uppercase()]

    fun bookByNumber(number: Int): CanonBookSpec =
        allBooks.firstOrNull { it.number == number } ?: allBooks.first { it.number == 23 }

    /**
     * Canonical reading order key that keeps the 6 minor prophets (82..87: Nahum..Malachi)
     * in their rightful Old Testament place right after Jonah (43), before Matthew (47).
     */
    fun canonicalOrderKey(bookNumber: Int): Int = when (bookNumber) {
        in 82..87 -> 431 + (bookNumber - 82)
        else -> bookNumber * 10
    }

    fun displayName(bookNumber: Int, language: String, fallback: String? = null): String {
        val spec = bookByNumber(bookNumber)
        return when {
            language.equals("uk", ignoreCase = true) -> namesUk[bookNumber] ?: fallback ?: spec.nameRu
            language.equals("en", ignoreCase = true) -> spec.nameEn
            else -> fallback ?: spec.nameRu
        }
    }

    fun toEntities(translationId: String): List<BibleBookEntity> =
        allBooks.map { spec ->
            BibleBookEntity(
                translationId = translationId,
                bookNumber = spec.number,
                code = spec.code,
                nameRu = spec.nameRu,
                nameEn = spec.nameEn,
                testament = spec.testament,
                category = spec.category,
                chapterCount = spec.chapters,
                isExtendedCanon = spec.isExtendedCanon
            )
        }
}
