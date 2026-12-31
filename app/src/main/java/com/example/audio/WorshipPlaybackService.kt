package com.example.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.annotation.OptIn
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.net.toUri
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Foreground Media3 (ExoPlayer) worship playback service supporting:
 * - Independent volume control
 * - Smooth fade-in ramp over configurable seconds
 * - Sleep / fade-out timer
 * - Automatic fallback to local device audio track on network/stream failure
 */
class WorshipPlaybackService : MediaSessionService() {

    private var player: ExoPlayer? = null
    private var mediaSession: MediaSession? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var fadeJob: Job? = null
    private var sleepJob: Job? = null
    private var progressJob: Job? = null
    private var targetVolume: Float = 0.7f
    private var isDucked: Boolean = false
    private var duckJob: Job? = null
    private var fallbackUri: String = ""
    private var fallbackName: String = ""
    private var usedFallbackForCurrent: Boolean = false
    private var usedBuiltinPad: Boolean = false
    private var currentTitle: String = "Музыка прославления"
    private var lastAttemptedUri: String = ""
    private var lastAttemptedTitle: String = ""
    private var lastAttemptedSubtitle: String = ""

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()
        ensureNotificationChannel()

        // Resilient buffer for live Christian radio streams over mobile networks
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                2_500,  // minBufferMs
                20_000, // maxBufferMs
                1_200,  // bufferForPlaybackMs
                2_500   // bufferForPlaybackAfterRebufferMs
            )
            .build()

        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(12_000)
            .setReadTimeoutMs(18_000)
            .setUserAgent("Mozilla/5.0 (Linux; Android 13) MorningBible/2.0")

        val dataSourceFactory = DefaultDataSource.Factory(this, httpDataSourceFactory)

        val exo = ExoPlayer.Builder(this)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .setLoadControl(loadControl)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .setUsage(C.USAGE_MEDIA)
                    .build(),
                true
            )
            .setHandleAudioBecomingNoisy(true)
            .build()

        exo.repeatMode = Player.REPEAT_MODE_ONE
        exo.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                WorshipAudioController.updateState {
                    it.copy(
                        isPlaying = isPlaying,
                        isBuffering = false,
                        isLiveStream = exo.isCurrentMediaItemLive || exo.duration <= 0L
                    )
                }
                if (isPlaying) startProgressPolling() else progressJob?.cancel()
                updateForegroundNotification()
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                WorshipAudioController.updateState {
                    it.copy(
                        isBuffering = playbackState == Player.STATE_BUFFERING,
                        isPlaying = exo.isPlaying
                    )
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                val failedIsOnline = lastAttemptedUri.startsWith("http", ignoreCase = true)
                if (!usedFallbackForCurrent && fallbackUri.isNotBlank()) {
                    usedFallbackForCurrent = true
                    WorshipAudioController.updateState {
                        it.copy(
                            fallbackActivated = true,
                            errorMessage = if (failedIsOnline) {
                                "«${lastAttemptedTitle.ifBlank { "Радио" }}» не ответило — включён резервный трек"
                            } else {
                                "Не удалось открыть файл — включён резервный трек"
                            },
                            currentTitle = fallbackName.ifBlank { "Резервный трек" },
                            currentSubtitle = "Офлайн-резерв с устройства",
                            currentUri = fallbackUri,
                            canRetryStream = failedIsOnline,
                            retryUri = if (failedIsOnline) lastAttemptedUri else "",
                            retryTitle = lastAttemptedTitle,
                            retrySubtitle = lastAttemptedSubtitle
                        )
                    }
                    playUriInternal(
                        uri = fallbackUri,
                        title = fallbackName.ifBlank { "Резервный трек" },
                        fadeInSeconds = 0
                    )
                } else if (!usedBuiltinPad) {
                    usedBuiltinPad = true
                    val padFile = runCatching { AmbientFallbackAudio.getOrCreateSync(this@WorshipPlaybackService) }.getOrNull()
                    if (padFile != null) {
                        val padUri = padFile.toURI().toString()
                        WorshipAudioController.updateState {
                            it.copy(
                                fallbackActivated = true,
                                errorMessage = if (failedIsOnline) {
                                    "«${lastAttemptedTitle.ifBlank { "Радио" }}» не ответило — включён тихий фон. Попробуйте другую станцию."
                                } else {
                                    "Не удалось открыть источник — включён тихий фон"
                                },
                                currentTitle = "Тихий фон (офлайн)",
                                currentSubtitle = "Встроенный звук для молитвы",
                                currentUri = padUri,
                                canRetryStream = failedIsOnline,
                                retryUri = if (failedIsOnline) lastAttemptedUri else "",
                                retryTitle = lastAttemptedTitle,
                                retrySubtitle = lastAttemptedSubtitle
                            )
                        }
                        playUriInternal(padUri, "Тихий фон (офлайн)", fadeInSeconds = 0)
                    } else {
                        WorshipAudioController.updateState {
                            it.copy(
                                isPlaying = false,
                                isBuffering = false,
                                errorMessage = "Не удалось включить звук. Попробуйте тихий фон или свой файл.",
                                canRetryStream = failedIsOnline,
                                retryUri = if (failedIsOnline) lastAttemptedUri else "",
                                retryTitle = lastAttemptedTitle,
                                retrySubtitle = lastAttemptedSubtitle
                            )
                        }
                    }
                } else {
                    WorshipAudioController.updateState {
                        it.copy(
                            isPlaying = false,
                            isBuffering = false,
                            errorMessage = "Не удалось включить источник. Попробуйте снова или выберите другой.",
                            canRetryStream = failedIsOnline,
                            retryUri = if (failedIsOnline) lastAttemptedUri else "",
                            retryTitle = lastAttemptedTitle,
                            retrySubtitle = lastAttemptedSubtitle
                        )
                    }
                }
            }
        })

        player = exo
        mediaSession = MediaSession.Builder(this, exo).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        val action = intent?.action ?: return START_STICKY

        when (action) {
            ACTION_PLAY -> {
                val uri = intent.getStringExtra(EXTRA_URI).orEmpty()
                val title = intent.getStringExtra(EXTRA_TITLE).orEmpty().ifBlank { "Музыка прославления" }
                val subtitle = intent.getStringExtra(EXTRA_SUBTITLE).orEmpty()
                targetVolume = intent.getFloatExtra(EXTRA_VOLUME, targetVolume).coerceIn(0f, 1f)
                val fadeInSec = intent.getIntExtra(EXTRA_FADE_IN_SEC, 0)
                fallbackUri = intent.getStringExtra(EXTRA_FALLBACK_URI).orEmpty()
                fallbackName = intent.getStringExtra(EXTRA_FALLBACK_NAME).orEmpty()
                usedFallbackForCurrent = false
                usedBuiltinPad = false
                isDucked = WorshipAudioController.state.value.isDucked
                currentTitle = title

                val fgType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                } else {
                    0
                }
                runCatching {
                    ServiceCompat.startForeground(
                        this,
                        NOTIFICATION_ID,
                        buildNotification(title, isPlaying = true),
                        fgType
                    )
                }.onFailure {
                    runCatching { startForeground(NOTIFICATION_ID, buildNotification(title, isPlaying = true)) }
                }

                if (uri.isNotBlank()) {
                    lastAttemptedUri = uri
                    lastAttemptedTitle = title
                    lastAttemptedSubtitle = subtitle
                    WorshipAudioController.updateState {
                        it.copy(
                            currentTitle = title,
                            currentSubtitle = subtitle,
                            currentUri = uri,
                            volume = targetVolume,
                            fallbackActivated = false,
                            errorMessage = null,
                            isBuffering = uri.startsWith("http", ignoreCase = true),
                            canRetryStream = false,
                            retryUri = "",
                            retryTitle = "",
                            retrySubtitle = ""
                        )
                    }
                    playUriInternal(uri, title, fadeInSec)
                } else if (fallbackUri.isNotBlank()) {
                    lastAttemptedUri = fallbackUri
                    lastAttemptedTitle = fallbackName
                    lastAttemptedSubtitle = "Офлайн-резерв с устройства"
                    usedFallbackForCurrent = true
                    WorshipAudioController.updateState {
                        it.copy(
                            currentTitle = fallbackName.ifBlank { "Резервный трек" },
                            currentSubtitle = "Офлайн-резерв с устройства",
                            currentUri = fallbackUri,
                            fallbackActivated = true,
                            errorMessage = null,
                            isBuffering = false,
                            canRetryStream = false
                        )
                    }
                    playUriInternal(fallbackUri, fallbackName.ifBlank { "Резервный трек" }, fadeInSec)
                } else {
                    lastAttemptedUri = ""
                    usedBuiltinPad = true
                    serviceScope.launch {
                        val padFile = AmbientFallbackAudio.getOrCreate(this@WorshipPlaybackService)
                        val padUri = padFile.toURI().toString()
                        WorshipAudioController.updateState {
                            it.copy(
                                currentTitle = title.ifBlank { "Тихий фон (офлайн)" },
                                currentSubtitle = subtitle.ifBlank { "Встроенный звук для молитвы" },
                                currentUri = padUri,
                                fallbackActivated = false,
                                errorMessage = null,
                                isBuffering = false,
                                canRetryStream = false
                            )
                        }
                        playUriInternal(padUri, title.ifBlank { "Тихий фон (офлайн)" }, fadeInSec)
                    }
                }
            }

            ACTION_TOGGLE_PLAY -> {
                val p = player ?: return START_STICKY
                if (p.isPlaying) {
                    p.pause()
                } else if (p.mediaItemCount > 0) {
                    when (p.playbackState) {
                        Player.STATE_IDLE -> p.prepare()
                        Player.STATE_ENDED -> p.seekToDefaultPosition()
                        else -> Unit
                    }
                    p.play()
                }
                updateForegroundNotification()
            }

            ACTION_SET_VOLUME -> {
                targetVolume = intent.getFloatExtra(EXTRA_VOLUME, targetVolume).coerceIn(0f, 1f)
                fadeJob?.cancel()
                player?.volume = if (isDucked) targetVolume * 0.22f else targetVolume
                WorshipAudioController.updateState { it.copy(volume = targetVolume, fadeInActive = false) }
            }

            ACTION_SET_DUCKING -> {
                val ducked = intent.getBooleanExtra(EXTRA_DUCKED, false)
                isDucked = ducked
                applySmoothDuck(ducked)
            }

            ACTION_SET_SLEEP_TIMER -> {
                val minutes = intent.getIntExtra(EXTRA_SLEEP_MIN, 0)
                startSleepTimer(minutes)
            }

            ACTION_SEEK_TO -> {
                val targetMs = intent.getLongExtra(EXTRA_SEEK_MS, 0L).coerceAtLeast(0L)
                val exo = player ?: return START_STICKY
                if (exo.isCurrentMediaItemSeekable && !exo.isCurrentMediaItemLive) {
                    val safe = if (exo.duration > 0L) targetMs.coerceIn(0L, exo.duration) else targetMs
                    exo.seekTo(safe)
                    WorshipAudioController.updateState { it.copy(positionMs = safe) }
                }
            }

            ACTION_STOP -> {
                fadeJob?.cancel()
                duckJob?.cancel()
                sleepJob?.cancel()
                progressJob?.cancel()
                player?.stop()
                WorshipAudioController.updateState {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        fadeInActive = false,
                        sleepTimerRemainingSec = 0,
                        positionMs = 0L,
                        durationMs = 0L,
                        errorMessage = null
                    )
                }
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_STICKY
    }

    private fun startProgressPolling() {
        progressJob?.cancel()
        progressJob = serviceScope.launch {
            var lastLive: Boolean? = null
            while (true) {
                val exo = player ?: break
                val dur = exo.duration.takeIf { it > 0L && it != C.TIME_UNSET } ?: 0L
                val live = exo.isCurrentMediaItemLive || dur == 0L
                if (!live) {
                    val pos = exo.currentPosition.coerceAtLeast(0L)
                    WorshipAudioController.updateState {
                        it.copy(
                            positionMs = pos,
                            durationMs = dur,
                            isLiveStream = false
                        )
                    }
                    lastLive = false
                    delay(500L)
                } else {
                    if (lastLive != true) {
                        WorshipAudioController.updateState {
                            it.copy(
                                positionMs = 0L,
                                durationMs = 0L,
                                isLiveStream = true
                            )
                        }
                        lastLive = true
                    }
                    delay(1500L)
                }
            }
        }
    }

    private fun playUriInternal(uri: String, title: String, fadeInSeconds: Int) {
        val exo = player ?: return
        val isOnline = uri.startsWith("http", ignoreCase = true)
        val cleanPath = uri.substringBefore('?').lowercase()
        val mimeType = when {
            cleanPath.endsWith(".m3u8") -> MimeTypes.APPLICATION_M3U8
            cleanPath.endsWith(".mpd") -> MimeTypes.APPLICATION_MPD
            else -> null
        }
        exo.repeatMode = if (isOnline) Player.REPEAT_MODE_OFF else Player.REPEAT_MODE_ONE
        val mediaItemBuilder = MediaItem.Builder()
            .setUri(uri.toUri())
            .setMediaMetadata(MediaMetadata.Builder().setTitle(title).build())
        if (mimeType != null) {
            mediaItemBuilder.setMimeType(mimeType)
        }
        exo.setMediaItem(mediaItemBuilder.build())
        exo.prepare()
        startFadeIn(fadeInSeconds)
        exo.play()
    }

    private fun applySmoothDuck(ducked: Boolean) {
        val exo = player ?: return
        duckJob?.cancel()
        val startVol = exo.volume
        val endVol = if (ducked) (targetVolume * 0.22f).coerceAtLeast(0.03f) else targetVolume
        val steps = 10
        duckJob = serviceScope.launch {
            for (s in 1..steps) {
                delay(45L)
                val t = s.toFloat() / steps.toFloat()
                exo.volume = (startVol + (endVol - startVol) * t).coerceIn(0f, 1f)
            }
        }
    }

    private fun startFadeIn(fadeInSeconds: Int) {
        fadeJob?.cancel()
        val exo = player ?: return
        val destVolume = if (isDucked) targetVolume * 0.22f else targetVolume
        if (fadeInSeconds <= 1 || destVolume <= 0.01f) {
            exo.volume = destVolume
            WorshipAudioController.updateState { it.copy(fadeInActive = false) }
            return
        }

        val steps = 30
        val stepDelayMs = (fadeInSeconds * 1000L) / steps
        exo.volume = 0.02f
        WorshipAudioController.updateState { it.copy(fadeInActive = true) }

        fadeJob = serviceScope.launch {
            for (step in 1..steps) {
                delay(stepDelayMs)
                val progress = step.toFloat() / steps.toFloat()
                val curDest = if (isDucked) targetVolume * 0.22f else targetVolume
                exo.volume = (progress * progress * curDest).coerceIn(0.02f, curDest.coerceAtLeast(0.02f))
            }
            exo.volume = if (isDucked) targetVolume * 0.22f else targetVolume
            WorshipAudioController.updateState { it.copy(fadeInActive = false) }
        }
    }

    private fun startSleepTimer(minutes: Int) {
        sleepJob?.cancel()
        if (minutes <= 0) {
            WorshipAudioController.updateState { it.copy(sleepTimerRemainingSec = 0) }
            return
        }
        var remaining = minutes * 60
        WorshipAudioController.updateState { it.copy(sleepTimerRemainingSec = remaining) }
        sleepJob = serviceScope.launch {
            while (remaining > 0) {
                delay(1000L)
                remaining--
                WorshipAudioController.updateState { it.copy(sleepTimerRemainingSec = remaining) }
                // Gentle 15-second fade-out before stopping (respecting TTS ducking)
                if (remaining in 1..15) {
                    val ratio = remaining / 15f
                    val base = if (isDucked) targetVolume * 0.22f else targetVolume
                    player?.volume = (base * ratio).coerceAtLeast(0f)
                }
            }
            player?.pause()
            player?.volume = if (isDucked) targetVolume * 0.22f else targetVolume
            WorshipAudioController.updateState { it.copy(isPlaying = false, sleepTimerRemainingSec = 0) }
        }
    }

    private fun updateForegroundNotification() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(
            NOTIFICATION_ID,
            buildNotification(currentTitle, isPlaying = player?.isPlaying == true)
        )
    }

    private fun buildNotification(title: String, isPlaying: Boolean): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val toggleIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, WorshipPlaybackService::class.java).apply { action = ACTION_TOGGLE_PLAY },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this,
            2,
            Intent(this, WorshipPlaybackService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_cross)
            .setContentTitle(title)
            .setContentText(if (isPlaying) "Прославление звучит" else "На паузе")
            .setContentIntent(openIntent)
            .setOngoing(isPlaying)
            .addAction(0, if (isPlaying) "Пауза" else "Играть", toggleIntent)
            .addAction(0, "Стоп", stopIntent)
            .build()
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_music),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notification_channel_music_desc)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        fadeJob?.cancel()
        duckJob?.cancel()
        sleepJob?.cancel()
        progressJob?.cancel()
        mediaSession?.release()
        mediaSession = null
        player?.release()
        player = null
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "worship_playback_channel"
        const val NOTIFICATION_ID = 4201

        const val ACTION_PLAY = "com.example.audio.ACTION_PLAY"
        const val ACTION_TOGGLE_PLAY = "com.example.audio.ACTION_TOGGLE_PLAY"
        const val ACTION_STOP = "com.example.audio.ACTION_STOP"
        const val ACTION_SET_VOLUME = "com.example.audio.ACTION_SET_VOLUME"
        const val ACTION_SET_DUCKING = "com.example.audio.ACTION_SET_DUCKING"
        const val ACTION_SET_SLEEP_TIMER = "com.example.audio.ACTION_SET_SLEEP_TIMER"
        const val ACTION_SEEK_TO = "com.example.audio.ACTION_SEEK_TO"

        const val EXTRA_URI = "extra_uri"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_SUBTITLE = "extra_subtitle"
        const val EXTRA_VOLUME = "extra_volume"
        const val EXTRA_DUCKED = "extra_ducked"
        const val EXTRA_FADE_IN_SEC = "extra_fade_in_sec"
        const val EXTRA_FALLBACK_URI = "extra_fallback_uri"
        const val EXTRA_FALLBACK_NAME = "extra_fallback_name"
        const val EXTRA_SLEEP_MIN = "extra_sleep_min"
        const val EXTRA_SEEK_MS = "extra_seek_ms"
    }
}
