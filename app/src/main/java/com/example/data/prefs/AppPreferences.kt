package com.example.data.prefs

enum class ThemeMode {
    SYSTEM, DARK, LIGHT, DAWN_GOLD, HEAVENLY_SAPPHIRE, OLIVE_GROVE, WARM_PARCHMENT, ROYAL_BURGUNDY, MIST_SLATE
}

enum class AccentColorPreset {
    DEFAULT, GOLD, AMETHYST, SAPPHIRE, EMERALD, BURGUNDY, ROSE, AMBER
}

enum class BibleFontStyle {
    SERIF, SANS
}

enum class BibleReadingMode {
    CHAPTER, PASSAGE
}

enum class WorshipMusicMode {
    LOCAL_FILE, SAVED_URL, AUTO_SEARCH
}

enum class WorshipVocalMode {
    INSTRUMENTAL, VOCAL, ANY
}

enum class MorningBlockType(val titleRu: String, val subtitleRu: String) {
    PRAYER_INTRO("Молитвенное вступление", "Личная утренняя молитва перед чтением"),
    DAILY_PROMISE("Обетование дня", "Новое обетование на каждый из 366 дней"),
    GOLDEN_VERSE("Золотой стих дня", "Ключевой стих для размышления и памяти"),
    SCRIPTURE_READING("Чтение Писания", "Быстрый возврат к месту закрытия и прошлой главе")
}

data class MorningBlockConfig(
    val type: MorningBlockType,
    val enabled: Boolean = true
)

data class ReadingPosition(
    val translationId: String = "eth_ru_starter",
    val bookNumber: Int = 23, // Psalms
    val bookName: String = "Псалтирь",
    val chapter: Int = 22,
    val verse: Int = 1,
    val scrollIndex: Int = 0,
    val timestamp: Long = 0L
)

data class AppPreferences(
    val uiLanguage: String = "ru",
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentColorPreset: AccentColorPreset = AccentColorPreset.DEFAULT,
    val neonIntensity: Float = 0.78f,
    val readingNeonDimmer: Float = 0.35f,
    val bibleFontStyle: BibleFontStyle = BibleFontStyle.SERIF,
    val bibleFontSizeSp: Float = 16f,
    val bibleLineHeightMultiplier: Float = 1.45f,
    val bibleHorizontalPaddingDp: Float = 12f,
    val bibleReadingMode: BibleReadingMode = BibleReadingMode.CHAPTER,
    val biblePickerGridMode: Boolean = true,
    val passageStartVerse: Int = 1,
    val passageEndVerse: Int = 8,
    val activeTranslationId: String = "eth_ru_starter",
    val lastClosedPosition: ReadingPosition = ReadingPosition(
        translationId = "eth_ru_starter",
        bookNumber = 23,
        bookName = "Псалтирь",
        chapter = 22,
        verse = 1,
        scrollIndex = 0,
        timestamp = 0L
    ),
    val previousOpenedPosition: ReadingPosition = ReadingPosition(
        translationId = "eth_ru_starter",
        bookNumber = 50,
        bookName = "Евангелие от Иоанна",
        chapter = 1,
        verse = 1,
        scrollIndex = 0,
        timestamp = 0L
    ),
    val musicMode: WorshipMusicMode = WorshipMusicMode.LOCAL_FILE,
    val localAudioUri: String = "",
    val localAudioName: String = "",
    val localFolderUri: String = "",
    val localFolderName: String = "",
    val fallbackLocalUri: String = "",
    val fallbackLocalName: String = "",
    val savedStreamUrl: String = "https://radiovera.hostingradio.ru:8007/radiovera_128",
    val savedStreamTitle: String = "Радио ВЕРА",
    val searchKeywords: String = "christian worship ambient prayer",
    val searchLanguage: String = "ru",
    val searchStyle: String = "ambient",
    val searchVocalMode: WorshipVocalMode = WorshipVocalMode.INSTRUMENTAL,
    val worshipVolume: Float = 0.7f,
    val fadeInSeconds: Int = 5,
    val sleepTimerMinutes: Int = 0,
    val favoriteStationIds: Set<String> = emptySet(),
    val devotionDate: String = "",
    val promiseOffset: Int = 0,
    val goldenOffset: Int = 0,
    val morningPrayerText: String = "Господи, благодарю Тебя за это новое утро и дар жизни. Очисти моё сердце, направь мысли к Слову Твоему и наполни этот день миром, мудростью и Твоим присутствием. Аминь.",
    val morningBlocks: List<MorningBlockConfig> = listOf(
        MorningBlockConfig(MorningBlockType.PRAYER_INTRO, true),
        MorningBlockConfig(MorningBlockType.DAILY_PROMISE, true),
        MorningBlockConfig(MorningBlockType.GOLDEN_VERSE, true),
        MorningBlockConfig(MorningBlockType.SCRIPTURE_READING, true)
    )
)
