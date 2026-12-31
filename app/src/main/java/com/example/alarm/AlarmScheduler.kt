package com.example.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.MainActivity
import com.example.data.db.AlarmScheduleEntity
import java.util.Calendar

object AlarmScheduler {

    const val ACTION_MORNING_ALARM = "com.example.ACTION_MORNING_ALARM"
    const val ACTION_SNOOZE_ALARM = "com.example.ACTION_SNOOZE_ALARM"
    const val ACTION_DISMISS_ALARM = "com.example.ACTION_DISMISS_ALARM"

    const val EXTRA_ALARM_ID = "extra_alarm_id"
    const val EXTRA_ALARM_LABEL = "extra_alarm_label"
    const val EXTRA_FADE_IN_SECONDS = "extra_fade_in_seconds"
    const val EXTRA_AUTO_OPEN_BIBLE = "extra_auto_open_bible"
    const val EXTRA_AUTO_START_MUSIC = "extra_auto_start_music"
    const val EXTRA_MORNING_ALARM_TRIGGERED = "extra_morning_alarm_triggered"

    fun canScheduleExactAlarms(context: Context): Boolean {
        val manager = context.getSystemService(AlarmManager::class.java)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            manager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun schedule(context: Context, alarm: AlarmScheduleEntity) {
        if (!alarm.enabled) {
            cancel(context, alarm.id)
            return
        }
        val triggerAtMillis = computeNextTriggerMillis(alarm.hour, alarm.minute, alarm.daysMask)
            ?: return
        val manager = context.getSystemService(AlarmManager::class.java)
        val pendingIntent = buildTriggerPendingIntent(context, alarm)

        val showIntent = PendingIntent.getActivity(
            context,
            alarm.id + 5000,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        runCatching {
            if (canScheduleExactAlarms(context)) {
                manager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent),
                    pendingIntent
                )
            } else {
                manager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        }.onFailure {
            runCatching {
                manager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        }
    }

    fun scheduleSnooze(context: Context, minutes: Int = 5) {
        val manager = context.getSystemService(AlarmManager::class.java)
        val triggerAt = System.currentTimeMillis() + minutes * 60_000L
        val intent = Intent(context, MorningAlarmReceiver::class.java).apply {
            action = ACTION_MORNING_ALARM
            putExtra(EXTRA_ALARM_ID, -1)
            putExtra(EXTRA_ALARM_LABEL, "Повтор утренней молитвы")
            putExtra(EXTRA_FADE_IN_SECONDS, 25)
            putExtra(EXTRA_AUTO_OPEN_BIBLE, true)
            putExtra(EXTRA_AUTO_START_MUSIC, true)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            9991,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            if (canScheduleExactAlarms(context)) {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            } else {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            }
        }.onFailure {
            runCatching {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            }
        }
    }

    fun cancel(context: Context, alarmId: Int) {
        val manager = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, MorningAlarmReceiver::class.java).apply {
            action = ACTION_MORNING_ALARM
        }
        val pi = PendingIntent.getBroadcast(
            context,
            alarmId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        manager.cancel(pi)
    }

    /**
     * Bit 0 = Monday .. Bit 6 = Sunday.
     */
    fun computeNextTriggerMillis(
        hour: Int,
        minute: Int,
        daysMask: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): Long? {
        if (daysMask == 0) return null
        val now = Calendar.getInstance().apply { timeInMillis = nowMillis }
        for (offsetDays in 0..7) {
            val candidate = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, offsetDays)
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (candidate.timeInMillis <= now.timeInMillis + 1000L) continue
            val dayBit = calendarDayToBit(candidate.get(Calendar.DAY_OF_WEEK))
            if ((daysMask and (1 shl dayBit)) != 0) {
                return candidate.timeInMillis
            }
        }
        return null
    }

    fun calendarDayToBit(calendarDay: Int): Int = when (calendarDay) {
        Calendar.MONDAY -> 0
        Calendar.TUESDAY -> 1
        Calendar.WEDNESDAY -> 2
        Calendar.THURSDAY -> 3
        Calendar.FRIDAY -> 4
        Calendar.SATURDAY -> 5
        Calendar.SUNDAY -> 6
        else -> 0
    }

    fun formatDaysMask(mask: Int): String {
        val labels = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
        if (mask == 0b1111111) return "Каждый день"
        if (mask == 0b0011111) return "Будни"
        if (mask == 0b1100000) return "Выходные"
        return labels.filterIndexed { index, _ -> (mask and (1 shl index)) != 0 }
            .joinToString(", ")
            .ifBlank { "Дни не выбраны" }
    }

    private fun buildTriggerPendingIntent(
        context: Context,
        alarm: AlarmScheduleEntity
    ): PendingIntent {
        val intent = Intent(context, MorningAlarmReceiver::class.java).apply {
            action = ACTION_MORNING_ALARM
            putExtra(EXTRA_ALARM_ID, alarm.id)
            putExtra(EXTRA_ALARM_LABEL, alarm.label)
            putExtra(EXTRA_FADE_IN_SECONDS, alarm.fadeInSeconds)
            putExtra(EXTRA_AUTO_OPEN_BIBLE, alarm.autoOpenBible)
            putExtra(EXTRA_AUTO_START_MUSIC, alarm.autoStartMusic)
        }
        return PendingIntent.getBroadcast(
            context,
            alarm.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
