package com.example.audio

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class WorshipPlayerState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentTitle: String = "Музыка прославления не выбрана",
    val currentSubtitle: String = "Выберите файл, ссылку или автопоиск",
    val currentUri: String = "",
    val volume: Float = 0.7f,
    val fadeInActive: Boolean = false,
    val fallbackActivated: Boolean = false,
    val sleepTimerRemainingSec: Int = 0,
    val isDucked: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isLiveStream: Boolean = false,
    val errorMessage: String? = null,
    val playlist: List<WorshipTrackItem> = emptyList(),
    val currentIndex: Int = 0,
    val canRetryStream: Boolean = false,
    val retryUri: String = "",
    val retryTitle: String = "",
    val retrySubtitle: String = ""
)

/**
 * Process-wide controller bridging Compose UI / ViewModel / AlarmReceiver with
 * WorshipPlaybackService (Media3 ExoPlayer foreground service).
 */
object WorshipAudioController {

    private val _state = MutableStateFlow(WorshipPlayerState())
    val state: StateFlow<WorshipPlayerState> = _state.asStateFlow()

    internal fun updateState(block: (WorshipPlayerState) -> WorshipPlayerState) {
        _state.update(block)
    }

    fun playTrack(
        context: Context,
        title: String,
        subtitle: String,
        uri: String,
        volume: Float,
        fadeInSeconds: Int,
        fallbackUri: String = "",
        fallbackName: String = "",
        playlist: List<WorshipTrackItem> = emptyList(),
        startIndex: Int = 0
    ) {
        val intent = Intent(context, WorshipPlaybackService::class.java).apply {
            action = WorshipPlaybackService.ACTION_PLAY
            putExtra(WorshipPlaybackService.EXTRA_URI, uri)
            putExtra(WorshipPlaybackService.EXTRA_TITLE, title)
            putExtra(WorshipPlaybackService.EXTRA_SUBTITLE, subtitle)
            putExtra(WorshipPlaybackService.EXTRA_VOLUME, volume)
            putExtra(WorshipPlaybackService.EXTRA_FADE_IN_SEC, fadeInSeconds)
            putExtra(WorshipPlaybackService.EXTRA_FALLBACK_URI, fallbackUri)
            putExtra(WorshipPlaybackService.EXTRA_FALLBACK_NAME, fallbackName)
        }
        if (playlist.isNotEmpty()) {
            _state.update { it.copy(playlist = playlist, currentIndex = startIndex.coerceIn(0, playlist.lastIndex)) }
        }
        runCatching { ContextCompat.startForegroundService(context, intent) }
    }

    fun retryLastStream(context: Context, volume: Float, fallbackUri: String = "", fallbackName: String = "") {
        val s = _state.value
        if (s.retryUri.isBlank()) return
        playTrack(
            context = context,
            title = s.retryTitle.ifBlank { "Радио" },
            subtitle = s.retrySubtitle.ifBlank { "Прямой эфир" },
            uri = s.retryUri,
            volume = volume,
            fadeInSeconds = 0,
            fallbackUri = fallbackUri,
            fallbackName = fallbackName,
            playlist = s.playlist,
            startIndex = s.currentIndex
        )
    }

    fun togglePlayPause(context: Context) {
        val intent = Intent(context, WorshipPlaybackService::class.java).apply {
            action = WorshipPlaybackService.ACTION_TOGGLE_PLAY
        }
        runCatching { context.startService(intent) }
    }

    fun stop(context: Context) {
        val intent = Intent(context, WorshipPlaybackService::class.java).apply {
            action = WorshipPlaybackService.ACTION_STOP
        }
        runCatching { context.startService(intent) }
    }

    fun setVolume(context: Context, volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _state.update { it.copy(volume = clamped) }
        val intent = Intent(context, WorshipPlaybackService::class.java).apply {
            action = WorshipPlaybackService.ACTION_SET_VOLUME
            putExtra(WorshipPlaybackService.EXTRA_VOLUME, clamped)
        }
        runCatching { context.startService(intent) }
    }

