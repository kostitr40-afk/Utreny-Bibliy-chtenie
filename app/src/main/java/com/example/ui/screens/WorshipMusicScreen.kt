package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.WorshipAudioApi
import com.example.audio.WorshipPlayerState
import com.example.audio.WorshipTrackItem
import com.example.data.prefs.AppPreferences
import com.example.data.prefs.WorshipMusicMode
import com.example.data.prefs.WorshipVocalMode
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.sp
import com.example.ui.components.CompactButtonStyle
import com.example.ui.components.SacredCompactButton
import com.example.ui.components.SacredNeonCard
import com.example.ui.components.SacredPillBadge
import com.example.ui.components.WorshipHaloVisualizer
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalSacredNeon
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.StatusWarnAmber

@Composable
fun WorshipMusicScreen(
    preferences: AppPreferences,
    playerState: WorshipPlayerState,
    searchResults: List<WorshipTrackItem>,
    isSearching: Boolean,
    searchStatus: String?,
    localFolderTracks: List<WorshipTrackItem>,
    savedTracks: List<WorshipTrackItem>,
    downloadingTrackIds: Set<String>,
    favoriteStationIds: Set<String> = emptySet(),
    stationHealth: Map<String, Boolean> = emptyMap(),
    isCheckingStations: Boolean = false,
    onSetMusicMode: (WorshipMusicMode) -> Unit,
    onLocalAudioPicked: (Uri, isFallback: Boolean) -> Unit,
    onLocalFolderPicked: (Uri) -> Unit,
    onSaveStream: (url: String, title: String) -> Unit,
    onSearchWorship: (keywords: String, language: String, style: String, vocalMode: WorshipVocalMode, autoPlay: Boolean) -> Unit,
    onPlayTrackItem: (WorshipTrackItem, List<WorshipTrackItem>, Int) -> Unit,
    onToggleSaveTrack: (WorshipTrackItem) -> Unit,
    onToggleFavoriteStation: (String) -> Unit = {},
    onCheckStations: () -> Unit = {},
    onDownloadTrack: (WorshipTrackItem) -> Unit,
    onRemoveSavedTrack: (WorshipTrackItem) -> Unit,
    onPlayConfigured: () -> Unit,
    onRetryStream: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onStop: () -> Unit,
    onPlayNext: () -> Unit,
    onPlayPrev: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSeekBy: (Long) -> Unit,
    onSetVolume: (Float) -> Unit,
    onSetFadeInSeconds: (Int) -> Unit,
    onSetSleepTimerMinutes: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSacredNeon.current
    val s = LocalAppStrings.current
    val pulse = if (playerState.isPlaying) {
        val infinite = rememberInfiniteTransition(label = "worship_halo")
        val animated by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "pulse"
        )
        animated
    } else {
        0f
    }

    val singleAudioLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onLocalAudioPicked(uri, false) }

    val fallbackAudioLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onLocalAudioPicked(uri, true) }

    val folderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri -> if (uri != null) onLocalFolderPicked(uri) }

    var streamUrlInput by remember(preferences.savedStreamUrl) { mutableStateOf(preferences.savedStreamUrl) }
    var streamTitleInput by remember(preferences.savedStreamTitle) { mutableStateOf(preferences.savedStreamTitle) }

    var keywordsInput by remember(preferences.searchKeywords) { mutableStateOf(preferences.searchKeywords) }
    var searchLang by remember(preferences.searchLanguage) { mutableStateOf(preferences.searchLanguage) }
    var searchStyle by remember(preferences.searchStyle) { mutableStateOf(preferences.searchStyle) }
    var vocalMode by remember(preferences.searchVocalMode) { mutableStateOf(preferences.searchVocalMode) }
    var showAdvanced by remember { mutableStateOf(false) }
    var showAddUrlCard by remember { mutableStateOf(false) }
    val savedKeys = remember(savedTracks) {
        savedTracks.flatMap { listOfNotNull(it.id, it.url.takeIf(String::isNotBlank), it.remoteUrl.takeIf(String::isNotBlank)) }.toSet()
    }
    val offlineKeys = remember(savedTracks) {
        savedTracks.filter { it.isSavedOffline }
            .flatMap { listOfNotNull(it.id, it.remoteUrl.takeIf(String::isNotBlank)) }
            .toSet()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // === Hero Sanctuary Halo Player ===
        item {
            SacredNeonCard(goldAccentBorder = playerState.isPlaying) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(176.dp),
                    contentAlignment = Alignment.Center
                ) {
                    WorshipHaloVisualizer(
                        isPlaying = playerState.isPlaying,
                        pulsePhase = pulse,
                        modifier = Modifier.size(176.dp)
                    )
                    IconButton(
                        onClick = onTogglePlayPause,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .testTag("worship_main_play_button")
                    ) {
                        if (playerState.isBuffering) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(28.dp))
                        } else {
                            Icon(
                                imageVector = if (playerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (s.langCode == "uk") "Увімкнути або пауза" else "Включить или пауза",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }
                Text(
                    text = playerState.currentTitle,
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = LoraFontFamily),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (playerState.isBuffering) s.radioConnecting else playerState.currentSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (playerState.isBuffering) tokens.sacredGold else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = s.worshipQuickStart,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                // 3 large, beginner-friendly quick-start buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WorshipBigQuickButton(
                        icon = Icons.Default.MusicNote,
                        label = s.worshipOfflinePadShort,
                        active = playerState.isPlaying && playerState.currentUri.contains("dawn_pad"),
                        testTag = "quick_start_offline_pad_chip",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onSetMusicMode(WorshipMusicMode.LOCAL_FILE)
                            onPlayTrackItem(
                                WorshipTrackItem(
                                    id = "builtin_dawn_pad",
                                    title = if (s.langCode == "uk") "Світанковий акорд (офлайн)" else "Рассветный аккорд (офлайн)",
                                    subtitle = if (s.langCode == "uk") "Тихий фон для молитви • без інтернету" else "Тихий фон для молитвы • без интернета",
                                    url = "",
                                    sourceType = s.badgeOffline
                                ),
                                emptyList(),
                                0
                            )
                        }
                    )
                    WorshipBigQuickButton(
                        icon = Icons.Default.Radio,
                        label = s.worshipRadioShort,
                        active = playerState.isPlaying && playerState.isLiveStream,
                        testTag = "quick_start_radio_chip",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onSetMusicMode(WorshipMusicMode.SAVED_URL)
                            WorshipAudioApi.curatedPresets.firstOrNull()?.let { preset ->
                                onSaveStream(preset.url, preset.title)
                                onPlayTrackItem(preset, WorshipAudioApi.curatedPresets, 0)
                            }
                        }
                    )
                    WorshipBigQuickButton(
                        icon = Icons.Default.AudioFile,
                        label = s.worshipPickFileShort,
                        active = playerState.isPlaying &&
                            preferences.musicMode == WorshipMusicMode.LOCAL_FILE &&
                            preferences.localAudioUri.isNotBlank() &&
                            playerState.currentUri == preferences.localAudioUri,
                        testTag = "quick_start_file_chip",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onSetMusicMode(WorshipMusicMode.LOCAL_FILE)
                            singleAudioLauncher.launch(arrayOf("audio/*"))
                        }
                    )
                }

                if (playerState.fadeInActive) {
                    Spacer(Modifier.height(6.dp))
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        SacredPillBadge(
                            if (s.langCode == "uk") "Плавне наростання..." else "Плавное нарастание...",
                            tokens.sacredGold
                        )
                    }
                }

                if (playerState.fallbackActivated || !playerState.errorMessage.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(StatusWarnAmber.copy(alpha = 0.14f))
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = playerState.errorMessage ?: s.radioFailedFallback,
                            style = MaterialTheme.typography.bodyMedium,
                            color = StatusWarnAmber,
                            textAlign = TextAlign.Center
                        )
                        if (playerState.canRetryStream) {
                            Spacer(Modifier.height(4.dp))
                            SacredCompactButton(
                                text = s.retryButton,
                                icon = Icons.Default.Refresh,
                                style = CompactButtonStyle.OUTLINED,
                                visualHeight = 33.dp,
                                onClick = onRetryStream,
                                testTag = "worship_retry_stream_button"
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Seekbar for local tracks / previews, or live badge for radio streams
                if (playerState.durationMs > 0L && !playerState.isLiveStream) {
                    var isDraggingSeek by remember { mutableStateOf(false) }
                    var dragFraction by remember { mutableStateOf(0f) }
                    val liveProgress = (playerState.positionMs.toFloat() / playerState.durationMs.toFloat()).coerceIn(0f, 1f)
                    val shownFraction = if (isDraggingSeek) dragFraction else liveProgress
                    val shownMs = if (isDraggingSeek) (dragFraction * playerState.durationMs).toLong() else playerState.positionMs
                    Slider(
                        value = shownFraction,
                        onValueChange = { frac ->
                            isDraggingSeek = true
                            dragFraction = frac
                        },
                        onValueChangeFinished = {
                            onSeekTo((dragFraction * playerState.durationMs).toLong())
                            isDraggingSeek = false
                        },
                        modifier = Modifier.fillMaxWidth().testTag("worship_seek_slider")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatDurationMs(shownMs),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formatDurationMs(playerState.durationMs),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else if (playerState.isPlaying) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        SacredPillBadge(s.liveBroadcastBadge, tokens.sacredGold)
                    }
                    Spacer(Modifier.height(4.dp))
                }

                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onPlayPrev, modifier = Modifier.testTag("worship_prev_button")) {
                        Icon(Icons.Default.SkipPrevious, contentDescription = "Предыдущий трек")
                    }
                    IconButton(
                        onClick = { onSeekBy(-10_000L) },
                        enabled = playerState.durationMs > 0L && !playerState.isLiveStream,
                        modifier = Modifier.testTag("worship_rewind_10_button")
                    ) {
                        Icon(Icons.Default.Replay10, contentDescription = "Назад 10 секунд")
                    }
                    IconButton(onClick = onStop, modifier = Modifier.testTag("worship_stop_button")) {
                        Icon(Icons.Default.Stop, contentDescription = "Остановить")
                    }
                    IconButton(
                        onClick = { onSeekBy(10_000L) },
                        enabled = playerState.durationMs > 0L && !playerState.isLiveStream,
                        modifier = Modifier.testTag("worship_forward_10_button")
                    ) {
                        Icon(Icons.Default.Forward10, contentDescription = "Вперёд 10 секунд")
                    }
                    IconButton(onClick = onPlayNext, modifier = Modifier.testTag("worship_next_button")) {
                        Icon(Icons.Default.SkipNext, contentDescription = "Следующий трек")
                    }
                }

                // Independent volume control
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Slider(
                        value = preferences.worshipVolume,
                        onValueChange = onSetVolume,
                        modifier = Modifier.weight(1f).testTag("worship_volume_slider")
                    )
                    Text(
                        text = "${(preferences.worshipVolume * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.width(42.dp),
                        textAlign = TextAlign.End
                    )
                }

                // Collapsible extra controls (sleep timer + alarm fade-in)
                Spacer(Modifier.height(4.dp))
                TextButton(
                    onClick = { showAdvanced = !showAdvanced },
                    modifier = Modifier.fillMaxWidth().testTag("worship_advanced_toggle_button")
                ) {
                    Icon(
                        imageVector = if (showAdvanced) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (showAdvanced) s.advancedToggleHide else s.advancedToggleShow)
                }

                AnimatedVisibility(visible = showAdvanced) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(s.worshipAlarmFadeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${preferences.fadeInSeconds} ${s.secondsUnit}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        Text(
                            text = s.worshipInstantHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                        )
                        Slider(
                            value = preferences.fadeInSeconds.toFloat().coerceIn(0f, 180f),
                            onValueChange = { onSetFadeInSeconds(it.toInt()) },
                            valueRange = 0f..180f
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsIndexed(listOf(5, 15, 30, 60)) { _, sec ->
                                FilterChip(
                                    selected = preferences.fadeInSeconds == sec,
                                    onClick = { onSetFadeInSeconds(sec) },
                                    label = { Text("$sec ${s.secondsUnit}") }
                                )
                            }
                        }

                        Text(s.sleepTimerLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        val timers = listOf(0, 15, 30, 45, 60)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsIndexed(timers) { _, m ->
                                FilterChip(
                                    selected = preferences.sleepTimerMinutes == m,
                                    onClick = { onSetSleepTimerMinutes(m) },
                                    label = { Text(if (m == 0) s.offLabel else "$m ${s.minutesUnit}") }
                                )
                            }
                        }
                    }
                }
                if (playerState.sleepTimerRemainingSec > 0) {
                    Spacer(Modifier.height(4.dp))
                    val min = playerState.sleepTimerRemainingSec / 60
                    val sec = playerState.sleepTimerRemainingSec % 60
                    Text(
                        text = "${s.stopAtPrefix} %02d:%02d".format(min, sec),
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.sacredGold
                    )
                }
            }
        }

        // === Clear Mode Selector ===
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = preferences.musicMode == WorshipMusicMode.LOCAL_FILE,
                        onClick = { onSetMusicMode(WorshipMusicMode.LOCAL_FILE) },
                        shape = SegmentedButtonDefaults.itemShape(0, 3),
                        modifier = Modifier.testTag("mode_files_button")
                    ) { Text(s.modeFiles, maxLines = 1) }
                    SegmentedButton(
                        selected = preferences.musicMode == WorshipMusicMode.SAVED_URL,
                        onClick = { onSetMusicMode(WorshipMusicMode.SAVED_URL) },
                        shape = SegmentedButtonDefaults.itemShape(1, 3),
                        modifier = Modifier.testTag("mode_radio_button")
                    ) { Text(s.modeRadio, maxLines = 1) }
                    SegmentedButton(
                        selected = preferences.musicMode == WorshipMusicMode.AUTO_SEARCH,
                        onClick = { onSetMusicMode(WorshipMusicMode.AUTO_SEARCH) },
                        shape = SegmentedButtonDefaults.itemShape(2, 3),
                        modifier = Modifier.testTag("mode_search_button")
                    ) { Text(s.modeSearch, maxLines = 1) }
                }
                Text(
                    text = when (preferences.musicMode) {
                        WorshipMusicMode.LOCAL_FILE -> s.worshipOfflineDesc
                        WorshipMusicMode.SAVED_URL -> s.worshipRadioDesc
                        WorshipMusicMode.AUTO_SEARCH -> s.worshipSearchDesc
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }

        // === Saved Songs & Radio Pulled Into the App ===
        if (savedTracks.isNotEmpty()) {
            item(key = "saved_worship_header") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (s.langCode == "uk") "Мої пісні та радіо (${savedTracks.size})" else "Мои песни и радио (${savedTracks.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = tokens.sacredGold
                    )
                    SacredPillBadge(
                        text = if (s.langCode == "uk") "У додатку" else "В приложении",
                        accentColor = tokens.sacredGold
                    )
                }
            }
            itemsIndexed(savedTracks, key = { _, it -> "saved_${it.id}" }) { idx, track ->
                TrackListRow(
                    track = track,
                    isSaved = true,
                    isDownloaded = track.isSavedOffline,
                    isDownloading = track.id in downloadingTrackIds,
                    showRemoveOnly = true,
                    onClick = { onPlayTrackItem(track, savedTracks, idx) },
                    onToggleSave = { onRemoveSavedTrack(track) },
                    onDownload = if (!track.isLiveStream && track.isDownloadable && !track.isSavedOffline) {
                        { onDownloadTrack(track) }
                    } else null
                )
            }
        }

        // === Mode 1: Local File or Folder (offline) ===
        if (preferences.musicMode == WorshipMusicMode.LOCAL_FILE) {
            item {
                SacredNeonCard {
                    Text(s.worshipPickFileShort, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        s.worshipOfflineDesc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SacredCompactButton(
                            text = s.pickOwnMusic,
                            icon = Icons.Default.AudioFile,
                            style = CompactButtonStyle.PRIMARY,
                            fullWidthPill = true,
                            onClick = { singleAudioLauncher.launch(arrayOf("audio/*")) },
                            testTag = "pick_local_audio_button",
                            modifier = Modifier.weight(1f)
                        )
                        SacredCompactButton(
                            text = s.pickFolder,
                            icon = Icons.Default.FolderOpen,
                            style = CompactButtonStyle.OUTLINED,
                            fullWidthPill = true,
                            onClick = { folderLauncher.launch(null) },
                            testTag = "pick_local_folder_button",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (preferences.localAudioName.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "${s.ownFileLabel}: ${preferences.localAudioName}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (preferences.localFolderName.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${s.pickFolder}: ${preferences.localFolderName} (${localFolderTracks.size})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            if (localFolderTracks.isNotEmpty()) {
                itemsIndexed(localFolderTracks, key = { _, it -> it.id }) { idx, track ->
                    TrackListRow(
                        track = track,
                        isSaved = track.id in savedKeys || track.url in savedKeys,
                        onClick = { onPlayTrackItem(track, localFolderTracks, idx) },
                        onToggleSave = { onToggleSaveTrack(track) }
                    )
                }
            }
        }

        // === Mode 2: Christian Radio (1-tap presets + direct link add) ===
        if (preferences.musicMode == WorshipMusicMode.SAVED_URL) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(s.christianRadioHeader, style = MaterialTheme.typography.titleSmall, color = tokens.sacredGold)
                    TextButton(onClick = { showAddUrlCard = !showAddUrlCard }) {
                        Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (showAddUrlCard) (if (s.langCode == "uk") "Сховати" else "Скрыть") else (if (s.langCode == "uk") "Своє посилання" else "Своя ссылка"))
                    }
                }
            }
            if (showAddUrlCard || showAdvanced) {
                item {
                    SacredNeonCard {
                        Text(s.manualLinkTitle, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (s.langCode == "uk") {
                                "Вставте пряме посилання на радіо або MP3-пісню — вона збережеться в додатку."
                            } else {
                                "Вставьте прямую ссылку на радио или MP3-песню — она сохранится в приложении."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = streamTitleInput,
                            onValueChange = { streamTitleInput = it },
                            label = { Text(if (s.langCode == "uk") "Назва пісні або станції" else "Название песни или станции") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = streamUrlInput,
                            onValueChange = { streamUrlInput = it },
                            label = { Text(if (s.langCode == "uk") "Посилання (https://...)" else "Ссылка (https://...)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("stream_url_input")
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SacredCompactButton(
                                text = if (s.langCode == "uk") "У «Мої пісні»" else "В «Мои песни»",
                                icon = Icons.Default.BookmarkBorder,
                                style = CompactButtonStyle.TONAL,
                                onClick = {
                                    val cleanUrl = streamUrlInput.trim()
                                    if (cleanUrl.startsWith("http", ignoreCase = true)) {
                                        val isDirectFile = cleanUrl.substringBefore('?').lowercase()
                                            .let { it.endsWith(".mp3") || it.endsWith(".m4a") || it.endsWith(".ogg") || it.endsWith(".wav") }
                                        val item = WorshipTrackItem(
                                            id = "custom_${cleanUrl.hashCode()}",
                                            title = streamTitleInput.trim().ifBlank { "Христианская песня" },
                                            subtitle = if (isDirectFile) "Ссылка на аудиофайл" else "Сохранённый поток",
                                            url = cleanUrl,
                                            sourceType = if (isDirectFile) "ПЕСНЯ" else "РАДИО",
                                            isLiveStream = !isDirectFile,
                                            isDownloadable = isDirectFile,
                                            remoteUrl = cleanUrl
                                        )
                                        if (isDirectFile) onDownloadTrack(item) else onToggleSaveTrack(item)
                                    }
                                },
                                testTag = "pull_custom_link_button"
                            )
                            SacredCompactButton(
                                text = s.save,
                                icon = Icons.Default.Link,
                                style = CompactButtonStyle.PRIMARY,
                                onClick = { onSaveStream(streamUrlInput, streamTitleInput) },
                                testTag = "save_stream_button"
                            )
                        }
                    }
                }
            }
            item(key = "radio_health_bar") {
                val checkedCount = stationHealth.size
                val onlineCount = stationHealth.values.count { it }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (checkedCount > 0) {
                            if (s.langCode == "uk") "Онлайн: $onlineCount / $checkedCount" else "Онлайн: $onlineCount / $checkedCount"
                        } else {
                            if (s.langCode == "uk") "Перевірені станції (${WorshipAudioApi.curatedPresets.size})"
                            else "Проверенные станции (${WorshipAudioApi.curatedPresets.size})"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (checkedCount > 0 && onlineCount > 0) tokens.statusReady else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SacredCompactButton(
                        text = if (isCheckingStations) {
                            if (s.langCode == "uk") "Перевірка…" else "Проверка…"
                        } else {
                            if (s.langCode == "uk") "Перевірити" else "Проверить"
                        },
                        icon = Icons.Default.Refresh,
                        style = CompactButtonStyle.OUTLINED,
                        enabled = !isCheckingStations,
                        visualHeight = 32.dp,
                        onClick = onCheckStations,
                        testTag = "check_radio_stations_button"
                    )
                }
            }
            val sortedPresets = WorshipAudioApi.curatedPresets.sortedWith(
                compareByDescending<WorshipTrackItem> { it.id in favoriteStationIds }
                    .thenByDescending { stationHealth[it.id] == true }
                    .thenBy { stationHealth[it.id] == false }
            )
            val favPresets = sortedPresets.filter { it.id in favoriteStationIds }
            if (favPresets.isNotEmpty()) {
                item(key = "radio_favorites_header") {
                    Text(
                        text = if (s.langCode == "uk") "Обране (${favPresets.size})" else "Избранное (${favPresets.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = tokens.sacredGold,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                    )
                }
            }
            itemsIndexed(sortedPresets, key = { _, it -> it.id }) { idx, preset ->
                TrackListRow(
                    track = preset,
                    isSaved = preset.id in savedKeys || preset.url in savedKeys,
                    isFavorite = preset.id in favoriteStationIds,
                    healthStatus = stationHealth[preset.id],
                    onClick = {
                        streamUrlInput = preset.url
                        streamTitleInput = preset.title
                        onSaveStream(preset.url, preset.title)
                        onPlayTrackItem(preset, sortedPresets, idx)
                    },
                    onToggleFavorite = { onToggleFavoriteStation(preset.id) },
                    onToggleSave = { onToggleSaveTrack(preset) }
                )
            }
        }

        // === Mode 3: Automatic Open Worship & Praise Song Search ===
        if (preferences.musicMode == WorshipMusicMode.AUTO_SEARCH) {
            item {
                SacredNeonCard {
                    Text(
                        text = if (s.langCode == "uk") "Пошук пісень прославлення і поклоніння" else "Поиск песен прославления и поклонения",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = if (s.langCode == "uk") {
                            "Знаходить повні MP3-пісні (можна завантажити офлайн), уривки та християнське радіо."
                        } else {
                            "Ищет полные MP3-песни (можно скачать офлайн), отрывки и христианское радио."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = keywordsInput,
                        onValueChange = { keywordsInput = it },
                        label = { Text(if (s.langCode == "uk") "Назва, виконавець або тема" else "Название, исполнитель или тема") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("worship_search_keywords_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    val quickQueries = if (s.langCode == "uk") {
                        listOf("Прославлення", "Поклоніння", "Тихе піаніно", "Псалми", "Хор")
                    } else {
                        listOf("Прославление", "Поклонение", "Тихое пиано", "Псалмы", "Хор")
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(quickQueries) { _, q ->
                            FilterChip(
                                selected = keywordsInput.equals(q, ignoreCase = true),
                                onClick = {
                                    keywordsInput = q
                                    val styleHint = when {
                                        q.contains("пиан", ignoreCase = true) || q.contains("піан", ignoreCase = true) -> "piano"
                                        q.contains("хор", ignoreCase = true) -> "choir"
                                        else -> "worship"
                                    }
                                    searchStyle = styleHint
                                    onSearchWorship(q, searchLang, styleHint, vocalMode, false)
                                },
                                label = { Text(q) }
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(if (s.langCode == "uk") "Мова" else "Язык", style = MaterialTheme.typography.labelSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item { FilterChip(selected = searchLang == "ru", onClick = { searchLang = "ru" }, label = { Text("Русский") }) }
                        item { FilterChip(selected = searchLang == "uk", onClick = { searchLang = "uk" }, label = { Text("Українська") }) }
                        item { FilterChip(selected = searchLang == "en", onClick = { searchLang = "en" }, label = { Text("English") }) }
                    }
                    Text(if (s.langCode == "uk") "Стиль" else "Стиль", style = MaterialTheme.typography.labelSmall)
                    val styles = listOf(
                        "worship" to (if (s.langCode == "uk") "Прославлення" else "Прославление"),
                        "ambient" to (if (s.langCode == "uk") "Тихий фон" else "Тихий фон"),
                        "piano" to (if (s.langCode == "uk") "Піаніно" else "Пиано"),
                        "choir" to "Хор"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(styles) { _, (code, label) ->
                            FilterChip(selected = searchStyle == code, onClick = { searchStyle = code }, label = { Text(label) })
                        }
                    }
                    Text(if (s.langCode == "uk") "Голос" else "Голос", style = MaterialTheme.typography.labelSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = vocalMode == WorshipVocalMode.VOCAL,
                                onClick = { vocalMode = WorshipVocalMode.VOCAL },
                                label = { Text(if (s.langCode == "uk") "З голосом" else "С голосом") }
                            )
                        }
                        item {
                            FilterChip(
                                selected = vocalMode == WorshipVocalMode.INSTRUMENTAL,
                                onClick = { vocalMode = WorshipVocalMode.INSTRUMENTAL },
                                label = { Text(if (s.langCode == "uk") "Без слів" else "Без слов") }
                            )
                        }
                        item {
                            FilterChip(
                                selected = vocalMode == WorshipVocalMode.ANY,
                                onClick = { vocalMode = WorshipVocalMode.ANY },
                                label = { Text(if (s.langCode == "uk") "Будь-який" else "Любой") }
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SacredCompactButton(
                            text = s.actionSearch,
                            icon = Icons.Default.Search,
                            style = CompactButtonStyle.PRIMARY,
                            fullWidthPill = true,
                            onClick = { onSearchWorship(keywordsInput, searchLang, searchStyle, vocalMode, false) },
                            testTag = "search_worship_button",
                            modifier = Modifier.weight(1f)
                        )
                        SacredCompactButton(
                            text = if (s.langCode == "uk") "Знайти і грати" else "Найти и играть",
                            style = CompactButtonStyle.OUTLINED,
                            fullWidthPill = true,
                            onClick = { onSearchWorship(keywordsInput, searchLang, searchStyle, vocalMode, true) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (isSearching) {
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(if (s.langCode == "uk") "Шукаю пісні..." else "Ищу песни...", style = MaterialTheme.typography.bodyMedium)
                        }
                    } else if (!searchStatus.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(searchStatus, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            itemsIndexed(searchResults, key = { _, it -> it.id }) { idx, track ->
                val isSaved = track.id in savedKeys || track.url in savedKeys ||
                    (track.remoteUrl.isNotBlank() && track.remoteUrl in savedKeys)
                val isOffline = track.id in offlineKeys ||
                    (track.remoteUrl.isNotBlank() && track.remoteUrl in offlineKeys)
                TrackListRow(
                    track = track,
                    isSaved = isSaved,
                    isDownloaded = isOffline,
                    isDownloading = track.id in downloadingTrackIds,
                    onClick = { onPlayTrackItem(track, searchResults, idx) },
                    onToggleSave = { onToggleSaveTrack(track) },
                    onDownload = if (!track.isLiveStream && track.isDownloadable && !isOffline) {
                        { onDownloadTrack(track) }
                    } else null
                )
            }
        }

        // === Compact Offline Fallback Hint (no giant redundant bottom button) ===
        item {
            SacredNeonCard(goldAccentBorder = false, cornerRadius = 16.dp, glowMultiplier = 0.55f) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = tokens.sacredGold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (s.langCode == "uk") {
                            "Без інтернету автоматично вмикається тихий фон."
                        } else {
                            "Если пропадёт интернет, сам включится тихий фон."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
                AnimatedVisibility(visible = showAdvanced) {
                    Column {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = preferences.fallbackLocalName.ifBlank { s.defaultOfflinePadHint },
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.width(8.dp))
                            SacredCompactButton(
                                text = s.ownFileLabel,
                                style = CompactButtonStyle.OUTLINED,
                                visualHeight = 32.dp,
                                onClick = { fallbackAudioLauncher.launch(arrayOf("audio/*")) },
                                testTag = "pick_fallback_audio_button"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorshipBigQuickButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val tokens = LocalSacredNeon.current
    Box(
        modifier = modifier
            .height(50.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().height(42.dp),
            shape = RoundedCornerShape(12.dp),
            color = when {
                active -> MaterialTheme.colorScheme.primary.copy(alpha = if (tokens.isDark) 0.28f else 0.14f)
                tokens.isFlat -> MaterialTheme.colorScheme.surfaceContainerLow
                tokens.isDark -> MaterialTheme.colorScheme.surfaceContainerHigh
                else -> MaterialTheme.colorScheme.surface
            },
            shadowElevation = if (tokens.isFlat) 0.dp else if (tokens.isDark) 4.dp else 5.dp,
            border = BorderStroke(
                width = if (active) 1.4.dp else 1.dp,
                color = when {
                    active -> MaterialTheme.colorScheme.primary
                    tokens.isFlat -> MaterialTheme.colorScheme.outline
                    tokens.isDark -> Color.White.copy(alpha = 0.20f)
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.72f)
                }
            )
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 3.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun TrackListRow(
    track: WorshipTrackItem,
    isSaved: Boolean = false,
    isFavorite: Boolean = false,
    healthStatus: Boolean? = null,
    isDownloaded: Boolean = false,
    isDownloading: Boolean = false,
    showRemoveOnly: Boolean = false,
    onClick: () -> Unit,
    onToggleFavorite: (() -> Unit)? = null,
    onToggleSave: (() -> Unit)? = null,
    onDownload: (() -> Unit)? = null
) {
    val tokens = LocalSacredNeon.current
    val badgeColor = when {
        isDownloaded || track.sourceType == "ОФЛАЙН" -> tokens.statusReady
        track.sourceType == "ПОЛНАЯ" -> tokens.sacredGold
        else -> MaterialTheme.colorScheme.secondary
    }
    SacredNeonCard(
        modifier = Modifier.clickable(onClick = onClick),
        cornerRadius = 14.dp,
        glowMultiplier = 0.55f,
        goldAccentBorder = isFavorite,
        contentPadding = 10.dp
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Воспроизвести",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                if (healthStatus != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (healthStatus) tokens.statusReady else MaterialTheme.colorScheme.error)
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.5.sp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SacredPillBadge(
                        text = if (isDownloaded) "ОФЛАЙН" else track.sourceType,
                        accentColor = badgeColor
                    )
                    Text(
                        text = when (healthStatus) {
                            true -> "Онлайн • ${track.subtitle}"
                            false -> "Нет ответа • ${track.subtitle}"
                            null -> track.subtitle
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (healthStatus == false) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (onToggleFavorite != null) {
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("fav_worship_${track.id.take(18)}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Star else Icons.Default.FavoriteBorder,
                        contentDescription = if (isFavorite) "Убрать из избранного" else "В избранное",
                        tint = if (isFavorite) tokens.sacredGold else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            if (isDownloading) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                }
            } else if (onDownload != null) {
                IconButton(
                    onClick = onDownload,
                    modifier = Modifier.testTag("download_worship_${track.id.take(18)}")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowDownward,
                        contentDescription = "Скачать в приложение офлайн",
                        tint = tokens.sacredGold,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else if (isDownloaded && !showRemoveOnly) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Скачано офлайн",
                        tint = tokens.statusReady,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            if (onToggleSave != null) {
                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier.testTag("save_worship_${track.id.take(18)}")
                ) {
                    Icon(
                        imageVector = when {
                            showRemoveOnly -> Icons.Default.Delete
                            isSaved -> Icons.Default.Bookmark
                            else -> Icons.Default.BookmarkBorder
                        },
                        contentDescription = when {
                            showRemoveOnly -> "Удалить из сохранённых"
                            isSaved -> "Убрать из Мои песни"
                            else -> "Сохранить в приложение"
                        },
                        tint = when {
                            showRemoveOnly -> MaterialTheme.colorScheme.onSurfaceVariant
                            isSaved -> tokens.sacredGold
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

private fun formatDurationMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "%02d:%02d".format(min, sec)
}
