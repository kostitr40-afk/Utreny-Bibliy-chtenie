package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.example.alarm.AlarmScheduler
import com.example.audio.TtsUiState
import com.example.audio.WorshipPlayerState
import com.example.data.calendar.ChristianFeastInfo
import com.example.data.calendar.DayStreakCell
import com.example.data.db.AlarmScheduleEntity
import com.example.data.db.DailyPromiseEntity
import com.example.data.db.GoldenVerseEntity
import com.example.data.db.PersonalNoteEntity
import com.example.data.seed.VerseCommentary
import com.example.data.prefs.AppPreferences
import com.example.data.prefs.MorningBlockType
import com.example.data.db.ReadingPlanProgressEntity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.ui.semantics.Role
import com.example.ui.components.ChristianCrossDivider
import com.example.ui.components.ChristianDawnCrossArt
import com.example.ui.components.CompactButtonStyle
import com.example.ui.components.MorningStreakCalendarCard
import com.example.ui.components.ReadingPlanCard
import com.example.ui.components.SacredCompactButton
import com.example.ui.components.SacredNeonCard
import com.example.ui.components.SacredPillBadge
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalSacredNeon
import com.example.ui.theme.LoraFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MorningHomeScreen(
    dayOfYear: Int,
    preferences: AppPreferences,
    playerState: WorshipPlayerState,
    ttsState: TtsUiState,
    todayFeast: ChristianFeastInfo,
    currentStreak: Int,
    bestStreak: Int,
    last7Days: List<DayStreakCell>,
    completedDateKeys: Set<String>,
    isTodayCompleted: Boolean,
    planProgressList: List<ReadingPlanProgressEntity>,
    activeBibleLanguage: String,
    onActivateReadingPlan: (String) -> Unit,
    onTogglePlanDayComplete: (planId: String, dayNumber: Int, totalDays: Int) -> Unit,
    dailyPromise: DailyPromiseEntity?,
    goldenVerse: GoldenVerseEntity?,
    promiseNote: PersonalNoteEntity?,
    goldenNote: PersonalNoteEntity?,
    alarms: List<AlarmScheduleEntity>,
    onToggleTodayComplete: () -> Unit,
    onSpeakText: (text: String, label: String) -> Unit,
    onStopTts: () -> Unit,
    onResumeLastClosed: () -> Unit,
    onOpenPrevious: () -> Unit,
    onOpenPassage: (Int, Int, Int) -> Unit,
    onSavePromiseNote: (String) -> Unit,
    onSaveGoldenNote: (String) -> Unit,
    onNextPromise: () -> Unit,
    onTodayPromise: () -> Unit,
    onNextGolden: () -> Unit,
    onTodayGolden: () -> Unit,
    onSavePrayerText: (String) -> Unit,
    onShare: (String, String) -> Unit,
    onSharePostcard: (title: String, verseText: String, reference: String, style: com.example.ui.share.VerseCardStyle) -> Unit = { title, text, ref, _ -> onShare(title, "«$text» — $ref") },
    onPlayPauseWorship: () -> Unit,
    onStartWorship: () -> Unit,
    onPlayOfflinePad: () -> Unit,
    onPlayQuickRadio: () -> Unit,
    onPlayFavoriteRadio: () -> Unit = onPlayQuickRadio,
    onSetSleepTimer: (Int) -> Unit = {},
    onOpenMusicTab: () -> Unit,
    onOpenAlarmTab: () -> Unit,
    onTestMorningWakeup: () -> Unit,
    onRequestExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSacredNeon.current
    val s = LocalAppStrings.current
    val nextAlarm = remember(alarms) { alarms.firstOrNull { it.enabled } }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }
    val dateString = remember(s.langCode, nowMillis / 60_000L) {
        val loc = Locale.forLanguageTag(s.langCode)
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = nowMillis }
        val dayShort = when (cal.get(java.util.Calendar.DAY_OF_WEEK)) {
            java.util.Calendar.MONDAY -> "Пн"
            java.util.Calendar.TUESDAY -> "Вт"
            java.util.Calendar.WEDNESDAY -> "Ср"
            java.util.Calendar.THURSDAY -> "Чт"
            java.util.Calendar.FRIDAY -> "Пт"
            java.util.Calendar.SATURDAY -> "Сб"
            else -> if (s.langCode == "uk") "Нд" else "Вс"
        }
        val dayMonthNum = SimpleDateFormat("dd.MM", loc).format(Date(nowMillis))
        "$dayShort, $dayMonthNum"
    }
    val clockString = remember(nowMillis / 60_000L) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMillis))
    }

    var editingTarget by remember { mutableStateOf<String?>(null) } // "PROMISE", "GOLDEN", "PRAYER"
    var draftText by remember { mutableStateOf("") }
    var showGuidedMorning by remember { mutableStateOf(false) }
    var sharePickerData by remember { mutableStateOf<Triple<String, String, String>?>(null) } // (title, verseText, ref)
    val isEvening = remember(nowMillis / 60_000L) {
        val hr = java.util.Calendar.getInstance().apply { timeInMillis = nowMillis }.get(java.util.Calendar.HOUR_OF_DAY)
        hr >= 20 || hr < 4
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // === Radiant Christian Hero Header with Live Clock, Larger Emblem & Exit ===
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                shadowElevation = if (tokens.isFlat) 0.dp else if (tokens.isDark) 8.dp else 9.dp,
                border = BorderStroke(
                    width = if (tokens.isFlat) 1.dp else 1.4.dp,
                    brush = when {
                        tokens.isFlat -> Brush.verticalGradient(listOf(MaterialTheme.colorScheme.outline, MaterialTheme.colorScheme.outline))
                        tokens.isDark -> Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.28f),
                                tokens.sacredGold.copy(alpha = 0.40f),
                                Color.Black.copy(alpha = 0.85f)
                            )
                        )
                        else -> Brush.verticalGradient(
                            listOf(
                                Color.White,
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.78f)
                            )
                        )
                    }
                ),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                colors = when {
                                    tokens.isFlat -> listOf(
                                        MaterialTheme.colorScheme.surface,
                                        MaterialTheme.colorScheme.surface
                                    )
                                    tokens.isDark -> listOf(tokens.heroGradStart, tokens.heroGradMid, tokens.heroGradEnd)
                                    else -> listOf(tokens.heroGradStart, tokens.heroGradMid, tokens.heroGradEnd)
                                }
                            )
                        )
                        .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Top bar: Day badge + Live clock + compact date (Чт, 31.12) + subtle Exit
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SacredPillBadge(
                                text = "$dayOfYear/366",
                                accentColor = tokens.sacredGold
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "$clockString • $dateString",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = onRequestExit,
                                modifier = Modifier.testTag("home_exit_app_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                    contentDescription = s.exitApp,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1.22f)
                                    .padding(end = 8.dp)
                            ) {
                                Text(
                                    text = s.heroGreeting,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = LoraFontFamily,
                                        fontSize = 18.5.sp,
                                        lineHeight = 23.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 3
                                )
                                if (todayFeast.isNewYear || todayFeast.isMajorFeast) {
                                    Spacer(Modifier.height(6.dp))
                                    SacredPillBadge(
                                        text = if (todayFeast.isNewYear) {
                                            "✦ ${todayFeast.localizedTitle(s.langCode == "uk")}"
                                        } else {
                                            todayFeast.localizedTitle(s.langCode == "uk")
                                        },
                                        accentColor = tokens.sacredGold
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                SurfaceBadgeButton(
                                    icon = Icons.Default.Alarm,
                                    text = if (nextAlarm != null) {
                                        "%02d:%02d • %s".format(
                                            nextAlarm.hour,
                                            nextAlarm.minute,
                                            AlarmScheduler.formatDaysMask(nextAlarm.daysMask)
                                        )
                                    } else {
                                        s.setupAlarm
                                    },
                                    onClick = onOpenAlarmTab
                                )
                                Spacer(Modifier.height(6.dp))
                                com.example.ui.components.SacredCompactButton(
                                    text = if (s.langCode == "uk") "Почати ранок" else "Начать утро",
                                    icon = Icons.Default.AutoAwesome,
                                    style = CompactButtonStyle.PRIMARY,
                                    visualHeight = 34.dp,
                                    onClick = { showGuidedMorning = true },
                                    testTag = "start_guided_morning_button"
                                )
                                if (isEvening) {
                                    Spacer(Modifier.height(4.dp))
                                    TextButton(
                                        onClick = {
                                            onPlayOfflinePad()
                                            onSetSleepTimer(30)
                                        },
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                        modifier = Modifier.testTag("evening_calm_button")
                                    ) {
                                        Text(
                                            text = if (s.langCode == "uk") "Тихий вечір • таймер 30 хв" else "Тихий вечер • таймер 30 мин",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = tokens.sacredGold
                                        )
                                    }
                                }
                            }
                            BoxWithConstraints(
                                modifier = Modifier
                                    .weight(0.88f)
                                    .padding(end = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val emblemSize = (maxWidth - 2.dp).coerceIn(96.dp, 132.dp)
                                ChristianDawnCrossArt(size = emblemSize, animate = true)
                            }
                        }
                    }
                }
            }
        }

        // === Liturgical Calendar & Morning Prayer Streak Tracker ===
        item(key = "streak_calendar_card") {
            MorningStreakCalendarCard(
                todayFeast = todayFeast,
                currentStreak = currentStreak,
                bestStreak = bestStreak,
                last7Days = last7Days,
                completedDateKeys = completedDateKeys,
                isTodayCompleted = isTodayCompleted,
                onToggleTodayComplete = onToggleTodayComplete
            )
        }

        // === Daily Bible Reading Plan (100% Free & Offline) ===
        item(key = "reading_plan_card") {
            ChristianCrossDivider(label = s.planSection, animated = false)
            Spacer(Modifier.height(10.dp))
            ReadingPlanCard(
                allProgress = planProgressList,
                bibleLanguage = activeBibleLanguage,
                onActivatePlan = onActivateReadingPlan,
                onToggleDayComplete = onTogglePlanDayComplete,
                onOpenPassage = { b, c -> onOpenPassage(b, c, 1) }
            )
        }

        // === Two Matched Quick Resume Cards ===
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SacredNeonCard(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 90.dp)
                        .testTag("resume_last_closed_button")
                        .clickable { onResumeLastClosed() },
                    cornerRadius = 16.dp,
                    contentPadding = 12.dp,
                    glowMultiplier = 0.65f,
                    goldAccentBorder = false
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = s.resumeLastClosed,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 2
                        )
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = preferences.lastClosedPosition.bookName,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${s.chapterWord} ${preferences.lastClosedPosition.chapter}, ${s.verseWord} ${preferences.lastClosedPosition.verse}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }

                SacredNeonCard(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 90.dp)
                        .testTag("open_previous_position_button")
                        .clickable { onOpenPrevious() },
                    cornerRadius = 16.dp,
                    contentPadding = 12.dp,
                    glowMultiplier = 0.6f
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = s.previousPlace,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 2
                        )
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = preferences.previousOpenedPosition.bookName,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${s.chapterWord} ${preferences.previousOpenedPosition.chapter}, ${s.verseWord} ${preferences.previousOpenedPosition.verse}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
            }
        }

        // === One-Tap Worship Mini-Player Strip ===
        item {
            SacredNeonCard(
                cornerRadius = 18.dp,
                glowMultiplier = 0.9f,
                goldAccentBorder = playerState.isPlaying
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onOpenMusicTab() }
                    ) {
                        Text(
                            text = if (playerState.currentUri.isNotBlank()) playerState.currentTitle else s.musicDefaultTitle,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            maxLines = 2
                        )
                        Text(
                            text = when {
                                playerState.isDucked && playerState.isPlaying -> "${s.worshipDuckedStatus} • ${(playerState.volume * 100).toInt()}%"
                                playerState.fallbackActivated -> s.worshipFallbackStatus
                                playerState.isBuffering -> s.radioConnecting
                                playerState.isPlaying -> "${s.worshipPlayingStatus} • ${(playerState.volume * 100).toInt()}%"
                                else -> s.musicDefaultHint
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    if (playerState.isPlaying) {
                        IconButton(
                            onClick = onPlayPauseWorship,
                            modifier = Modifier.testTag("home_worship_play_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Pause,
                                contentDescription = s.musicDefaultTitle,
                                tint = tokens.sacredGold,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    } else {
                        SacredCompactButton(
                            text = s.worshipTurnOn,
                            icon = Icons.Default.PlayArrow,
                            style = CompactButtonStyle.PRIMARY,
                            visualHeight = 33.dp,
                            onClick = {
                                if (playerState.currentUri.isNotBlank()) onPlayPauseWorship() else onStartWorship()
                            },
                            testTag = "home_worship_play_button"
                        )
                    }
                }
                if (!playerState.isPlaying) {
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SacredCompactButton(
                            text = s.worshipOfflinePadShort,
                            style = CompactButtonStyle.TONAL,
                            visualHeight = 30.dp,
                            onClick = onPlayOfflinePad,
                            testTag = "home_quick_offline_pad_button"
                        )
                        SacredCompactButton(
                            text = s.worshipRadioShort,
                            style = CompactButtonStyle.OUTLINED,
                            visualHeight = 30.dp,
                            onClick = onPlayQuickRadio,
                            testTag = "home_quick_radio_button"
                        )
                    }
                }
            }
        }

        // === Customizable Morning Blocks (in User's Configured Order) ===
        val enabledBlocks = preferences.morningBlocks.filter { it.enabled }
        enabledBlocks.forEach { blockConfig ->
            when (blockConfig.type) {
                MorningBlockType.PRAYER_INTRO -> {
                    item(key = "block_prayer") {
                        ChristianCrossDivider(label = s.prayerSection, animated = false)
                        Spacer(Modifier.height(10.dp))
                        SacredNeonCard(goldAccentBorder = true, ornateCorners = false, glowMultiplier = 0.72f) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = s.prayerTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = tokens.sacredGold
                                )
                                Row {
                                    val isPrayerSpeaking = ttsState.isSpeaking && ttsState.activeLabel == "Молитва"
                                    IconButton(
                                        onClick = {
                                            if (isPrayerSpeaking) onStopTts()
                                            else onSpeakText(preferences.morningPrayerText, "Молитва")
                                        },
                                        modifier = Modifier.testTag("speak_prayer_button")
                                    ) {
                                        Icon(
                                            imageVector = if (isPrayerSpeaking) Icons.Default.Stop else Icons.Default.VolumeUp,
                                            contentDescription = if (isPrayerSpeaking) "Остановить озвучку" else "Озвучить молитву",
                                            tint = tokens.sacredGold
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            draftText = preferences.morningPrayerText
                                            editingTarget = "PRAYER"
                                        },
                                        modifier = Modifier.testTag("edit_prayer_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.EditNote,
                                            contentDescription = "Изменить текст молитвы",
                                            tint = tokens.sacredGold
                                        )
                                    }
                                }
                            }
                            Text(
                                text = preferences.morningPrayerText,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = LoraFontFamily,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 15.5.sp,
                                    lineHeight = 23.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                MorningBlockType.DAILY_PROMISE -> {
                    item(key = "block_promise") {
                        ChristianCrossDivider(label = s.promiseSection, animated = false)
                        Spacer(Modifier.height(10.dp))
                        val isSpeakingPromise = ttsState.isSpeaking && ttsState.activeLabel == "Обетование дня"
                        DevotionalVerseCard(
                            title = "№${dailyPromise?.dayOfYear ?: dayOfYear}",
                            badgeColor = MaterialTheme.colorScheme.primary,
                            icon = Icons.Default.AutoAwesome,
                            reference = dailyPromise?.referenceRu ?: "Загрузка...",
                            verseText = dailyPromise?.textRu ?: "",
                            subText = dailyPromise?.reflectionRu.orEmpty(),
                            noteText = promiseNote?.noteText.orEmpty(),
                            isSpeaking = isSpeakingPromise,
                            testTagPrefix = "promise",
                            commentary = dailyPromise?.let { VerseCommentary.find(it.bookNumber, it.chapter, it.verse) },
                            nextLabel = if (s.langCode == "uk") "Інша обітниця" else "Другое обетование",
                            onNext = onNextPromise,
                            onToday = onTodayPromise.takeIf { dailyPromise != null && dailyPromise.dayOfYear != dayOfYear },
                            onSpeak = {
                                if (isSpeakingPromise) {
                                    onStopTts()
                                } else {
                                    dailyPromise?.let {
                                        onSpeakText("${it.textRu}. ${it.reflectionRu}", "Обетование дня")
                                    }
                                }
                            },
                            onOpenInBible = {
                                dailyPromise?.let { onOpenPassage(it.bookNumber, it.chapter, it.verse) }
                            },
                            onEditNote = {
                                draftText = promiseNote?.noteText.orEmpty()
                                editingTarget = "PROMISE"
                            },
                            onShare = {
                                dailyPromise?.let {
                                    sharePickerData = Triple(
                                        if (s.langCode == "uk") "Обітниця дня" else "Обетование дня",
                                        it.textRu,
                                        it.referenceRu
                                    )
                                }
                            }
                        )
                    }
                }

                MorningBlockType.GOLDEN_VERSE -> {
                    item(key = "block_golden") {
                        ChristianCrossDivider(label = s.goldenSection, animated = false)
                        Spacer(Modifier.height(10.dp))
                        val isSpeakingGolden = ttsState.isSpeaking && ttsState.activeLabel == "Золотой стих"
                        DevotionalVerseCard(
                            title = "№${goldenVerse?.dayOfYear ?: dayOfYear}",
                            badgeColor = tokens.sacredGold,
                            icon = Icons.Default.Star,
                            reference = goldenVerse?.referenceRu ?: "Загрузка...",
                            verseText = goldenVerse?.textRu ?: "",
                            subText = goldenVerse?.themeRu.orEmpty(),
                            noteText = goldenNote?.noteText.orEmpty(),
                            isSpeaking = isSpeakingGolden,
                            testTagPrefix = "golden",
                            commentary = goldenVerse?.let { VerseCommentary.find(it.bookNumber, it.chapter, it.verse) },
                            nextLabel = if (s.langCode == "uk") "Інша думка" else "Другая мысль",
                            onNext = onNextGolden,
                            onToday = onTodayGolden.takeIf { goldenVerse != null && goldenVerse.dayOfYear != dayOfYear },
                            onSpeak = {
                                if (isSpeakingGolden) {
                                    onStopTts()
                                } else {
                                    goldenVerse?.let {
                                        onSpeakText(it.textRu, "Золотой стих")
                                    }
                                }
                            },
                            onOpenInBible = {
                                goldenVerse?.let { onOpenPassage(it.bookNumber, it.chapter, it.verse) }
                            },
                            onEditNote = {
                                draftText = goldenNote?.noteText.orEmpty()
                                editingTarget = "GOLDEN"
                            },
                            onShare = {
                                goldenVerse?.let {
                                    sharePickerData = Triple(
                                        if (s.langCode == "uk") "Золотий вірш дня" else "Золотой стих дня",
                                        it.textRu,
                                        it.referenceRu
                                    )
                                }
                            }
                        )
                    }
                }

                MorningBlockType.SCRIPTURE_READING -> {
                    item(key = "block_scripture_cta") {
                        SacredNeonCard(cornerRadius = 18.dp, glowMultiplier = 0.75f) {
                            Text(
                                text = s.bibleCardTitle,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = s.bibleCardSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 3
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = onTestMorningWakeup,
                                    modifier = Modifier.testTag("test_morning_launch_button")
                                ) {
                                    Icon(Icons.Default.PlayCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(s.testMorning, fontSize = 12.5.sp, maxLines = 1, softWrap = false)
                                }
                                SacredCompactButton(
                                    text = s.openBible,
                                    icon = Icons.AutoMirrored.Filled.MenuBook,
                                    style = CompactButtonStyle.PRIMARY,
                                    visualHeight = 35.dp,
                                    onClick = onResumeLastClosed,
                                    testTag = "home_open_bible_btn"
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Inline Note / Prayer Editor Dialog
    editingTarget?.let { target ->
        val title = when (target) {
            "PROMISE" -> s.promiseNoteTitle
            "GOLDEN" -> s.goldenNoteTitle
            else -> s.prayerNoteTitle
        }
        AlertDialog(
            onDismissRequest = { editingTarget = null },
            title = { Text(title) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { draftText = it },
                        modifier = Modifier.fillMaxWidth().height(150.dp),
                        placeholder = { Text(s.notePlaceholder) }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    when (target) {
                        "PROMISE" -> onSavePromiseNote(draftText)
                        "GOLDEN" -> onSaveGoldenNote(draftText)
                        "PRAYER" -> onSavePrayerText(draftText)
                    }
                    editingTarget = null
                }) {
                    Text(s.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingTarget = null }) {
                    Text(s.cancel)
                }
            }
        )
    }

    if (showGuidedMorning) {
        val activeVerse = goldenVerse
        val vTitle = if (s.langCode == "uk") "Крок 2: Слово дня" else "Шаг 2: Слово дня"
        val vRef = activeVerse?.referenceRu ?: dailyPromise?.referenceRu ?: "Псалом 22"
        val vText = activeVerse?.textRu ?: dailyPromise?.textRu ?: ""
        com.example.ui.components.GuidedMorningDialog(
            verseTitle = vTitle,
            verseRef = vRef,
            verseText = vText,
            prayerText = preferences.morningPrayerText,
            isAlreadyCompleted = isTodayCompleted,
            onPlayOfflinePad = onPlayOfflinePad,
            onPlayFavoriteRadio = onPlayFavoriteRadio,
            onOpenInBible = {
                if (activeVerse != null) {
                    onOpenPassage(activeVerse.bookNumber, activeVerse.chapter, activeVerse.verse)
                } else if (dailyPromise != null) {
                    onOpenPassage(dailyPromise.bookNumber, dailyPromise.chapter, dailyPromise.verse)
                } else {
                    onResumeLastClosed()
                }
            },
            onCompleteMorning = onToggleTodayComplete,
            onDismiss = { showGuidedMorning = false }
        )
    }

    sharePickerData?.let { (cardTitle, verseText, ref) ->
        com.example.ui.components.VerseShareStyleDialog(
            reference = ref,
            onShareDawnCard = {
                onSharePostcard(cardTitle, verseText, ref, com.example.ui.share.VerseCardStyle.DAWN)
            },
            onShareNightCard = {
                onSharePostcard(cardTitle, verseText, ref, com.example.ui.share.VerseCardStyle.NIGHT)
            },
            onSharePlainText = {
                onShare("$cardTitle ($ref)", "«$verseText»")
            },
            onDismiss = { sharePickerData = null }
        )
    }
}

@Composable
private fun DevotionalVerseCard(
    title: String,
    badgeColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    reference: String,
    verseText: String,
    subText: String,
    noteText: String,
    isSpeaking: Boolean,
    testTagPrefix: String,
    commentary: String?,
    nextLabel: String,
    onNext: () -> Unit,
    onToday: (() -> Unit)?,
    onSpeak: () -> Unit,
    onOpenInBible: () -> Unit,
    onEditNote: () -> Unit,
    onShare: () -> Unit
) {
    SacredNeonCard(
        goldAccentBorder = badgeColor == LocalSacredNeon.current.sacredGold,
        ornateCorners = false,
        glowMultiplier = 0.72f
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Icon(icon, contentDescription = null, tint = badgeColor, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = badgeColor,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2
                )
            }
            SacredPillBadge(text = reference, accentColor = badgeColor)
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "«$verseText»",
            style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = LoraFontFamily,
                fontSize = 16.5.sp,
                lineHeight = 24.sp
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
        if (subText.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = subText,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (commentary != null) {
            var expanded by remember(reference) { mutableStateOf(false) }
            val uk = LocalAppStrings.current.langCode == "uk"
            TextButton(onClick = { expanded = !expanded }) {
                Text(
                    if (expanded) { if (uk) "Сховати тлумачення" else "Скрыть толкование" }
                    else { if (uk) "Тлумачення (рос.)" else "Толкование" }
                )
            }
            AnimatedVisibility(visible = expanded) {
                Text(
                    text = commentary,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 18.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        AnimatedVisibility(visible = noteText.isNotBlank()) {
            Box(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(10.dp)
            ) {
                Text(
                    text = "${LocalAppStrings.current.noteLabel}: $noteText",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.5.sp,
                        fontStyle = FontStyle.Italic
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SacredCompactButton(
                text = LocalAppStrings.current.openInBible,
                icon = Icons.AutoMirrored.Filled.MenuBook,
                style = CompactButtonStyle.TONAL,
                accentColor = badgeColor,
                visualHeight = 31.dp,
                onClick = onOpenInBible,
                testTag = "${testTagPrefix}_open_bible_btn",
                modifier = Modifier.weight(1f, fill = false)
            )
            Row {
                IconButton(
                    onClick = onSpeak,
                    modifier = Modifier.testTag("${testTagPrefix}_speak_btn")
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Default.Stop else Icons.Default.VolumeUp,
                        contentDescription = if (isSpeaking) "Остановить озвучку" else "Озвучить поверх музыки",
                        tint = if (isSpeaking) badgeColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onEditNote,
                    modifier = Modifier.testTag("${testTagPrefix}_note_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.EditNote,
                        contentDescription = "Личная заметка",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onShare,
                    modifier = Modifier.testTag("${testTagPrefix}_share_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Поделиться",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SacredCompactButton(
                text = nextLabel,
                icon = Icons.Default.Refresh,
                style = CompactButtonStyle.OUTLINED,
                accentColor = badgeColor,
                visualHeight = 32.dp,
                onClick = onNext,
                testTag = "${testTagPrefix}_next_btn"
            )
            if (onToday != null) {
                TextButton(onClick = onToday) {
                    Text(if (LocalAppStrings.current.langCode == "uk") "Сьогоднішнє" else "Сегодняшнее")
                }
            }
        }
    }
}

@Composable
private fun SurfaceBadgeButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    onClick: () -> Unit
) {
    val tokens = LocalSacredNeon.current
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.CenterStart
    ) {
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = when {
                tokens.isFlat -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.60f)
                tokens.isDark -> MaterialTheme.colorScheme.surfaceContainerHigh
                else -> MaterialTheme.colorScheme.surface
            },
            shadowElevation = if (tokens.isFlat) 0.dp else if (tokens.isDark) 4.dp else 5.dp,
            border = BorderStroke(
                width = if (tokens.isFlat) 0.8.dp else 1.15.dp,
                color = when {
                    tokens.isFlat -> MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                    tokens.isDark -> MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)
                    else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.34f)
                }
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2
                )
            }
        }
    }
}
