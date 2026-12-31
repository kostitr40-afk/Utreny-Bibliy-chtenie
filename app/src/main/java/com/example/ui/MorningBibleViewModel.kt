package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.MorningBibleApp
import com.example.alarm.AlarmScheduler
import com.example.audio.ScriptureTtsManager
import com.example.audio.TtsUiState
import com.example.audio.WorshipAudioApi
import com.example.audio.WorshipAudioController
import com.example.audio.WorshipPlayerState
import com.example.audio.WorshipTrackItem
import com.example.data.calendar.ChristianCalendarHelper
import com.example.data.calendar.ChristianFeastInfo
import com.example.data.calendar.DayStreakCell
import com.example.data.db.AlarmScheduleEntity
import com.example.data.db.BibleBookEntity
import com.example.data.db.BibleTranslationEntity
import com.example.data.db.BibleVerseEntity
import com.example.data.db.BookmarkEntity
import com.example.data.db.DailyPromiseEntity
import com.example.data.db.GoldenVerseEntity
import com.example.data.db.MorningCheckInEntity
import com.example.data.db.PersonalNoteEntity
import com.example.data.db.ReadingHistoryEntity
import com.example.data.db.VerseSearchResult
import com.example.data.importer.ImportResult
import com.example.data.prefs.AppPreferences
import com.example.data.prefs.BibleFontStyle
import com.example.data.prefs.BibleReadingMode
import com.example.data.prefs.MorningBlockConfig
import com.example.data.prefs.ReadingPosition
import com.example.data.prefs.ThemeMode
import com.example.data.prefs.WorshipMusicMode
import com.example.data.prefs.WorshipVocalMode
import com.example.data.seed.EthiopianCanonCatalog
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

enum class AppTab(val label: String) {
    MORNING("Утро"),
    BIBLE("Библия"),
    MUSIC("Музыка"),
    ALARM("Будильник"),
    SETTINGS("Настройки")
}

