package com.example.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.audio.WorshipAudioController
import com.example.data.db.MorningBibleDatabase
import com.example.data.prefs.AppPreferencesRepository
import com.example.data.prefs.WorshipMusicMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MorningAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (action) {
                    Intent.ACTION_BOOT_COMPLETED,
                    Intent.ACTION_MY_PACKAGE_REPLACED,
                    "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED" -> {
                        val dao = MorningBibleDatabase.getInstance(context).bibleDao()
                        dao.getEnabledAlarms().forEach { AlarmScheduler.schedule(context, it) }
                    }

                    AlarmScheduler.ACTION_MORNING_ALARM -> {
                        val alarmId = intent.getIntExtra(AlarmScheduler.EXTRA_ALARM_ID, -1)
                        val label = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_LABEL)
                            ?: context.getString(R.string.alarm_notification_title)
                        val fadeInSec = intent.getIntExtra(AlarmScheduler.EXTRA_FADE_IN_SECONDS, 5)
                        val autoOpenBible = intent.getBooleanExtra(AlarmScheduler.EXTRA_AUTO_OPEN_BIBLE, true)
                        val autoStartMusic = intent.getBooleanExtra(AlarmScheduler.EXTRA_AUTO_START_MUSIC, true)

                        // Acquire brief wakeup lock for reliable wakeup on budget & OxygenOS devices
                        val pm = context.getSystemService(PowerManager::class.java)
                        val wakeLock = runCatching {
                            pm.newWakeLock(
                                PowerManager.PARTIAL_WAKE_LOCK,
                                "MorningBible:AlarmWakeLock"
                            ).apply { acquire(10_000L) }
                        }.getOrNull()
                        try {
                            // Re-schedule next repeating occurrence
                            if (alarmId > 0) {
                                val dao = MorningBibleDatabase.getInstance(context).bibleDao()
                                dao.getAlarmById(alarmId)?.let { AlarmScheduler.schedule(context, it) }
                            }

                            // Start worship playback with configured fade-in
                            if (autoStartMusic) {
                                val prefs = AppPreferencesRepository(context).preferencesFlow.first()
                                val (uri, title, subtitle) = when (prefs.musicMode) {
                                    WorshipMusicMode.LOCAL_FILE -> {
                                        if (prefs.localAudioUri.isNotBlank()) {
                                            Triple(prefs.localAudioUri, prefs.localAudioName.ifBlank { "Локальный трек" }, "Файл с телефона")
                                        } else {
                                            Triple(prefs.fallbackLocalUri, prefs.fallbackLocalName.ifBlank { "Резервный трек" }, "Резервный файл")
                                        }
                                    }
                                    WorshipMusicMode.SAVED_URL ->
                                        Triple(prefs.savedStreamUrl, prefs.savedStreamTitle.ifBlank { "Поток прославления" }, "Сохранённая ссылка")
                                    WorshipMusicMode.AUTO_SEARCH ->
                                        Triple(prefs.savedStreamUrl, prefs.savedStreamTitle.ifBlank { "Утреннее прославление" }, "Онлайн-поток (с резервом)")
                                }
                                WorshipAudioController.playTrack(
                                    context = context,
                                    title = title,
                                    subtitle = subtitle,
                                    uri = uri,
                                    volume = prefs.worshipVolume,
                                    fadeInSeconds = fadeInSec,
                                    fallbackUri = prefs.fallbackLocalUri,
                                    fallbackName = prefs.fallbackLocalName
                                )
                            }

                            showFullScreenAlarmNotification(context, label, autoOpenBible)

                            runCatching {
                                val launchIntent = Intent(context, MainActivity::class.java).apply {
                                    addFlags(
                                        Intent.FLAG_ACTIVITY_NEW_TASK or
                                            Intent.FLAG_ACTIVITY_SINGLE_TOP or
                                            Intent.FLAG_ACTIVITY_CLEAR_TOP
                                    )
                                    putExtra(AlarmScheduler.EXTRA_MORNING_ALARM_TRIGGERED, true)
                                    putExtra(AlarmScheduler.EXTRA_ALARM_LABEL, label)
                                    putExtra(AlarmScheduler.EXTRA_AUTO_OPEN_BIBLE, autoOpenBible)
                                }
                                context.startActivity(launchIntent)
                            }
                        } finally {
                            runCatching {
                                if (wakeLock?.isHeld == true) wakeLock.release()
                            }
                        }
                    }

                    AlarmScheduler.ACTION_SNOOZE_ALARM -> {
                        context.getSystemService(NotificationManager::class.java).cancel(ALARM_NOTIFICATION_ID)
                        WorshipAudioController.stop(context)
                        AlarmScheduler.scheduleSnooze(context, 5)
                    }

                    AlarmScheduler.ACTION_DISMISS_ALARM -> {
                        context.getSystemService(NotificationManager::class.java).cancel(ALARM_NOTIFICATION_ID)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun showFullScreenAlarmNotification(
        context: Context,
        label: String,
        autoOpenBible: Boolean
    ) {
        val manager = context.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                ALARM_CHANNEL_ID,
                context.getString(R.string.notification_channel_alarm),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_alarm_desc)
                enableVibration(true)
                setSound(
                    null,
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .build()
                )
            }
            manager.createNotificationChannel(channel)
        }

        val fullScreenIntent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra(AlarmScheduler.EXTRA_MORNING_ALARM_TRIGGERED, true)
            putExtra(AlarmScheduler.EXTRA_ALARM_LABEL, label)
            putExtra(AlarmScheduler.EXTRA_AUTO_OPEN_BIBLE, autoOpenBible)
        }
        val fullScreenPi = PendingIntent.getActivity(
            context,
            8101,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozePi = PendingIntent.getBroadcast(
            context,
            8102,
            Intent(context, MorningAlarmReceiver::class.java).apply {
                action = AlarmScheduler.ACTION_SNOOZE_ALARM
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, ALARM_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_cross)
            .setContentTitle(label)
            .setContentText(context.getString(R.string.alarm_notification_body))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setAutoCancel(true)
            .setFullScreenIntent(fullScreenPi, true)
            .setContentIntent(fullScreenPi)
            .addAction(0, "Ещё 5 мин", snoozePi)
            .addAction(0, "Открыть", fullScreenPi)
            .build()

        runCatching {
            manager.notify(ALARM_NOTIFICATION_ID, notification)
        }
    }

    companion object {
        const val ALARM_CHANNEL_ID = "morning_alarm_channel"
        const val ALARM_NOTIFICATION_ID = 4101
    }
}
