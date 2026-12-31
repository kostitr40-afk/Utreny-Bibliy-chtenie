package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.seed.DailyDevotionalSeed
import java.util.Calendar

/**
 * Lightweight, 100% offline home screen widget showing the daily Golden Verse.
 * Uses classic AppWidgetProvider + RemoteViews for universal Android 7.0+ (API 24+) support
 * and zero extra dependency footprint.
 */
class DailyVerseWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, DailyVerseWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                for (id in ids) {
                    updateAppWidget(context, manager, id)
                }
            }
        }

        private fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences("morning_bible_widget_prefs", Context.MODE_PRIVATE)
            val lang = prefs.getString("ui_language", "ru") ?: "ru"
            val isUk = lang.equals("uk", ignoreCase = true)

            val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR).coerceIn(1, 366)
            val shift = if (prefs.getString("devotion_date", "") ==
                com.example.data.calendar.ChristianCalendarHelper.todayKey()
            ) prefs.getInt("golden_offset", 0) else 0
            val entry = DailyDevotionalSeed.shiftDay(dayOfYear, shift)
            val golden = DailyDevotionalSeed.getGoldenVerseForDay(context, entry)

            val title = if (isUk) "Золотий вірш дня" else "Золотой стих дня"
            val hint = if (isUk) "Твій ранок із Біблією • безкоштовно і офлайн" else "Твоё утро с Библией • бесплатно и офлайн"
            val verseText = golden?.textRu?.let { "«$it»" }
                ?: if (isUk) "«Милість Господня оновлюється кожного ранку»" else "«Милость Господа обновляется каждое утро»"
            val refText = golden?.referenceRu ?: "Плач 3:23"

            val views = RemoteViews(context.packageName, R.layout.widget_daily_verse).apply {
                setTextViewText(R.id.widget_title, title)
                setTextViewText(R.id.widget_reference, refText)
                setTextViewText(R.id.widget_verse_text, verseText)
                setTextViewText(R.id.widget_hint, hint)

                val openIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val pending = PendingIntent.getActivity(
                    context,
                    appWidgetId,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                setOnClickPendingIntent(R.id.widget_root, pending)
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
