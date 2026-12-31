package com.example

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.alarm.AlarmScheduler
import com.example.ui.MorningBibleRoot
import com.example.ui.MorningBibleViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MorningBibleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureLockscreenFlagsIfAlarm(intent)
        handleMorningIntent(intent)

        setContent {
            MorningBibleRoot(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        configureLockscreenFlagsIfAlarm(intent)
        handleMorningIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshToday()
    }

    override fun onPause() {
        super.onPause()
        // Persist reading position whenever app is minimized or closed
        viewModel.persistCurrentClosedPosition()
    }

    private fun configureLockscreenFlagsIfAlarm(intent: Intent?) {
        if (intent?.getBooleanExtra(AlarmScheduler.EXTRA_MORNING_ALARM_TRIGGERED, false) == true) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                setShowWhenLocked(true)
                setTurnScreenOn(true)
            } else {
                @Suppress("DEPRECATION")
                window.addFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                )
            }
        }
    }

    private fun handleMorningIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(AlarmScheduler.EXTRA_MORNING_ALARM_TRIGGERED, false) == true) {
            val label = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_LABEL)
                ?: getString(R.string.alarm_notification_title)
            val autoBible = intent.getBooleanExtra(AlarmScheduler.EXTRA_AUTO_OPEN_BIBLE, true)
            viewModel.triggerMorningWakeupOverlay(label, autoBible)
            getSystemService(android.app.NotificationManager::class.java)
                .cancel(com.example.alarm.MorningAlarmReceiver.ALARM_NOTIFICATION_ID)
        }
    }
}