    fun setDucking(context: Context, ducked: Boolean) {
        if (_state.value.isDucked == ducked) return
        _state.update { it.copy(isDucked = ducked) }
        if (!_state.value.isPlaying) return
        val intent = Intent(context, WorshipPlaybackService::class.java).apply {
            action = WorshipPlaybackService.ACTION_SET_DUCKING
            putExtra(WorshipPlaybackService.EXTRA_DUCKED, ducked)
        }
        runCatching { context.startService(intent) }
    }

    fun setSleepTimer(context: Context, minutes: Int) {
        val intent = Intent(context, WorshipPlaybackService::class.java).apply {
            action = WorshipPlaybackService.ACTION_SET_SLEEP_TIMER
            putExtra(WorshipPlaybackService.EXTRA_SLEEP_MIN, minutes)
        }
        runCatching { context.startService(intent) }
    }

    fun seekTo(context: Context, positionMs: Long) {
        val safePos = positionMs.coerceAtLeast(0L)
        _state.update { it.copy(positionMs = safePos) }
        val intent = Intent(context, WorshipPlaybackService::class.java).apply {
            action = WorshipPlaybackService.ACTION_SEEK_TO
            putExtra(WorshipPlaybackService.EXTRA_SEEK_MS, safePos)
        }
        runCatching { context.startService(intent) }
    }

    fun seekBy(context: Context, deltaMs: Long) {
        val s = _state.value
        val maxDur = if (s.durationMs > 0L) s.durationMs else Long.MAX_VALUE
        val target = (s.positionMs + deltaMs).coerceIn(0L, maxDur)
        seekTo(context, target)
    }

    fun playNext(context: Context, volume: Float, fadeInSeconds: Int, fallbackUri: String, fallbackName: String) {
        val s = _state.value
        if (s.playlist.isEmpty()) return
        val nextIdx = (s.currentIndex + 1) % s.playlist.size
        val item = s.playlist[nextIdx]
        playTrack(context, item.title, item.subtitle, item.url, volume, fadeInSeconds, fallbackUri, fallbackName, s.playlist, nextIdx)
    }

    fun playPrevious(context: Context, volume: Float, fadeInSeconds: Int, fallbackUri: String, fallbackName: String) {
        val s = _state.value
        if (s.playlist.isEmpty()) return
        val prevIdx = if (s.currentIndex - 1 < 0) s.playlist.lastIndex else s.currentIndex - 1
        val item = s.playlist[prevIdx]
        playTrack(context, item.title, item.subtitle, item.url, volume, fadeInSeconds, fallbackUri, fallbackName, s.playlist, prevIdx)
    }

    fun scanLocalAudioFolder(context: Context, treeUriString: String): List<WorshipTrackItem> {
        if (treeUriString.isBlank()) return emptyList()
        val allowedExt = setOf("mp3", "flac", "m4a", "ogg", "wav", "aac")
        return runCatching {
            val treeUri = treeUriString.toUri()
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(
                treeUri,
                DocumentsContract.getTreeDocumentId(treeUri)
            )
            val result = mutableListOf<WorshipTrackItem>()
            context.contentResolver.query(
                childrenUri,
                arrayOf(
                    DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                    DocumentsContract.Document.COLUMN_MIME_TYPE
                ),
                null,
                null,
                null
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    val docId = cursor.getString(0) ?: continue
                    val displayName = cursor.getString(1) ?: "Аудиофайл"
                    val mime = cursor.getString(2).orEmpty()
                    val ext = displayName.substringAfterLast('.', "").lowercase()
                    if (mime.startsWith("audio/") || ext in allowedExt) {
                        val docUri: Uri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                        result.add(
                            WorshipTrackItem(
                                id = docId,
                                title = displayName.substringBeforeLast('.'),
                                subtitle = "Локальная папка • ${ext.uppercase().ifBlank { "AUDIO" }}",
                                url = docUri.toString(),
                                sourceType = "LOCAL",
                                isLiveStream = false
                            )
                        )
                    }
                }
            }
            result.sortedBy { it.title }
        }.getOrDefault(emptyList())
    }
}
