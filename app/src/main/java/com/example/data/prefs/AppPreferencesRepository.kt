package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.morningBibleDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "morning_bible_prefs"
)

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val UI_LANGUAGE = stringPreferencesKey("ui_language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_COLOR_PRESET = stringPreferencesKey("accent_color_preset")
        val NEON_INTENSITY = floatPreferencesKey("neon_intensity")
        val READING_NEON_DIMMER = floatPreferencesKey("reading_neon_dimmer")

        val BIBLE_FONT_STYLE = stringPreferencesKey("bible_font_style")
        val BIBLE_FONT_SIZE = floatPreferencesKey("bible_font_size")
        val BIBLE_LINE_HEIGHT = floatPreferencesKey("bible_line_height")
        val BIBLE_HORIZONTAL_PADDING = floatPreferencesKey("bible_horizontal_padding")
        val BIBLE_READING_MODE = stringPreferencesKey("bible_reading_mode")
        val BIBLE_PICKER_GRID_MODE = stringPreferencesKey("bible_picker_grid_mode")
        val PASSAGE_START_VERSE = intPreferencesKey("passage_start_verse")
        val PASSAGE_END_VERSE = intPreferencesKey("passage_end_verse")
        val ACTIVE_TRANSLATION_ID = stringPreferencesKey("active_translation_id")

        // Last closed position
        val CLOSED_TRANSLATION = stringPreferencesKey("closed_translation")
        val CLOSED_BOOK_NUM = intPreferencesKey("closed_book_num")
        val CLOSED_BOOK_NAME = stringPreferencesKey("closed_book_name")
        val CLOSED_CHAPTER = intPreferencesKey("closed_chapter")
        val CLOSED_VERSE = intPreferencesKey("closed_verse")
        val CLOSED_SCROLL = intPreferencesKey("closed_scroll")
        val CLOSED_TIMESTAMP = longPreferencesKey("closed_timestamp")

        // Previous opened position
        val PREV_TRANSLATION = stringPreferencesKey("prev_translation")
        val PREV_BOOK_NUM = intPreferencesKey("prev_book_num")
        val PREV_BOOK_NAME = stringPreferencesKey("prev_book_name")
        val PREV_CHAPTER = intPreferencesKey("prev_chapter")
        val PREV_VERSE = intPreferencesKey("prev_verse")
        val PREV_SCROLL = intPreferencesKey("prev_scroll")
        val PREV_TIMESTAMP = longPreferencesKey("prev_timestamp")

        // Worship Audio
        val MUSIC_MODE = stringPreferencesKey("music_mode")
        val LOCAL_AUDIO_URI = stringPreferencesKey("local_audio_uri")
        val LOCAL_AUDIO_NAME = stringPreferencesKey("local_audio_name")
        val LOCAL_FOLDER_URI = stringPreferencesKey("local_folder_uri")
        val LOCAL_FOLDER_NAME = stringPreferencesKey("local_folder_name")
        val FALLBACK_LOCAL_URI = stringPreferencesKey("fallback_local_uri")
        val FALLBACK_LOCAL_NAME = stringPreferencesKey("fallback_local_name")
        val SAVED_STREAM_URL = stringPreferencesKey("saved_stream_url")
        val SAVED_STREAM_TITLE = stringPreferencesKey("saved_stream_title")
        val SEARCH_KEYWORDS = stringPreferencesKey("search_keywords")
        val SEARCH_LANGUAGE = stringPreferencesKey("search_language")
        val SEARCH_STYLE = stringPreferencesKey("search_style")
        val SEARCH_VOCAL_MODE = stringPreferencesKey("search_vocal_mode")
        val WORSHIP_VOLUME = floatPreferencesKey("worship_volume")
        val FADE_IN_SECONDS = intPreferencesKey("fade_in_seconds")
        val SLEEP_TIMER_MINUTES = intPreferencesKey("sleep_timer_minutes")
        val FAVORITE_STATION_IDS = stringPreferencesKey("favorite_station_ids")

        // Morning blocks
        val MORNING_PRAYER_TEXT = stringPreferencesKey("morning_prayer_text")
        val MORNING_BLOCKS_ORDER = stringPreferencesKey("morning_blocks_order")

        val DEVOTION_DATE = stringPreferencesKey("devotion_date")
        val PROMISE_OFFSET = intPreferencesKey("promise_offset")
        val GOLDEN_OFFSET = intPreferencesKey("golden_offset")

        // One-time defaults migration version
        val DEFAULTS_VERSION = intPreferencesKey("defaults_version")
    }

    suspend fun migrateReadingDefaultsV15() {
        context.morningBibleDataStore.edit { p ->
            val ver = p[Keys.DEFAULTS_VERSION] ?: 0
            if (ver < 15) {
                p[Keys.BIBLE_FONT_SIZE] = 16f
                p[Keys.BIBLE_LINE_HEIGHT] = 1.45f
                p[Keys.BIBLE_HORIZONTAL_PADDING] = 12f
                p[Keys.DEFAULTS_VERSION] = 15
            }
        }
    }

    val preferencesFlow: Flow<AppPreferences> = context.morningBibleDataStore.data.map { p ->
        val defaultPrefs = AppPreferences()
        val theme = p[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: defaultPrefs.themeMode
        val accentPreset = p[Keys.ACCENT_COLOR_PRESET]?.let {
            runCatching { AccentColorPreset.valueOf(it) }.getOrNull()
        } ?: defaultPrefs.accentColorPreset
        val fontStyle = p[Keys.BIBLE_FONT_STYLE]?.let {
            runCatching { BibleFontStyle.valueOf(it) }.getOrNull()
        } ?: defaultPrefs.bibleFontStyle
        val readingMode = p[Keys.BIBLE_READING_MODE]?.let {
            runCatching { BibleReadingMode.valueOf(it) }.getOrNull()
        } ?: defaultPrefs.bibleReadingMode
        val musicMode = p[Keys.MUSIC_MODE]?.let {
            runCatching { WorshipMusicMode.valueOf(it) }.getOrNull()
        } ?: defaultPrefs.musicMode
        val vocalMode = p[Keys.SEARCH_VOCAL_MODE]?.let {
            runCatching { WorshipVocalMode.valueOf(it) }.getOrNull()
        } ?: defaultPrefs.searchVocalMode

        val blocks = parseBlocks(p[Keys.MORNING_BLOCKS_ORDER]) ?: defaultPrefs.morningBlocks

        AppPreferences(
            uiLanguage = p[Keys.UI_LANGUAGE] ?: defaultPrefs.uiLanguage,
            themeMode = theme,
            accentColorPreset = accentPreset,
            neonIntensity = (p[Keys.NEON_INTENSITY] ?: defaultPrefs.neonIntensity).coerceIn(0f, 1f),
            readingNeonDimmer = (p[Keys.READING_NEON_DIMMER] ?: defaultPrefs.readingNeonDimmer).coerceIn(0f, 1f),
            bibleFontStyle = fontStyle,
            bibleFontSizeSp = (p[Keys.BIBLE_FONT_SIZE] ?: defaultPrefs.bibleFontSizeSp).coerceIn(13f, 32f),
            bibleLineHeightMultiplier = (p[Keys.BIBLE_LINE_HEIGHT] ?: defaultPrefs.bibleLineHeightMultiplier).coerceIn(1.2f, 2.3f),
            bibleHorizontalPaddingDp = (p[Keys.BIBLE_HORIZONTAL_PADDING] ?: defaultPrefs.bibleHorizontalPaddingDp).coerceIn(8f, 36f),
            bibleReadingMode = readingMode,
            biblePickerGridMode = p[Keys.BIBLE_PICKER_GRID_MODE] != "0",
            passageStartVerse = p[Keys.PASSAGE_START_VERSE] ?: defaultPrefs.passageStartVerse,
            passageEndVerse = p[Keys.PASSAGE_END_VERSE] ?: defaultPrefs.passageEndVerse,
            activeTranslationId = p[Keys.ACTIVE_TRANSLATION_ID] ?: defaultPrefs.activeTranslationId,
            lastClosedPosition = ReadingPosition(
                translationId = p[Keys.CLOSED_TRANSLATION] ?: defaultPrefs.lastClosedPosition.translationId,
                bookNumber = p[Keys.CLOSED_BOOK_NUM] ?: defaultPrefs.lastClosedPosition.bookNumber,
                bookName = p[Keys.CLOSED_BOOK_NAME] ?: defaultPrefs.lastClosedPosition.bookName,
                chapter = p[Keys.CLOSED_CHAPTER] ?: defaultPrefs.lastClosedPosition.chapter,
                verse = p[Keys.CLOSED_VERSE] ?: defaultPrefs.lastClosedPosition.verse,
                scrollIndex = p[Keys.CLOSED_SCROLL] ?: 0,
                timestamp = p[Keys.CLOSED_TIMESTAMP] ?: 0L
            ),
            previousOpenedPosition = ReadingPosition(
                translationId = p[Keys.PREV_TRANSLATION] ?: defaultPrefs.previousOpenedPosition.translationId,
                bookNumber = p[Keys.PREV_BOOK_NUM] ?: defaultPrefs.previousOpenedPosition.bookNumber,
                bookName = p[Keys.PREV_BOOK_NAME] ?: defaultPrefs.previousOpenedPosition.bookName,
                chapter = p[Keys.PREV_CHAPTER] ?: defaultPrefs.previousOpenedPosition.chapter,
                verse = p[Keys.PREV_VERSE] ?: defaultPrefs.previousOpenedPosition.verse,
                scrollIndex = p[Keys.PREV_SCROLL] ?: 0,
                timestamp = p[Keys.PREV_TIMESTAMP] ?: 0L
            ),
            musicMode = musicMode,
            localAudioUri = p[Keys.LOCAL_AUDIO_URI] ?: "",
            localAudioName = p[Keys.LOCAL_AUDIO_NAME] ?: "",
            localFolderUri = p[Keys.LOCAL_FOLDER_URI] ?: "",
            localFolderName = p[Keys.LOCAL_FOLDER_NAME] ?: "",
            fallbackLocalUri = p[Keys.FALLBACK_LOCAL_URI] ?: "",
            fallbackLocalName = p[Keys.FALLBACK_LOCAL_NAME] ?: "",
            savedStreamUrl = p[Keys.SAVED_STREAM_URL] ?: defaultPrefs.savedStreamUrl,
            savedStreamTitle = p[Keys.SAVED_STREAM_TITLE] ?: defaultPrefs.savedStreamTitle,
            searchKeywords = p[Keys.SEARCH_KEYWORDS] ?: defaultPrefs.searchKeywords,
            searchLanguage = p[Keys.SEARCH_LANGUAGE] ?: defaultPrefs.searchLanguage,
            searchStyle = p[Keys.SEARCH_STYLE] ?: defaultPrefs.searchStyle,
            searchVocalMode = vocalMode,
            worshipVolume = (p[Keys.WORSHIP_VOLUME] ?: defaultPrefs.worshipVolume).coerceIn(0f, 1f),
            fadeInSeconds = (p[Keys.FADE_IN_SECONDS] ?: defaultPrefs.fadeInSeconds).coerceIn(0, 180),
            sleepTimerMinutes = p[Keys.SLEEP_TIMER_MINUTES] ?: 0,
            favoriteStationIds = p[Keys.FAVORITE_STATION_IDS]
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.toSet()
                ?: emptySet(),
            devotionDate = p[Keys.DEVOTION_DATE] ?: "",
            promiseOffset = p[Keys.PROMISE_OFFSET] ?: 0,
            goldenOffset = p[Keys.GOLDEN_OFFSET] ?: 0,
            morningPrayerText = p[Keys.MORNING_PRAYER_TEXT] ?: defaultPrefs.morningPrayerText,
            morningBlocks = blocks
        )
    }

    suspend fun setUiLanguage(lang: String) {
        val clean = if (lang.equals("uk", ignoreCase = true)) "uk" else "ru"
        context.morningBibleDataStore.edit { it[Keys.UI_LANGUAGE] = clean }
        // Mirror to lightweight SharedPreferences so the home screen widget reads it instantaneously
        context.getSharedPreferences("morning_bible_widget_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("ui_language", clean)
            .apply()
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.morningBibleDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAccentColorPreset(preset: AccentColorPreset) {
        context.morningBibleDataStore.edit { it[Keys.ACCENT_COLOR_PRESET] = preset.name }
    }

    suspend fun setNeonIntensity(value: Float) {
        context.morningBibleDataStore.edit { it[Keys.NEON_INTENSITY] = value.coerceIn(0f, 1f) }
    }

    suspend fun setReadingNeonDimmer(value: Float) {
        context.morningBibleDataStore.edit { it[Keys.READING_NEON_DIMMER] = value.coerceIn(0f, 1f) }
    }

    suspend fun setBibleFontStyle(style: BibleFontStyle) {
        context.morningBibleDataStore.edit { it[Keys.BIBLE_FONT_STYLE] = style.name }
    }

    suspend fun setBibleFontSize(sizeSp: Float) {
        context.morningBibleDataStore.edit { it[Keys.BIBLE_FONT_SIZE] = sizeSp.coerceIn(13f, 32f) }
    }

    suspend fun setBibleLineHeight(multiplier: Float) {
        context.morningBibleDataStore.edit { it[Keys.BIBLE_LINE_HEIGHT] = multiplier.coerceIn(1.2f, 2.3f) }
    }

    suspend fun setBibleHorizontalPadding(paddingDp: Float) {
        context.morningBibleDataStore.edit { it[Keys.BIBLE_HORIZONTAL_PADDING] = paddingDp.coerceIn(8f, 36f) }
    }

    suspend fun setBibleReadingMode(mode: BibleReadingMode) {
        context.morningBibleDataStore.edit { it[Keys.BIBLE_READING_MODE] = mode.name }
    }

    suspend fun setPassageRange(startVerse: Int, endVerse: Int) {
        context.morningBibleDataStore.edit {
            it[Keys.PASSAGE_START_VERSE] = startVerse.coerceAtLeast(1)
            it[Keys.PASSAGE_END_VERSE] = endVerse.coerceAtLeast(startVerse.coerceAtLeast(1))
        }
    }

    suspend fun setActiveTranslationId(id: String) {
        context.morningBibleDataStore.edit { it[Keys.ACTIVE_TRANSLATION_ID] = id }
    }

    suspend fun saveLastClosedPosition(position: ReadingPosition) {
        context.morningBibleDataStore.edit {
            it[Keys.CLOSED_TRANSLATION] = position.translationId
            it[Keys.CLOSED_BOOK_NUM] = position.bookNumber
            it[Keys.CLOSED_BOOK_NAME] = position.bookName
            it[Keys.CLOSED_CHAPTER] = position.chapter
            it[Keys.CLOSED_VERSE] = position.verse
            it[Keys.CLOSED_SCROLL] = position.scrollIndex
            it[Keys.CLOSED_TIMESTAMP] = System.currentTimeMillis()
        }
    }

    suspend fun savePreviousOpenedPosition(position: ReadingPosition) {
        context.morningBibleDataStore.edit {
            it[Keys.PREV_TRANSLATION] = position.translationId
            it[Keys.PREV_BOOK_NUM] = position.bookNumber
            it[Keys.PREV_BOOK_NAME] = position.bookName
            it[Keys.PREV_CHAPTER] = position.chapter
            it[Keys.PREV_VERSE] = position.verse
            it[Keys.PREV_SCROLL] = position.scrollIndex
            it[Keys.PREV_TIMESTAMP] = System.currentTimeMillis()
        }
    }

    suspend fun setMusicMode(mode: WorshipMusicMode) {
        context.morningBibleDataStore.edit { it[Keys.MUSIC_MODE] = mode.name }
    }

    suspend fun setLocalAudio(uri: String, name: String) {
        context.morningBibleDataStore.edit {
            it[Keys.LOCAL_AUDIO_URI] = uri
            it[Keys.LOCAL_AUDIO_NAME] = name
        }
    }

    suspend fun setLocalFolder(uri: String, name: String) {
        context.morningBibleDataStore.edit {
            it[Keys.LOCAL_FOLDER_URI] = uri
            it[Keys.LOCAL_FOLDER_NAME] = name
        }
    }

    suspend fun setFallbackLocalAudio(uri: String, name: String) {
        context.morningBibleDataStore.edit {
            it[Keys.FALLBACK_LOCAL_URI] = uri
            it[Keys.FALLBACK_LOCAL_NAME] = name
        }
    }

    suspend fun setSavedStream(url: String, title: String) {
        context.morningBibleDataStore.edit {
            it[Keys.SAVED_STREAM_URL] = url
            it[Keys.SAVED_STREAM_TITLE] = title
        }
    }

    suspend fun setSearchConfig(
        keywords: String,
        language: String,
        style: String,
        vocalMode: WorshipVocalMode
    ) {
        context.morningBibleDataStore.edit {
            it[Keys.SEARCH_KEYWORDS] = keywords
            it[Keys.SEARCH_LANGUAGE] = language
            it[Keys.SEARCH_STYLE] = style
            it[Keys.SEARCH_VOCAL_MODE] = vocalMode.name
        }
    }

    suspend fun setWorshipVolume(volume: Float) {
        context.morningBibleDataStore.edit { it[Keys.WORSHIP_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setFadeInSeconds(seconds: Int) {
        context.morningBibleDataStore.edit { it[Keys.FADE_IN_SECONDS] = seconds.coerceIn(0, 180) }
    }

    suspend fun setSleepTimerMinutes(minutes: Int) {
        context.morningBibleDataStore.edit { it[Keys.SLEEP_TIMER_MINUTES] = minutes.coerceAtLeast(0) }
    }

    suspend fun setBiblePickerGridMode(grid: Boolean) {
        context.morningBibleDataStore.edit { it[Keys.BIBLE_PICKER_GRID_MODE] = if (grid) "1" else "0" }
    }

    suspend fun toggleFavoriteStation(stationId: String) {
        val clean = stationId.trim()
        if (clean.isEmpty()) return
        context.morningBibleDataStore.edit { p ->
            val set = p[Keys.FAVORITE_STATION_IDS]
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.toMutableSet()
                ?: mutableSetOf()
            if (!set.add(clean)) set.remove(clean)
            p[Keys.FAVORITE_STATION_IDS] = set.joinToString(",")
        }
    }

    suspend fun setFavoriteStationIds(ids: Set<String>) {
        context.morningBibleDataStore.edit { p ->
            p[Keys.FAVORITE_STATION_IDS] = ids.map { it.trim() }.filter { it.isNotEmpty() }.joinToString(",")
        }
    }

    suspend fun setMorningPrayerText(text: String) {
        context.morningBibleDataStore.edit { it[Keys.MORNING_PRAYER_TEXT] = text }
    }

    suspend fun setMorningBlocks(blocks: List<MorningBlockConfig>) {
        val serialized = blocks.joinToString(",") { "${it.type.name}:${if (it.enabled) 1 else 0}" }
        context.morningBibleDataStore.edit { it[Keys.MORNING_BLOCKS_ORDER] = serialized }
    }

    /** Manual "another promise / thought" choice; it applies only to [today]. */
    suspend fun shiftDevotion(today: String, golden: Boolean, reset: Boolean) {
        var goldenOffset = 0
        context.morningBibleDataStore.edit { p ->
            if (p[Keys.DEVOTION_DATE] != today) {
                p[Keys.DEVOTION_DATE] = today
                p[Keys.PROMISE_OFFSET] = 0
                p[Keys.GOLDEN_OFFSET] = 0
            }
            val key = if (golden) Keys.GOLDEN_OFFSET else Keys.PROMISE_OFFSET
            p[key] = if (reset) 0 else ((p[key] ?: 0) + 1) % 366
            goldenOffset = p[Keys.GOLDEN_OFFSET] ?: 0
        }
        widgetPrefs().edit()
            .putString("devotion_date", today)
            .putInt("golden_offset", goldenOffset)
            .apply()
    }

    /** Restores default settings. Reading places and the user's own prayer text are kept. */
    suspend fun resetSettings() {
        val keep: Set<Preferences.Key<*>> = setOf(
            Keys.DEFAULTS_VERSION, Keys.MORNING_PRAYER_TEXT,
            Keys.CLOSED_TRANSLATION, Keys.CLOSED_BOOK_NUM, Keys.CLOSED_BOOK_NAME, Keys.CLOSED_CHAPTER,
            Keys.CLOSED_VERSE, Keys.CLOSED_SCROLL, Keys.CLOSED_TIMESTAMP,
            Keys.PREV_TRANSLATION, Keys.PREV_BOOK_NUM, Keys.PREV_BOOK_NAME, Keys.PREV_CHAPTER,
            Keys.PREV_VERSE, Keys.PREV_SCROLL, Keys.PREV_TIMESTAMP
        )
        context.morningBibleDataStore.edit { p ->
            p.asMap().keys.toList().filter { it !in keep }.forEach { p.remove(it) }
        }
        widgetPrefs().edit().clear().apply()
    }

    private fun widgetPrefs() =
        context.getSharedPreferences("morning_bible_widget_prefs", Context.MODE_PRIVATE)

    private fun parseBlocks(raw: String?): List<MorningBlockConfig>? {
        if (raw.isNullOrBlank()) return null
        val parsed = raw.split(",").mapNotNull { token ->
            val parts = token.split(":")
            if (parts.size != 2) return@mapNotNull null
            val type = runCatching { MorningBlockType.valueOf(parts[0]) }.getOrNull()
                ?: return@mapNotNull null
            MorningBlockConfig(type, parts[1] == "1")
        }
        val missing = MorningBlockType.entries.filter { t -> parsed.none { it.type == t } }
            .map { MorningBlockConfig(it, true) }
        return (parsed + missing).takeIf { it.isNotEmpty() }
    }
}
