package com.example.alarm

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri

data class SystemReadinessStatus(
    val exactAlarmAllowed: Boolean,
    val fullScreenAllowed: Boolean,
    val notificationsEnabled: Boolean,
    val batteryUnrestricted: Boolean,
    val isOnePlusOrOxygenOs: Boolean
)

object OxygenOsHelper {

    fun checkReadiness(context: Context): SystemReadinessStatus {
        val pm = context.getSystemService(PowerManager::class.java)
        val nm = context.getSystemService(NotificationManager::class.java)
        val batteryUnrestricted = pm.isIgnoringBatteryOptimizations(context.packageName)
        val notificationsEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
        val exactAllowed = AlarmScheduler.canScheduleExactAlarms(context)
        val fullScreenAllowed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            nm.canUseFullScreenIntent()
        } else {
            true
        }
        val manufacturer = Build.MANUFACTURER.lowercase()
        val isOnePlus = manufacturer.contains("oneplus") || manufacturer.contains("oppo")

        return SystemReadinessStatus(
            exactAlarmAllowed = exactAllowed,
            fullScreenAllowed = fullScreenAllowed,
            notificationsEnabled = notificationsEnabled,
            batteryUnrestricted = batteryUnrestricted,
            isOnePlusOrOxygenOs = isOnePlus
        )
    }

    fun openExactAlarmSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = "package:${context.packageName}".toUri()
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            launchSafe(context, intent)
        } else {
            openAppDetails(context)
        }
    }

    fun openFullScreenIntentSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val intent = Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT).apply {
                data = "package:${context.packageName}".toUri()
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            launchSafe(context, intent)
        } else {
            openAppDetails(context)
        }
    }

    fun openBatteryOptimizationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (!launchSafe(context, intent)) {
            openAppDetails(context)
        }
    }

    fun openAppDetails(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        launchSafe(context, intent)
    }

    private fun launchSafe(context: Context, intent: Intent): Boolean {
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
