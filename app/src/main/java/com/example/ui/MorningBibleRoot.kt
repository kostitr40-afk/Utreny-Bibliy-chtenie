package com.example.ui

import android.app.Activity
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.UiStrings
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.ChristianDawnCrossArt
import com.example.ui.screens.AlarmScheduleScreen
import com.example.ui.screens.BibleReaderScreen
import com.example.ui.screens.MorningHomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WorshipMusicScreen
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalSacredNeon
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.MorningBibleTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MorningBibleRoot(viewModel: MorningBibleViewModel) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val tab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val translations by viewModel.translations.collectAsStateWithLifecycle()
    val dayOfYear by viewModel.dayOfYear.collectAsStateWithLifecycle()
    val promise by viewModel.dailyPromise.collectAsStateWithLifecycle()
    val golden by viewModel.goldenVerse.collectAsStateWithLifecycle()
    val promiseNote by viewModel.promiseNote.collectAsStateWithLifecycle()
    val goldenNote by viewModel.goldenNote.collectAsStateWithLifecycle()
    val alarms by viewModel.alarms.collectAsStateWithLifecycle()
    val readerTarget by viewModel.readerTarget.collectAsStateWithLifecycle()
    val books by viewModel.currentBooks.collectAsStateWithLifecycle()
    val verses by viewModel.currentVerses.collectAsStateWithLifecycle()
    val chapters by viewModel.availableChaptersForCurrentBook.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()
    val worshipResults by viewModel.worshipSearchResults.collectAsStateWithLifecycle()
    val isSearchingWorship by viewModel.isSearchingWorship.collectAsStateWithLifecycle()
    val worshipSearchStatus by viewModel.worshipSearchStatus.collectAsStateWithLifecycle()
    val localFolderTracks by viewModel.localFolderTracks.collectAsStateWithLifecycle()
    val savedWorshipTracks by viewModel.savedWorshipTracks.collectAsStateWithLifecycle()
    val downloadingTrackIds by viewModel.downloadingTrackIds.collectAsStateWithLifecycle()
    val stationHealth by viewModel.stationHealth.collectAsStateWithLifecycle()
    val isCheckingStations by viewModel.isCheckingStations.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val alarmOverlayLabel by viewModel.alarmOverlayLabel.collectAsStateWithLifecycle()
    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()
    val completedDateKeys by viewModel.completedDateKeys.collectAsStateWithLifecycle()
    val isTodayCompleted by viewModel.isTodayCompleted.collectAsStateWithLifecycle()
    val currentStreak by viewModel.currentStreak.collectAsStateWithLifecycle()
    val bestStreak by viewModel.bestStreak.collectAsStateWithLifecycle()
    val last7Days by viewModel.last7Days.collectAsStateWithLifecycle()
    val seedingStatus by viewModel.seedingStatus.collectAsStateWithLifecycle()
    val loadedBookChapters by viewModel.loadedBookChapters.collectAsStateWithLifecycle()
    val activeLanguage by viewModel.activeLanguage.collectAsStateWithLifecycle()
    val readChaptersSet by viewModel.readChaptersSet.collectAsStateWithLifecycle()
    val readCountsByBook by viewModel.readCountsByBook.collectAsStateWithLifecycle()
    val planProgressList by viewModel.planProgressList.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showExitDialog by remember { mutableStateOf(false) }
    val rootContext = LocalContext.current
    LaunchedEffect(statusMessage) {
        if (!statusMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusMessage!!)
            viewModel.clearStatusMessage()
        }
    }
    LaunchedEffect(ttsState.errorMessage) {
        if (!ttsState.errorMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(ttsState.errorMessage!!)
            viewModel.clearTtsError()
        }
    }

    // Apply gentler neon glow while reading Scripture
    val effectiveNeon = if (tab == AppTab.BIBLE) {
        prefs.neonIntensity * (1f - prefs.readingNeonDimmer * 0.78f)
    } else {
        prefs.neonIntensity
    }

    val appStrings = remember(prefs.uiLanguage) { UiStrings.forLang(prefs.uiLanguage) }

    CompositionLocalProvider(LocalAppStrings provides appStrings) {
        MorningBibleTheme(
            themeMode = prefs.themeMode,
            accentColorPreset = prefs.accentColorPreset,
            neonIntensity = effectiveNeon
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 700.dp

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!useRail) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                if (tab != AppTab.MUSIC && (playerState.isPlaying || playerState.isBuffering)) {
                                    com.example.ui.components.GlobalMiniPlayerBar(
                                        playerState = playerState,
                                        onOpenMusicTab = { viewModel.selectTab(AppTab.MUSIC) },
                                        onTogglePlayPause = viewModel::togglePlayPause,
                                        onStop = viewModel::stopMusic
                                    )
                                }
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                AppTab.entries.forEach { item ->
                                    val selected = tab == item
                                    val tabLabel = localizedTabLabel(item, appStrings)
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item) },
                                        modifier = Modifier.testTag("nav_${item.name.lowercase()}"),
                                        icon = {
                                            Icon(
                                                imageVector = tabIcon(item, selected),
                                                contentDescription = tabLabel
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tabLabel,
                                                fontSize = 10.sp,
                                                letterSpacing = (-0.2).sp,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        )
                                    )
                                }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useRail) {
                            NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                                Spacer(Modifier.height(12.dp))
                                AppTab.entries.forEach { item ->
                                    val selected = tab == item
                                    val tabLabel = localizedTabLabel(item, appStrings)
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item) },
                                        icon = { Icon(tabIcon(item, selected), contentDescription = tabLabel) },
                                        label = { Text(tabLabel) }
                                    )
                                }
                            }
                        }

                    Box(
                        modifier = Modifier.weight(1f).fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentModifier = Modifier.fillMaxSize().widthIn(max = 680.dp)
                        when (tab) {
                            AppTab.MORNING -> MorningHomeScreen(
                                dayOfYear = dayOfYear,
                                preferences = prefs,
                                playerState = playerState,
                                ttsState = ttsState,
                                todayFeast = viewModel.todayFeast,
                                currentStreak = currentStreak,
                                bestStreak = bestStreak,
                                last7Days = last7Days,
                                completedDateKeys = completedDateKeys,
                                isTodayCompleted = isTodayCompleted,
                                planProgressList = planProgressList,
                                activeBibleLanguage = activeLanguage,
                                onActivateReadingPlan = viewModel::activateReadingPlan,
                                onTogglePlanDayComplete = viewModel::togglePlanDayCompleted,
                                dailyPromise = promise,
                                goldenVerse = golden,
                                promiseNote = promiseNote,
                                goldenNote = goldenNote,
                                alarms = alarms,
                                onToggleTodayComplete = viewModel::toggleTodayMorningCheckIn,
                                onSpeakText = { text, label -> viewModel.speakTextTts(text, label) },
                                onStopTts = viewModel::stopTts,
                                onResumeLastClosed = viewModel::resumeLastClosedPosition,
                                onOpenPrevious = viewModel::openPreviousPosition,
                                onOpenPassage = { b, c, v -> viewModel.openScripture(b, c, v) },
                                onSavePromiseNote = viewModel::savePromiseNote,
                                onSaveGoldenNote = viewModel::saveGoldenNote,
                                onSavePrayerText = viewModel::setMorningPrayerText,
                                onNextPromise = viewModel::nextPromise,
                                onTodayPromise = viewModel::todayPromise,
                                onNextGolden = viewModel::nextGolden,
                                onTodayGolden = viewModel::todayGolden,
                                onShare = viewModel::shareText,
                                onSharePostcard = viewModel::shareVersePostcard,
                                onPlayPauseWorship = viewModel::togglePlayPause,
                                onStartWorship = { viewModel.playCurrentConfiguredWorship(useAlarmFade = false) },
                                onPlayOfflinePad = viewModel::playInstantOfflinePad,
                                onPlayQuickRadio = viewModel::playQuickRadioPreset,
                                onPlayFavoriteRadio = viewModel::playFavoriteOrFirstRadio,
                                onSetSleepTimer = viewModel::setSleepTimerMinutes,
                                onOpenMusicTab = { viewModel.selectTab(AppTab.MUSIC) },
                                onOpenAlarmTab = { viewModel.selectTab(AppTab.ALARM) },
                                onTestMorningWakeup = {
                                    viewModel.playCurrentConfiguredWorship(useAlarmFade = true)
                                    viewModel.triggerMorningWakeupOverlay("Утренняя молитва", autoOpenBible = true)
                                },
                                onRequestExit = { showExitDialog = true },
                                modifier = contentModifier
                            )

                            AppTab.BIBLE -> BibleReaderScreen(
                                preferences = prefs,
                                readerTarget = readerTarget,
                                books = books,
                                verses = verses,
                                availableChapters = chapters,
                                loadedBookChapters = loadedBookChapters,
                                readChaptersSet = readChaptersSet,
                                readCountsByBook = readCountsByBook,
                                onToggleChapterRead = viewModel::toggleChapterRead,
                                onSetPickerGridMode = viewModel::setBiblePickerGridMode,
                                activeLanguage = activeLanguage,
                                translations = translations,
                                bookmarks = bookmarks,
                                history = history,
                                searchResults = searchResults,
                                isSearching = isSearching,
                                ttsState = ttsState,
                                onReadChapterTts = viewModel::readCurrentChapterTts,
                                onStopTts = viewModel::stopTts,
                                onSkipTtsPrev = viewModel::skipTtsPrev,
                                onSkipTtsNext = viewModel::skipTtsNext,
                                onSetTtsRate = viewModel::setTtsRate,
                                onSetTtsPreferMale = viewModel::setTtsPreferMale,
                                onSetTtsDucking = viewModel::setTtsDucking,
                                onSelectScripture = { b, c, v -> viewModel.openScripture(b, c, v) },
                                onLiveScrollChanged = viewModel::updateLiveScrollState,
                                onPersistClosedPosition = viewModel::persistCurrentClosedPosition,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onRemoveBookmark = viewModel::removeBookmark,
                                onClearHistory = viewModel::clearHistory,
                                onSearch = viewModel::searchBible,
                                onClearSearch = viewModel::clearSearch,
                                onSaveVerseNote = viewModel::saveVerseNote,
                                onShareVerse = viewModel::shareText,
                                onSwitchTranslation = viewModel::activateTranslation,
                                onSetReadingGlowDimmer = viewModel::setReadingNeonDimmer,
                                onSetFontStyle = viewModel::setBibleFontStyle,
                                onSetFontSize = viewModel::setBibleFontSize,
                                onSetLineHeight = viewModel::setBibleLineHeight,
                                onSetHorizontalPadding = viewModel::setBibleHorizontalPadding,
                                onSetReadingMode = viewModel::setBibleReadingMode,
                                onSetPassageRange = viewModel::setPassageRange,
                                onOpenImportSettings = { viewModel.selectTab(AppTab.SETTINGS) },
                                modifier = contentModifier
                            )

                            AppTab.MUSIC -> WorshipMusicScreen(
                                preferences = prefs,
                                playerState = playerState,
                                searchResults = worshipResults,
                                isSearching = isSearchingWorship,
                                searchStatus = worshipSearchStatus,
                                localFolderTracks = localFolderTracks,
                                savedTracks = savedWorshipTracks,
                                downloadingTrackIds = downloadingTrackIds,
                                favoriteStationIds = prefs.favoriteStationIds,
                                stationHealth = stationHealth,
                                isCheckingStations = isCheckingStations,
                                onSetMusicMode = viewModel::setMusicMode,
                                onLocalAudioPicked = viewModel::onLocalAudioPicked,
                                onLocalFolderPicked = viewModel::onLocalFolderPicked,
                                onSaveStream = viewModel::saveStreamSource,
                                onSearchWorship = viewModel::searchAndOptionallyPlayWorship,
                                onPlayTrackItem = viewModel::playTrackItem,
                                onToggleSaveTrack = viewModel::toggleSaveWorshipTrack,
                                onToggleFavoriteStation = viewModel::toggleFavoriteStation,
                                onCheckStations = viewModel::checkAllCuratedStations,
                                onDownloadTrack = viewModel::downloadWorshipTrack,
                                onRemoveSavedTrack = viewModel::removeSavedWorshipTrack,
                                onPlayConfigured = viewModel::playCurrentConfiguredWorship,
                                onRetryStream = viewModel::retryLastWorshipStream,
                                onTogglePlayPause = viewModel::togglePlayPause,
                                onStop = viewModel::stopMusic,
                                onPlayNext = viewModel::playNextTrack,
                                onPlayPrev = viewModel::playPrevTrack,
                                onSeekTo = viewModel::seekWorshipTo,
                                onSeekBy = viewModel::seekWorshipBy,
                                onSetVolume = viewModel::setWorshipVolume,
                                onSetFadeInSeconds = viewModel::setFadeInSeconds,
                                onSetSleepTimerMinutes = viewModel::setSleepTimerMinutes,
                                modifier = contentModifier
                            )

                            AppTab.ALARM -> AlarmScheduleScreen(
                                alarms = alarms,
                                onSaveAlarm = viewModel::saveAlarmSchedule,
                                onToggleAlarm = viewModel::toggleAlarmEnabled,
                                onDeleteAlarm = viewModel::deleteAlarm,
                                modifier = contentModifier
                            )

                            AppTab.SETTINGS -> SettingsScreen(
                                preferences = prefs,
                                translations = translations,
                                onSetUiLanguage = viewModel::setUiLanguage,
                                onSetThemeMode = viewModel::setThemeMode,
                                onSetAccentColorPreset = viewModel::setAccentColorPreset,
                                onSetNeonIntensity = viewModel::setNeonIntensity,
                                onSetReadingNeonDimmer = viewModel::setReadingNeonDimmer,
                                onSetBibleFontStyle = viewModel::setBibleFontStyle,
                                onSetBibleFontSize = viewModel::setBibleFontSize,
                                onSetBibleReadingMode = viewModel::setBibleReadingMode,
                                onActivateTranslation = viewModel::activateTranslation,
                                onDeleteTranslation = viewModel::deleteTranslation,
                                onImportBibleUri = viewModel::importBibleFile,
                                onUpdateMorningBlocks = viewModel::setMorningBlocks,
                                onExportBackupUri = viewModel::exportBackupToUri,
                                onImportBackupUri = viewModel::importBackupFromUri,
                                onResetSettings = viewModel::resetSettings,
                                onRequestExit = { showExitDialog = true },
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }

            // === Lockscreen Morning Wakeup Overlay with Smooth Sunrise Ramp ===
            AnimatedVisibility(
                visible = alarmOverlayLabel != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                val timeText = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }
                val tokens = LocalSacredNeon.current
                val context = LocalContext.current
                val sunriseProgress = remember { Animatable(0f) }

                LaunchedEffect(alarmOverlayLabel) {
                    sunriseProgress.snapTo(0f)
                    sunriseProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 15_000, easing = LinearEasing)
                    )
                }

                // Gently ramp screen brightness during dawn wakeup and restore when dismissed
                LaunchedEffect(sunriseProgress.value) {
                    val window = (context as? Activity)?.window ?: return@LaunchedEffect
                    val lp = window.attributes
                    lp.screenBrightness = (0.10f + 0.75f * sunriseProgress.value).coerceIn(0.10f, 0.85f)
                    window.attributes = lp
                }
                DisposableEffect(Unit) {
                    onDispose {
                        val window = (context as? Activity)?.window ?: return@onDispose
                        val lp = window.attributes
                        lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                        window.attributes = lp
                    }
                }

                val p = sunriseProgress.value
                val scheme = MaterialTheme.colorScheme
                val skyTop = lerp(scheme.background, scheme.surfaceContainerHigh, p)
                val skyMid = lerp(scheme.surface, scheme.primary, p * 0.52f)
                val skyHorizon = lerp(scheme.background, tokens.sacredGold, (p * 0.78f).coerceIn(0f, 0.78f))
                val overlayTextColor = if (tokens.isDark) scheme.onBackground else Color.White
                val overlaySubColor = if (tokens.isDark) scheme.onSurfaceVariant else Color.White.copy(alpha = 0.88f)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to skyTop,
                                0.58f to skyMid,
                                1.0f to skyHorizon
                            )
                        )
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        ChristianDawnCrossArt(size = 148.dp, animate = true)
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 56.sp
                            ),
                            color = overlayTextColor
                        )
                        Text(
                            text = alarmOverlayLabel ?: "Время утренней молитвы",
                            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = LoraFontFamily),
                            color = tokens.sacredGold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = promise?.textRu?.let { "«$it»" } ?: "Милость Господа обновляется каждое утро",
                            style = MaterialTheme.typography.bodyLarge.copy(fontFamily = LoraFontFamily),
                            color = overlaySubColor,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(8.dp))
                        com.example.ui.components.SacredCompactButton(
                            text = "Начать чтение Писания",
                            style = com.example.ui.components.CompactButtonStyle.PRIMARY,
                            fullWidthPill = true,
                            visualHeight = 38.dp,
                            onClick = { viewModel.dismissAlarmOverlay(openBible = true) },
                            testTag = "alarm_overlay_open_bible"
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            com.example.ui.components.SacredCompactButton(
                                text = "Ещё 5 мин",
                                style = com.example.ui.components.CompactButtonStyle.OUTLINED,
                                visualHeight = 35.dp,
                                onClick = { viewModel.snoozeMorningAlarm() }
                            )
                            com.example.ui.components.SacredCompactButton(
                                text = "На экран «Утро»",
                                style = com.example.ui.components.CompactButtonStyle.OUTLINED,
                                visualHeight = 35.dp,
                                onClick = { viewModel.dismissAlarmOverlay(openBible = false) }
                            )
                        }
                    }
                }
            }

            // === One-time Free Offline Bible Unpacking Overlay ===
            AnimatedVisibility(
                visible = seedingStatus != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                val tokens = LocalSacredNeon.current
                val scheme = MaterialTheme.colorScheme
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    scheme.background,
                                    scheme.surfaceContainerHigh,
                                    scheme.background
                                )
                            )
                        )
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ChristianDawnCrossArt(size = 128.dp, animate = true)
                        Text(
                            text = "Твоё утро с Библией",
                            style = MaterialTheme.typography.displaySmall.copy(fontFamily = LoraFontFamily),
                            color = tokens.sacredGold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = seedingStatus ?: "Подготовка полной Библии...",
                            style = MaterialTheme.typography.titleMedium,
                            color = scheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Один раз распаковываем полную русскую и українську Біблію прямо в телефон. Бесплатно и без интернета.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            // === Exit App Confirmation Dialog (asks about keeping enabled alarms) ===
            if (showExitDialog) {
                val hasActiveAlarm = alarms.any { it.enabled }
                AlertDialog(
                    onDismissRequest = { showExitDialog = false },
                    title = {
                        Text(if (hasActiveAlarm) appStrings.exitKeepAlarmTitle else appStrings.exitDialogTitle)
                    },
                    text = {
                        Column(
                            modifier = Modifier.verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (hasActiveAlarm) appStrings.exitKeepAlarmBody else appStrings.exitDialogBody,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (hasActiveAlarm) {
                                com.example.ui.components.SacredCompactButton(
                                    text = appStrings.exitKeepAndClose,
                                    style = com.example.ui.components.CompactButtonStyle.PRIMARY,
                                    fullWidthPill = true,
                                    visualHeight = 36.dp,
                                    onClick = {
                                        showExitDialog = false
                                        viewModel.stopAllAudioForExit()
                                        (rootContext as? Activity)?.finishAffinity()
                                    },
                                    testTag = "exit_keep_alarm_button"
                                )
                                com.example.ui.components.SacredCompactButton(
                                    text = appStrings.exitDisableAndClose,
                                    style = com.example.ui.components.CompactButtonStyle.OUTLINED,
                                    fullWidthPill = true,
                                    visualHeight = 36.dp,
                                    onClick = {
                                        showExitDialog = false
                                        viewModel.disableAllAlarms()
                                        viewModel.stopAllAudioForExit()
                                        (rootContext as? Activity)?.finishAffinity()
                                    },
                                    testTag = "exit_disable_alarm_button"
                                )
                            }
                        }
                    },
                    confirmButton = {
                        if (!hasActiveAlarm) {
                            com.example.ui.components.SacredCompactButton(
                                text = appStrings.exitConfirm,
                                style = com.example.ui.components.CompactButtonStyle.PRIMARY,
                                visualHeight = 34.dp,
                                onClick = {
                                    showExitDialog = false
                                    viewModel.stopAllAudioForExit()
                                    (rootContext as? Activity)?.finishAffinity()
                                },
                                testTag = "exit_confirm_button"
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showExitDialog = false }) {
                            Text(appStrings.cancel)
                        }
                    }
                )
            }
        }
    }
    }
}

private fun localizedTabLabel(tab: AppTab, s: com.example.ui.i18n.AppStrings): String = when (tab) {
    AppTab.MORNING -> s.tabMorning
    AppTab.BIBLE -> s.tabBible
    AppTab.MUSIC -> s.tabMusic
    AppTab.ALARM -> s.tabAlarm
    AppTab.SETTINGS -> s.tabSettings
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.MORNING -> if (selected) Icons.Filled.WbTwilight else Icons.Outlined.WbTwilight
    AppTab.BIBLE -> if (selected) Icons.AutoMirrored.Filled.MenuBook else Icons.AutoMirrored.Outlined.MenuBook
    AppTab.MUSIC -> if (selected) Icons.Filled.MusicNote else Icons.Outlined.MusicNote
    AppTab.ALARM -> if (selected) Icons.Filled.Alarm else Icons.Outlined.Alarm
    AppTab.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
}