data class ReaderTarget(
    val translationId: String = "eth_ru_starter",
    val bookNumber: Int = 23,
    val chapter: Int = 22,
    val targetVerse: Int = 1,
    val initialScrollIndex: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
class MorningBibleViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MorningBibleApp
    private val repo = app.repository
    private val prefsRepo = app.preferencesRepository
    private val importer = app.bibleImporter

    private val ttsManager = ScriptureTtsManager(app)

    private fun readToday(): Pair<String, Int> =
        ChristianCalendarHelper.todayKey() to
            Calendar.getInstance().get(Calendar.DAY_OF_YEAR).coerceIn(1, 366)

    // (date key, day of year); refreshed on resume so the app rolls over after midnight
    private val today = MutableStateFlow(readToday())
    val dayOfYear: StateFlow<Int> = today
        .map { it.second }
        .stateIn(viewModelScope, SharingStarted.Eagerly, today.value.second)
    val todayFeast: ChristianFeastInfo get() = ChristianCalendarHelper.getTodayFeast()

    fun refreshToday() {
        val now = readToday()
        if (now != today.value) {
            today.value = now
            com.example.widget.DailyVerseWidgetProvider.refreshAll(app)
        }
    }

    val preferences: StateFlow<AppPreferences> = prefsRepo.preferencesFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        AppPreferences()
    )

    val playerState: StateFlow<WorshipPlayerState> = WorshipAudioController.state
    val ttsState: StateFlow<TtsUiState> = ttsManager.state
    val seedingStatus: StateFlow<String?> = app.seedingStatus

    val morningCheckIns: StateFlow<List<MorningCheckInEntity>> = repo.observeMorningCheckIns().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val completedDateKeys: StateFlow<Set<String>> = morningCheckIns
        .map { list -> list.map { it.dateKey }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val isTodayCompleted: StateFlow<Boolean> = completedDateKeys
        .combine(today) { keys, now -> now.first in keys }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val currentStreak: StateFlow<Int> = completedDateKeys
        .combine(today) { keys, _ -> ChristianCalendarHelper.calculateCurrentStreak(keys) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val bestStreak: StateFlow<Int> = completedDateKeys
        .combine(today) { keys, _ -> ChristianCalendarHelper.calculateBestStreak(keys) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val last7Days: StateFlow<List<DayStreakCell>> = completedDateKeys
        .combine(today) { keys, _ -> ChristianCalendarHelper.buildLast7Days(keys) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            ChristianCalendarHelper.buildLast7Days(emptySet())
        )

    val translations: StateFlow<List<BibleTranslationEntity>> = repo.observeTranslations().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    // Which of the 366 entries is shown: the calendar day plus the user's manual shift
    private fun devotionEntry(offset: (AppPreferences) -> Int) =
        combine(today, prefsRepo.preferencesFlow) { now, p ->
            val shift = if (p.devotionDate == now.first) offset(p) else 0
            com.example.data.seed.DailyDevotionalSeed.shiftDay(now.second, shift)
        }.distinctUntilChanged()

    private val promiseEntry = devotionEntry { it.promiseOffset }
    private val goldenEntry = devotionEntry { it.goldenOffset }

    val dailyPromise: StateFlow<DailyPromiseEntity?> = promiseEntry
        .flatMapLatest { repo.observePromiseForDay(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val goldenVerse: StateFlow<GoldenVerseEntity?> = goldenEntry
        .flatMapLatest { repo.observeGoldenVerseForDay(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val promiseNote: StateFlow<PersonalNoteEntity?> = promiseEntry
        .flatMapLatest { repo.observeNote("PROMISE", "day_$it") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val goldenNote: StateFlow<PersonalNoteEntity?> = goldenEntry
        .flatMapLatest { repo.observeNote("GOLDEN", "day_$it") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun nextPromise() = shiftDevotion(golden = false, reset = false)
    fun todayPromise() = shiftDevotion(golden = false, reset = true)
    fun nextGolden() = shiftDevotion(golden = true, reset = false)
    fun todayGolden() = shiftDevotion(golden = true, reset = true)

    private fun shiftDevotion(golden: Boolean, reset: Boolean) {
        ttsManager.stop()
        refreshToday()
        viewModelScope.launch {
            prefsRepo.shiftDevotion(today.value.first, golden, reset)
            if (golden) com.example.widget.DailyVerseWidgetProvider.refreshAll(app)
        }
    }

    fun resetSettings() {
        ttsManager.stop()
        viewModelScope.launch {
            prefsRepo.resetSettings()
            activateTranslation(com.example.data.seed.SeedScriptureData.RU_TRANSLATION_ID)
            _localFolderTracks.value = emptyList()
            com.example.widget.DailyVerseWidgetProvider.refreshAll(app)
            _statusMessage.value = "Настройки сброшены"
        }
    }

    val allNotes: StateFlow<List<PersonalNoteEntity>> = repo.observeAllNotes().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val bookmarks: StateFlow<List<BookmarkEntity>> = repo.observeBookmarks().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val history: StateFlow<List<ReadingHistoryEntity>> = repo.observeHistory().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val alarms: StateFlow<List<AlarmScheduleEntity>> = repo.observeAlarms().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val readChaptersSet: StateFlow<Set<Pair<Int, Int>>> = repo.observeAllReadChapters()
        .map { list -> list.map { it.bookNumber to it.chapter }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val readCountsByBook: StateFlow<Map<Int, Int>> = repo.observeReadCountsByBook()
        .map { list -> list.associate { it.bookNumber to it.readCount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val planProgressList: StateFlow<List<com.example.data.db.ReadingPlanProgressEntity>> =
        repo.observeAllPlanProgress().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    private val _selectedTab = MutableStateFlow(AppTab.MORNING)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _readerTarget = MutableStateFlow(ReaderTarget())
    val readerTarget: StateFlow<ReaderTarget> = _readerTarget.asStateFlow()

    private var currentScrollIndex: Int = 0
    private var currentVisibleVerse: Int = 1

    val currentBooks: StateFlow<List<BibleBookEntity>> = _readerTarget
        .map { it.translationId }
        .flatMapLatest { tId -> repo.observeBooks(tId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentVerses: StateFlow<List<BibleVerseEntity>> = _readerTarget
        .flatMapLatest { target ->
            repo.observeChapterVerses(target.translationId, target.bookNumber, target.chapter)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availableChaptersForCurrentBook: StateFlow<List<Int>> = _readerTarget
        .flatMapLatest { target ->
            repo.observeAvailableChapters(target.translationId, target.bookNumber)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val loadedBookChapters: StateFlow<Map<Int, Int>> = _readerTarget
        .map { it.translationId }
        .flatMapLatest { tId ->
            repo.observeLoadedMaxChapters(tId).map { list ->
                list.associate { it.bookNumber to it.maxChapter }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val activeLanguage: StateFlow<String> = kotlinx.coroutines.flow.combine(
        translations,
        _readerTarget
    ) { list, target ->
        list.firstOrNull { it.id == target.translationId }?.language
            ?: when {
                target.translationId.contains("uk", ignoreCase = true) -> "uk"
                target.translationId.contains("_en", ignoreCase = true) -> "en"
                else -> "ru"
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "ru")

    // FTS Search state
    private val _searchResults = MutableStateFlow<List<VerseSearchResult>>(emptyList())
    val searchResults: StateFlow<List<VerseSearchResult>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    // Worship Auto-Search state
    private val _worshipSearchResults = MutableStateFlow<List<WorshipTrackItem>>(WorshipAudioApi.curatedPresets)
    val worshipSearchResults: StateFlow<List<WorshipTrackItem>> = _worshipSearchResults.asStateFlow()

    private val _isSearchingWorship = MutableStateFlow(false)
    val isSearchingWorship: StateFlow<Boolean> = _isSearchingWorship.asStateFlow()

    private val _worshipSearchStatus = MutableStateFlow<String?>(null)
    val worshipSearchStatus: StateFlow<String?> = _worshipSearchStatus.asStateFlow()

    private val _localFolderTracks = MutableStateFlow<List<WorshipTrackItem>>(emptyList())
    val localFolderTracks: StateFlow<List<WorshipTrackItem>> = _localFolderTracks.asStateFlow()

    val savedWorshipTracks: StateFlow<List<WorshipTrackItem>> = com.example.audio.SavedWorshipStore.tracks

    private val _downloadingTrackIds = MutableStateFlow<Set<String>>(emptySet())
    val downloadingTrackIds: StateFlow<Set<String>> = _downloadingTrackIds.asStateFlow()

    // Live radio health checker state (stationId -> isReachable)
    private val _stationHealth = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val stationHealth: StateFlow<Map<String, Boolean>> = _stationHealth.asStateFlow()

    private val _isCheckingStations = MutableStateFlow(false)
    val isCheckingStations: StateFlow<Boolean> = _isCheckingStations.asStateFlow()

    // Feedback / Import / Alarm overlay
    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _alarmOverlayLabel = MutableStateFlow<String?>(null)
    val alarmOverlayLabel: StateFlow<String?> = _alarmOverlayLabel.asStateFlow()

    private var positionInitialized = false

    init {
        com.example.audio.SavedWorshipStore.ensureLoaded(app)
        viewModelScope.launch {
            prefsRepo.migrateReadingDefaultsV15()
            val saved = prefsRepo.preferencesFlow.first()
            if (!positionInitialized && saved.lastClosedPosition.bookNumber > 0) {
                positionInitialized = true
                val pos = saved.lastClosedPosition
                _readerTarget.value = ReaderTarget(
                    translationId = saved.activeTranslationId,
                    bookNumber = pos.bookNumber,
                    chapter = pos.chapter,
                    targetVerse = pos.verse,
                    initialScrollIndex = pos.scrollIndex
                )
                currentScrollIndex = pos.scrollIndex
                currentVisibleVerse = pos.verse
            }
            preferences.collect { prefs ->
                if (prefs.localFolderUri.isNotBlank() && _localFolderTracks.value.isEmpty()) {
                    _localFolderTracks.value = WorshipAudioController.scanLocalAudioFolder(app, prefs.localFolderUri)
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        if (_selectedTab.value == AppTab.BIBLE && tab != AppTab.BIBLE) {
            persistCurrentClosedPosition()
        }
        _selectedTab.value = tab
    }

    fun triggerMorningWakeupOverlay(label: String, autoOpenBible: Boolean) {
        _alarmOverlayLabel.value = label
        if (autoOpenBible) {
            _selectedTab.value = AppTab.MORNING
        }
    }

    fun dismissAlarmOverlay(openBible: Boolean) {
        _alarmOverlayLabel.value = null
        if (openBible) {
            _selectedTab.value = AppTab.BIBLE
        }
    }

    fun snoozeMorningAlarm() {
        _alarmOverlayLabel.value = null
        WorshipAudioController.stop(app)
        AlarmScheduler.scheduleSnooze(app, 5)
        _statusMessage.value = "Утреннее расписание отложено на 5 минут"
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    // === Morning Prayer Check-In & Liturgical Calendar ===
    fun toggleTodayMorningCheckIn() {
        val todayKey = ChristianCalendarHelper.todayKey()
        val alreadyDone = todayKey in completedDateKeys.value
        val pos = preferences.value.lastClosedPosition
        val ref = "${pos.bookName} ${pos.chapter}"
        viewModelScope.launch {
            if (alreadyDone) {
                repo.unmarkMorningComplete(todayKey)
                _statusMessage.value = "Отметка за сегодня снята"
            } else {
                repo.markMorningComplete(todayKey, ref)
                _statusMessage.value = "Слава Богу! Утреннее правило отмечено"
            }
        }
    }

    // === Per-Chapter Reading Progress & Daily Reading Plans ===
    fun toggleChapterRead(bookNumber: Int, chapter: Int) {
        val currentlyRead = (bookNumber to chapter) in readChaptersSet.value
        val isUk = preferences.value.uiLanguage == "uk"
        viewModelScope.launch {
            repo.toggleChapterRead(bookNumber, chapter, currentlyRead)
            _statusMessage.value = when {
                !currentlyRead && isUk -> "Розділ позначено прочитаним"
                !currentlyRead -> "Глава отмечена прочитанной"
                isUk -> "Позначку знято"
                else -> "Отметка о прочтении снята"
            }
        }
    }

    fun activateReadingPlan(planId: String) {
        val isUk = preferences.value.uiLanguage == "uk"
        viewModelScope.launch {
            repo.activateReadingPlan(planId)
            val title = com.example.data.seed.ReadingPlansCatalog.planById(planId)?.title(if (isUk) "uk" else "ru")
            _statusMessage.value = if (isUk) "Обрано план: ${title.orEmpty()}" else "Выбран план: ${title.orEmpty()}"
        }
    }

    fun togglePlanDayCompleted(planId: String, dayNumber: Int, totalDays: Int) {
        val isUk = preferences.value.uiLanguage == "uk"
        viewModelScope.launch {
            repo.togglePlanDayCompleted(planId, dayNumber, totalDays)
            _statusMessage.value = if (isUk) "Прогрес плану оновлено" else "Прогресс плана обновлён"
        }
    }

    fun setUiLanguage(lang: String, alsoSwitchBible: Boolean = false) {
        val clean = if (lang.equals("uk", ignoreCase = true)) "uk" else "ru"
        viewModelScope.launch {
            prefsRepo.setUiLanguage(clean)
            com.example.widget.DailyVerseWidgetProvider.refreshAll(app)
            if (alsoSwitchBible) {
                val targetId = if (clean == "uk") {
                    com.example.data.seed.BundledBibleLoader.UK_TRANSLATION_ID
                } else {
                    com.example.data.seed.SeedScriptureData.RU_TRANSLATION_ID
                }
                activateTranslation(targetId)
            }
        }
    }

    // === On-Device Scripture TTS over Worship Music ===
    fun readCurrentChapterTts(startFromVerse: Int = 1) {
        val verses = currentVerses.value
        if (verses.isEmpty()) {
            _statusMessage.value = "В этой главе нет загруженного текста для озвучки"
            return
        }
        val lang = activeLanguage.value
        ttsManager.readChapter(verses, startFromVerse = startFromVerse, langCode = lang)
    }

    fun speakTextTts(text: String, label: String, langCode: String = "ru") {
        ttsManager.speakSingle(text = text, label = label, langCode = langCode)
    }

    fun stopTts() = ttsManager.stop()
    fun skipTtsNext() = ttsManager.skipNextVerse()
    fun skipTtsPrev() = ttsManager.skipPrevVerse()
    fun setTtsRate(rate: Float) = ttsManager.setSpeechRate(rate)
    fun setTtsPreferMale(preferMale: Boolean) = ttsManager.setPreferMaleVoice(preferMale)
    fun setTtsDucking(enabled: Boolean) = ttsManager.setAutoDuckWorship(enabled)
    fun clearTtsError() = ttsManager.clearError()

    // === Reading Navigation & Position Memory ===
    fun openScripture(
        bookNumber: Int,
        chapter: Int,
        verse: Int = 1,
        scrollIndex: Int = 0,
        translationId: String = preferences.value.activeTranslationId,
        savePrevious: Boolean = true
    ) {
        positionInitialized = true
        val current = _readerTarget.value
        if (savePrevious && (current.bookNumber != bookNumber || current.chapter != chapter)) {
            val prevSpec = EthiopianCanonCatalog.bookByNumber(current.bookNumber)
            viewModelScope.launch {
                prefsRepo.savePreviousOpenedPosition(
                    ReadingPosition(
                        translationId = current.translationId,
                        bookNumber = current.bookNumber,
                        bookName = prevSpec.nameRu,
                        chapter = current.chapter,
                        verse = currentVisibleVerse,
                        scrollIndex = currentScrollIndex
                    )
                )
            }
        }

        val targetSpec = EthiopianCanonCatalog.bookByNumber(bookNumber)
        _readerTarget.value = ReaderTarget(
            translationId = translationId,
            bookNumber = bookNumber,
            chapter = chapter,
            targetVerse = verse,
            initialScrollIndex = scrollIndex
        )
        currentScrollIndex = scrollIndex
        currentVisibleVerse = verse
        _selectedTab.value = AppTab.BIBLE

        viewModelScope.launch {
            prefsRepo.saveLastClosedPosition(
                ReadingPosition(
                    translationId = translationId,
                    bookNumber = bookNumber,
                    bookName = targetSpec.nameRu,
                    chapter = chapter,
                    verse = verse,
                    scrollIndex = scrollIndex
                )
            )
            repo.addHistoryEntry(
                translationId = translationId,
                bookNumber = bookNumber,
                bookName = targetSpec.nameRu,
                chapter = chapter,
                verse = verse,
                scrollIndex = scrollIndex
            )
        }
    }

    fun resumeLastClosedPosition() {
        val p = preferences.value.lastClosedPosition
        openScripture(
            bookNumber = p.bookNumber,
            chapter = p.chapter,
            verse = p.verse,
            scrollIndex = p.scrollIndex,
            translationId = p.translationId,
            savePrevious = false
        )
    }

    fun openPreviousPosition() {
        val p = preferences.value.previousOpenedPosition
        openScripture(
            bookNumber = p.bookNumber,
            chapter = p.chapter,
            verse = p.verse,
            scrollIndex = p.scrollIndex,
            translationId = p.translationId,
            savePrevious = true
        )
    }

    fun updateLiveScrollState(firstVisibleIndex: Int, visibleVerse: Int) {
        currentScrollIndex = firstVisibleIndex
        if (visibleVerse > 0) currentVisibleVerse = visibleVerse
    }

    fun persistCurrentClosedPosition() {
        if (!positionInitialized) return
        val target = _readerTarget.value
        val spec = EthiopianCanonCatalog.bookByNumber(target.bookNumber)
        viewModelScope.launch {
            prefsRepo.saveLastClosedPosition(
                ReadingPosition(
                    translationId = target.translationId,
                    bookNumber = target.bookNumber,
                    bookName = spec.nameRu,
                    chapter = target.chapter,
                    verse = currentVisibleVerse,
                    scrollIndex = currentScrollIndex
                )
            )
        }
    }

    // === Full-Text Search (FTS4) ===
    fun searchBible(query: String) {
        viewModelScope.launch {
            _isSearching.value = true
            _searchResults.value = repo.searchVerses(_readerTarget.value.translationId, query)
            _isSearching.value = false
        }
    }

    fun clearSearch() {
        _searchResults.value = emptyList()
    }

    // === Bookmarks & Notes ===
    fun toggleBookmark(verse: BibleVerseEntity, bookName: String, currentlyBookmarked: Boolean) {
        viewModelScope.launch {
            repo.toggleBookmark(
                translationId = verse.translationId,
                bookNumber = verse.bookNumber,
                bookName = bookName,
                chapter = verse.chapter,
                verse = verse.verse,
                excerpt = verse.text,
                currentlyBookmarked = currentlyBookmarked
            )
        }
    }

    fun removeBookmark(id: Int) {
        viewModelScope.launch {
            repo.deleteBookmarkById(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch { repo.clearHistory() }
    }

    fun savePromiseNote(text: String) {
        val p = dailyPromise.value ?: return
        viewModelScope.launch {
            repo.saveNote("PROMISE", "day_${p.dayOfYear}", p.referenceRu, text)
            _statusMessage.value = "Заметка к обетованию сохранена"
        }
    }

    fun saveGoldenNote(text: String) {
        val g = goldenVerse.value ?: return
        viewModelScope.launch {
            repo.saveNote("GOLDEN", "day_${g.dayOfYear}", g.referenceRu, text)
            _statusMessage.value = "Заметка к золотому стиху сохранена"
        }
    }

    fun saveVerseNote(bookNumber: Int, chapter: Int, verse: Int, bookName: String, text: String) {
        val key = "${bookNumber}_${chapter}_$verse"
        val ref = "$bookName $chapter:$verse"
        viewModelScope.launch {
            repo.saveNote("VERSE", key, ref, text)
            _statusMessage.value = "Заметка к стиху сохранена"
        }
    }

    // === Offline Bible Translation Management & SAF Import ===
    fun activateTranslation(translationId: String) {
        viewModelScope.launch {
            repo.setActiveTranslation(translationId)
            prefsRepo.setActiveTranslationId(translationId)

            val current = _readerTarget.value
            val maxByBook = repo.observeLoadedMaxChapters(translationId).let { flow ->
                var map = emptyMap<Int, Int>()
                runCatching {
                    flow.firstOrNull()?.let { list ->
                        map = list.associate { it.bookNumber to it.maxChapter }
                    }
                }
                map
            }
            val currentMax = maxByBook[current.bookNumber] ?: 0
            val nextBook: Int
            val nextChapter: Int
            if (currentMax > 0) {
                nextBook = current.bookNumber
                nextChapter = current.chapter.coerceIn(1, currentMax)
            } else {
                // Fall back to Psalm 22 (or first available book) when switching off a deuterocanonical/Ethiopian book
                nextBook = if ((maxByBook[23] ?: 0) >= 23) 23 else maxByBook.keys.minOrNull() ?: 23
                nextChapter = if (nextBook == 23) 22 else 1
            }

            _readerTarget.value = ReaderTarget(
                translationId = translationId,
                bookNumber = nextBook,
                chapter = nextChapter,
                targetVerse = if (nextBook == current.bookNumber && nextChapter == current.chapter) current.targetVerse else 1,
                initialScrollIndex = 0
            )
            val lang = translations.value.firstOrNull { it.id == translationId }?.language ?: "ru"
            prefsRepo.saveLastClosedPosition(
                ReadingPosition(
                    translationId = translationId,
                    bookNumber = nextBook,
                    bookName = EthiopianCanonCatalog.displayName(nextBook, lang),
                    chapter = nextChapter,
                    verse = 1,
                    scrollIndex = 0
                )
            )
            val label = when (lang) {
                "uk" -> "Українська Біблія"
                "en" -> "English"
                else -> "Русская Библия"
            }
            _statusMessage.value = "Переключено: $label"
        }
    }

    fun importBibleFile(uri: Uri) {
        viewModelScope.launch {
            _statusMessage.value = "Импорт файла Библии..."
            when (val res = importer.importFromUri(uri)) {
                is ImportResult.Success -> {
                    _statusMessage.value =
                        "Импортирован «${res.translationName}» (${res.format}): ${res.verseCount} стихов, ${res.bookCount} книг"
                    val latest = translations.value.maxByOrNull { it.importedAt }
                    if (latest != null) {
                        prefsRepo.setActiveTranslationId(latest.id)
                        _readerTarget.update { it.copy(translationId = latest.id) }
                    }
                }
                is ImportResult.Error -> _statusMessage.value = res.message
            }
        }
    }

    fun deleteTranslation(id: String) {
        if (id.startsWith("eth_ru_starter") || id.startsWith("eth_en_starter") || id == com.example.data.seed.BundledBibleLoader.UK_TRANSLATION_ID) {
            _statusMessage.value = "Встроенный перевод нельзя удалить"
            return
        }
        viewModelScope.launch {
            repo.deleteTranslation(id)
            if (preferences.value.activeTranslationId == id) {
                repo.setActiveTranslation("eth_ru_starter")
                prefsRepo.setActiveTranslationId("eth_ru_starter")
                _readerTarget.update { it.copy(translationId = "eth_ru_starter") }
            }
            _statusMessage.value = "Перевод удалён"
        }
    }

    // === Worship Music Controls ===
    fun setMusicMode(mode: WorshipMusicMode) {
        viewModelScope.launch { prefsRepo.setMusicMode(mode) }
    }

    fun onLocalAudioPicked(uri: Uri, isFallback: Boolean) {
        runCatching {
            app.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val uriStr = uri.toString()
        val name = resolveFileName(uri) ?: "Аудиофайл"
        val p = preferences.value
        val isUk = p.uiLanguage == "uk"
        viewModelScope.launch {
            if (isFallback) {
                prefsRepo.setFallbackLocalAudio(uriStr, name)
                _statusMessage.value = if (isUk) "Резервний файл збережено: $name" else "Резервный трек сохранён: $name"
            } else {
                // Make single file and folder mutually exclusive so Play always starts what the user just picked
                _localFolderTracks.value = emptyList()
                prefsRepo.setLocalFolder("", "")
                prefsRepo.setLocalAudio(uriStr, name)
                prefsRepo.setMusicMode(WorshipMusicMode.LOCAL_FILE)
                val track = WorshipTrackItem(
                    id = uriStr,
                    title = name,
                    subtitle = if (isUk) "Файл із телефона" else "Файл с телефона",
                    url = uriStr,
                    sourceType = if (isUk) "Офлайн" else "Офлайн"
                )
                WorshipAudioController.playTrack(
                    context = app,
                    title = track.title,
                    subtitle = track.subtitle,
                    uri = track.url,
                    volume = p.worshipVolume,
                    fadeInSeconds = 0,
                    fallbackUri = p.fallbackLocalUri,
                    fallbackName = p.fallbackLocalName,
                    playlist = listOf(track),
                    startIndex = 0
                )
                _statusMessage.value = if (isUk) "Увімкнено: $name" else "Включено: $name"
            }
        }
    }

    fun onLocalFolderPicked(treeUri: Uri) {
        runCatching {
            app.contentResolver.takePersistableUriPermission(
                treeUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val folderName = treeUri.lastPathSegment?.substringAfterLast(':').orEmpty().ifBlank { "Папка с музыкой" }
        val scanned = WorshipAudioController.scanLocalAudioFolder(app, treeUri.toString())
        val p = preferences.value
        val isUk = p.uiLanguage == "uk"
        _localFolderTracks.value = scanned
        viewModelScope.launch {
            // Clear previous single file selection so folder playback is unambiguous
            prefsRepo.setLocalAudio("", "")
            prefsRepo.setLocalFolder(treeUri.toString(), folderName)
            prefsRepo.setMusicMode(WorshipMusicMode.LOCAL_FILE)
            if (scanned.isNotEmpty()) {
                val first = scanned.first()
                WorshipAudioController.playTrack(
                    context = app,
                    title = first.title,
                    subtitle = first.subtitle,
                    uri = first.url,
                    volume = p.worshipVolume,
                    fadeInSeconds = 0,
                    fallbackUri = p.fallbackLocalUri,
                    fallbackName = p.fallbackLocalName,
                    playlist = scanned,
                    startIndex = 0
                )
                _statusMessage.value = if (isUk) "Папка: ${scanned.size} треків • грає перший" else "Найдено треков: ${scanned.size} • играет первый"
            } else {
                _statusMessage.value = if (isUk) "У папці не знайдено аудіофайлів" else "В выбранной папке не найдены аудиофайлы"
            }
        }
    }

    fun saveStreamSource(url: String, title: String) {
        viewModelScope.launch {
            prefsRepo.setSavedStream(url.trim(), title.trim().ifBlank { "Поток прославления" })
            prefsRepo.setMusicMode(WorshipMusicMode.SAVED_URL)
            _statusMessage.value = "Источник потока сохранён"
        }
    }

    fun updateSearchConfig(keywords: String, language: String, style: String, vocalMode: WorshipVocalMode) {
        viewModelScope.launch {
            prefsRepo.setSearchConfig(keywords, language, style, vocalMode)
        }
    }

    fun searchAndOptionallyPlayWorship(
        keywords: String,
        language: String,
        style: String,
        vocalMode: WorshipVocalMode,
        autoPlayFirst: Boolean
    ) {
        viewModelScope.launch {
            prefsRepo.setSearchConfig(keywords, language, style, vocalMode)
            _isSearchingWorship.value = true
            _worshipSearchStatus.value = "Поиск музыки прославления..."
            val result = WorshipAudioApi.searchWorshipAudio(keywords, language, style, vocalMode)
            _isSearchingWorship.value = false

            result.onSuccess { list ->
                _worshipSearchResults.value = list
                _worshipSearchStatus.value = "Найдено источников: ${list.size}"
                if (autoPlayFirst && list.isNotEmpty()) {
                    playTrackItem(list.first(), list, 0)
                }
            }.onFailure { err ->
                _worshipSearchStatus.value = err.message
                val fallback = preferences.value.fallbackLocalUri
                if (autoPlayFirst) {
                    if (fallback.isNotBlank()) {
                        WorshipAudioController.playTrack(
                            context = app,
                            title = preferences.value.fallbackLocalName.ifBlank { "Резервный трек" },
                            subtitle = "Офлайн-резерв (сеть недоступна)",
                            uri = fallback,
                            volume = preferences.value.worshipVolume,
                            fadeInSeconds = preferences.value.fadeInSeconds,
                            fallbackUri = fallback,
                            fallbackName = preferences.value.fallbackLocalName
                        )
                    } else {
                        WorshipAudioController.playTrack(
                            context = app,
                            title = "Рассветный аккорд (встроенный)",
                            subtitle = "Офлайн-фон (сеть недоступна)",
                            uri = "",
                            volume = preferences.value.worshipVolume,
                            fadeInSeconds = preferences.value.fadeInSeconds
                        )
                    }
                }
            }
        }
    }

    fun playTrackItem(item: WorshipTrackItem, playlist: List<WorshipTrackItem> = listOf(item), index: Int = 0) {
        val p = preferences.value
        val playbackUri = item.effectivePlaybackUrl
        val normalizedPlaylist = playlist.map { it.copy(url = it.effectivePlaybackUrl) }
        WorshipAudioController.playTrack(
            context = app,
            title = item.title,
            subtitle = item.subtitle,
            uri = playbackUri,
            volume = p.worshipVolume,
            fadeInSeconds = 0, // Instant start on manual tap (long fade-in is strictly for alarm wakeup)
            fallbackUri = p.fallbackLocalUri,
            fallbackName = p.fallbackLocalName,
            playlist = normalizedPlaylist,
            startIndex = index
        )
    }

    fun toggleSaveWorshipTrack(item: WorshipTrackItem) {
        val isUk = preferences.value.uiLanguage == "uk"
        val alreadySaved = com.example.audio.SavedWorshipStore.isSaved(item.id) ||
            com.example.audio.SavedWorshipStore.isSaved(item.remoteUrl.ifBlank { item.url })
        if (alreadySaved) {
            com.example.audio.SavedWorshipStore.remove(app, item)
            _statusMessage.value = if (isUk) "Прибрано з «Мої пісні»" else "Убрано из «Мои песни»"
        } else {
            com.example.audio.SavedWorshipStore.saveOrUpdate(app, item)
            _statusMessage.value = if (isUk) "Додано в «Мої пісні»" else "Добавлено в «Мои песни»"
        }
    }

    fun downloadWorshipTrack(item: WorshipTrackItem) {
        val isUk = preferences.value.uiLanguage == "uk"
        if (item.id in _downloadingTrackIds.value) return
        if (item.isLiveStream || !item.isDownloadable) {
            toggleSaveWorshipTrack(item)
            return
        }
        viewModelScope.launch {
            _downloadingTrackIds.update { it + item.id }
            _statusMessage.value = if (isUk) "Завантаження в додаток..." else "Скачиваю песню в приложение..."
            val res = WorshipAudioApi.downloadTrackToOffline(app, item)
            _downloadingTrackIds.update { it - item.id }
            res.onSuccess { offlineTrack ->
                com.example.audio.SavedWorshipStore.saveOrUpdate(app, offlineTrack)
                _statusMessage.value = if (isUk) {
                    "Збережено офлайн: ${offlineTrack.title}"
                } else {
                    "Сохранено офлайн: ${offlineTrack.title}"
                }
            }.onFailure { err ->
                // Save as stream link so the user doesn't lose the song they found
                com.example.audio.SavedWorshipStore.saveOrUpdate(app, item)
                _statusMessage.value = err.message ?: if (isUk) {
                    "Не вдалося завантажити файл — збережено як посилання"
                } else {
                    "Не удалось скачать файл — сохранено как ссылка"
                }
            }
        }
    }

    fun removeSavedWorshipTrack(item: WorshipTrackItem) {
        val isUk = preferences.value.uiLanguage == "uk"
        com.example.audio.SavedWorshipStore.remove(app, item)
        _statusMessage.value = if (isUk) "Видалено зі збережених" else "Удалено из сохранённых"
    }

    fun retryLastWorshipStream() {
        val p = preferences.value
        WorshipAudioController.retryLastStream(
            context = app,
            volume = p.worshipVolume,
            fallbackUri = p.fallbackLocalUri,
            fallbackName = p.fallbackLocalName
        )
    }

    fun playInstantOfflinePad() {
        val p = preferences.value
        val isUk = p.uiLanguage == "uk"
        WorshipAudioController.playTrack(
            context = app,
            title = if (isUk) "Тихий фон (офлайн)" else "Тихий фон (офлайн)",
            subtitle = if (isUk) "Для молитви • без інтернету" else "Для молитвы • без интернета",
            uri = "",
            volume = p.worshipVolume,
            fadeInSeconds = 0
        )
    }

    fun playQuickRadioPreset() {
        val preset = WorshipAudioApi.curatedPresets.firstOrNull() ?: return
        playTrackItem(preset, WorshipAudioApi.curatedPresets, 0)
    }

    fun playCurrentConfiguredWorship(useAlarmFade: Boolean = false) {
        val p = preferences.value
        val isUk = p.uiLanguage == "uk"
        val effectiveFade = if (useAlarmFade) p.fadeInSeconds else 0
        when (p.musicMode) {
            WorshipMusicMode.LOCAL_FILE -> {
                if (_localFolderTracks.value.isNotEmpty()) {
                    val first = _localFolderTracks.value.first()
                    WorshipAudioController.playTrack(
                        context = app,
                        title = first.title,
                        subtitle = first.subtitle,
                        uri = first.url,
                        volume = p.worshipVolume,
                        fadeInSeconds = effectiveFade,
                        fallbackUri = p.fallbackLocalUri,
                        fallbackName = p.fallbackLocalName,
                        playlist = _localFolderTracks.value,
                        startIndex = 0
                    )
                } else if (p.localAudioUri.isNotBlank()) {
                    WorshipAudioController.playTrack(
                        app,
                        p.localAudioName.ifBlank { if (isUk) "Моя пісня" else "Моя песня" },
                        if (isUk) "Файл із телефона" else "Файл с телефона",
                        p.localAudioUri,
                        p.worshipVolume,
                        effectiveFade,
                        p.fallbackLocalUri,
                        p.fallbackLocalName
                    )
                } else if (p.fallbackLocalUri.isNotBlank()) {
                    WorshipAudioController.playTrack(
                        app,
                        p.fallbackLocalName.ifBlank { if (isUk) "Резервна пісня" else "Резервная песня" },
                        if (isUk) "Файл із телефона" else "Файл с телефона",
                        p.fallbackLocalUri,
                        p.worshipVolume,
                        effectiveFade
                    )
                } else {
                    WorshipAudioController.playTrack(
                        context = app,
                        title = if (isUk) "Тихий фон (офлайн)" else "Тихий фон (офлайн)",
                        subtitle = if (isUk) "Для молитви • без інтернету" else "Для молитвы • без интернета",
                        uri = "",
                        volume = p.worshipVolume,
                        fadeInSeconds = effectiveFade
                    )
                }
            }
            WorshipMusicMode.SAVED_URL -> {
                WorshipAudioController.playTrack(
                    app,
                    p.savedStreamTitle.ifBlank { if (isUk) "Християнське радіо" else "Христианское радио" },
                    if (isUk) "Прямий ефір" else "Прямой эфир",
                    p.savedStreamUrl,
                    p.worshipVolume,
                    effectiveFade,
                    p.fallbackLocalUri,
                    p.fallbackLocalName
                )
            }
            WorshipMusicMode.AUTO_SEARCH -> {
                searchAndOptionallyPlayWorship(
                    p.searchKeywords,
                    p.searchLanguage,
                    p.searchStyle,
                    p.searchVocalMode,
                    autoPlayFirst = true
                )
            }
        }
    }

    fun togglePlayPause() {
        val current = WorshipAudioController.state.value
        val p = preferences.value
        if (current.isPlaying) {
            WorshipAudioController.togglePlayPause(app)
            return
        }
        val needsFreshStart = when {
            current.currentUri.isBlank() -> true
            p.musicMode == WorshipMusicMode.LOCAL_FILE &&
                p.localAudioUri.isNotBlank() &&
                current.currentUri != p.localAudioUri -> true
            p.musicMode == WorshipMusicMode.SAVED_URL &&
                p.savedStreamUrl.isNotBlank() &&
                current.currentUri != p.savedStreamUrl -> true
            else -> false
        }
        if (needsFreshStart) {
            playCurrentConfiguredWorship(useAlarmFade = false)
        } else {
            WorshipAudioController.togglePlayPause(app)
        }
    }

    fun stopMusic() = WorshipAudioController.stop(app)

    fun setWorshipVolume(volume: Float) {
        viewModelScope.launch { prefsRepo.setWorshipVolume(volume) }
        WorshipAudioController.setVolume(app, volume)
    }

    fun setFadeInSeconds(seconds: Int) {
        viewModelScope.launch { prefsRepo.setFadeInSeconds(seconds) }
    }

    fun setSleepTimerMinutes(minutes: Int) {
        viewModelScope.launch { prefsRepo.setSleepTimerMinutes(minutes) }
        WorshipAudioController.setSleepTimer(app, minutes)
    }

    fun playNextTrack() {
        val p = preferences.value
        WorshipAudioController.playNext(app, p.worshipVolume, 0, p.fallbackLocalUri, p.fallbackLocalName)
    }

    fun playPrevTrack() {
        val p = preferences.value
        WorshipAudioController.playPrevious(app, p.worshipVolume, 0, p.fallbackLocalUri, p.fallbackLocalName)
    }

    fun seekWorshipTo(positionMs: Long) = WorshipAudioController.seekTo(app, positionMs)
    fun seekWorshipBy(deltaMs: Long) = WorshipAudioController.seekBy(app, deltaMs)

    // === Alarm Schedules ===
    fun saveAlarmSchedule(alarm: AlarmScheduleEntity) {
        viewModelScope.launch {
            val savedId = if (alarm.id == 0) {
                repo.saveAlarm(alarm)
            } else {
                repo.updateAlarm(alarm)
                alarm.id
            }
            val saved = alarm.copy(id = savedId)
            AlarmScheduler.schedule(app, saved)
            _statusMessage.value = if (saved.enabled) {
                "Будильник установлен на %02d:%02d".format(saved.hour, saved.minute)
            } else {
                "Расписание сохранено (выключено)"
            }
        }
    }

    fun toggleAlarmEnabled(alarm: AlarmScheduleEntity, enabled: Boolean) {
        val updated = alarm.copy(enabled = enabled)
        viewModelScope.launch {
            repo.updateAlarm(updated)
            AlarmScheduler.schedule(app, updated)
        }
    }

    fun deleteAlarm(alarm: AlarmScheduleEntity) {
        viewModelScope.launch {
            AlarmScheduler.cancel(app, alarm.id)
            repo.deleteAlarmById(alarm.id)
            _statusMessage.value = "Расписание удалено"
        }
    }

    fun disableAllAlarms() {
        val currentAlarms = alarms.value
        currentAlarms.forEach { alarm ->
            AlarmScheduler.cancel(app, alarm.id)
        }
        viewModelScope.launch {
            currentAlarms.filter { it.enabled }.forEach { alarm ->
                repo.updateAlarm(alarm.copy(enabled = false))
            }
        }
    }

    fun stopAllAudioForExit() {
        ttsManager.stop()
        WorshipAudioController.stop(app)
    }

    // === Theme & Reading Preferences ===
    fun setThemeMode(mode: ThemeMode) { viewModelScope.launch { prefsRepo.setThemeMode(mode) } }
    fun setAccentColorPreset(preset: com.example.data.prefs.AccentColorPreset) {
        viewModelScope.launch { prefsRepo.setAccentColorPreset(preset) }
    }
    fun setNeonIntensity(v: Float) { viewModelScope.launch { prefsRepo.setNeonIntensity(v) } }
    fun setReadingNeonDimmer(v: Float) { viewModelScope.launch { prefsRepo.setReadingNeonDimmer(v) } }
    fun setBibleFontStyle(s: BibleFontStyle) { viewModelScope.launch { prefsRepo.setBibleFontStyle(s) } }
    fun setBibleFontSize(sz: Float) { viewModelScope.launch { prefsRepo.setBibleFontSize(sz) } }
    fun setBibleLineHeight(h: Float) { viewModelScope.launch { prefsRepo.setBibleLineHeight(h) } }
    fun setBibleHorizontalPadding(p: Float) { viewModelScope.launch { prefsRepo.setBibleHorizontalPadding(p) } }
    fun setBibleReadingMode(m: BibleReadingMode) { viewModelScope.launch { prefsRepo.setBibleReadingMode(m) } }
    fun setPassageRange(start: Int, end: Int) { viewModelScope.launch { prefsRepo.setPassageRange(start, end) } }
    fun setMorningPrayerText(text: String) { viewModelScope.launch { prefsRepo.setMorningPrayerText(text) } }
    fun setMorningBlocks(blocks: List<MorningBlockConfig>) { viewModelScope.launch { prefsRepo.setMorningBlocks(blocks) } }
    fun setBiblePickerGridMode(grid: Boolean) { viewModelScope.launch { prefsRepo.setBiblePickerGridMode(grid) } }

    fun toggleFavoriteStation(stationId: String) {
        viewModelScope.launch {
            prefsRepo.toggleFavoriteStation(stationId)
        }
    }

    fun playFavoriteOrFirstRadio() {
        val favIds = preferences.value.favoriteStationIds
        val saved = savedWorshipTracks.value
        val presets = WorshipAudioApi.curatedPresets
        val firstFav = presets.firstOrNull { it.id in favIds }
            ?: saved.firstOrNull { it.id in favIds }
            ?: presets.firstOrNull()
            ?: return
        val sourceList = if (firstFav in presets) presets else saved
        val idx = sourceList.indexOfFirst { it.id == firstFav.id }.coerceAtLeast(0)
        playTrackItem(firstFav, sourceList, idx)
    }

    fun checkAllCuratedStations() {
        if (_isCheckingStations.value) return
        val isUk = preferences.value.uiLanguage == "uk"
        viewModelScope.launch {
            _isCheckingStations.value = true
            _stationHealth.value = emptyMap()
            val results = kotlinx.coroutines.coroutineScope {
                WorshipAudioApi.curatedPresets.map { preset ->
                    launch {
                        val ok = WorshipAudioApi.probeStationHealth(preset.url)
                        _stationHealth.update { it + (preset.id to ok) }
                    }
                }
            }
            results.forEach { it.join() }
            val okCount = _stationHealth.value.values.count { it }
            val total = WorshipAudioApi.curatedPresets.size
            _isCheckingStations.value = false
            _statusMessage.value = if (isUk) {
                "Перевірено: $okCount із $total станцій зараз онлайн"
            } else {
                "Проверено: $okCount из $total станций сейчас онлайн"
            }
        }
    }

    fun exportBackupToUri(uri: Uri) {
        val isUk = preferences.value.uiLanguage == "uk"
        viewModelScope.launch {
            runCatching {
                val json = com.example.data.backup.LocalBackupManager.exportToJson(repo, prefsRepo)
                app.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                } ?: error("Не удалось открыть файл для записи")
            }.onSuccess {
                _statusMessage.value = if (isUk) {
                    "Резервну копію збережено у файл"
                } else {
                    "Резервная копия сохранена в файл"
                }
            }.onFailure {
                _statusMessage.value = if (isUk) {
                    "Не вдалося зберегти копію"
                } else {
                    "Не удалось сохранить копию"
                }
            }
        }
    }

    fun importBackupFromUri(uri: Uri) {
        val isUk = preferences.value.uiLanguage == "uk"
        viewModelScope.launch {
            runCatching {
                val json = app.contentResolver.openInputStream(uri)?.use { input ->
                    input.bufferedReader(Charsets.UTF_8).readText()
                } ?: error("Не удалось прочитать файл")
                com.example.data.backup.LocalBackupManager.restoreFromJson(json, repo, prefsRepo).getOrThrow()
            }.onSuccess { summary ->
                _statusMessage.value = if (isUk) {
                    "Відновлено: закладок ${summary.bookmarks}, нотаток ${summary.notes}, днів ${summary.checkIns}"
                } else {
                    "Восстановлено: закладок ${summary.bookmarks}, заметок ${summary.notes}, дней ${summary.checkIns}"
                }
            }.onFailure {
                _statusMessage.value = if (isUk) {
                    "Помилка відновлення файлу"
                } else {
                    "Ошибка восстановления файла"
                }
            }
        }
    }

    fun shareText(title: String, body: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, "$title\n\n$body")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(sendIntent, "Поделиться словом").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        app.startActivity(chooser)
    }

    fun shareVersePostcard(
        title: String,
        verseText: String,
        reference: String,
        style: com.example.ui.share.VerseCardStyle
    ) {
        val ok = com.example.ui.share.VerseCardRenderer.shareVerseCard(
            context = app,
            title = title,
            verseText = verseText,
            reference = reference,
            style = style
        )
        if (!ok) {
            shareText(title, "«$verseText» — $reference")
        }
    }

    private fun resolveFileName(uri: Uri): String? {
        return runCatching {
            app.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
        }.getOrNull()
    }

    override fun onCleared() {
        ttsManager.release()
        super.onCleared()
    }
}
