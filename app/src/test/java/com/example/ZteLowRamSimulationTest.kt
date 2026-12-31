package com.example

import android.app.ActivityManager
import android.appwidget.AppWidgetManager
import android.content.ComponentCallbacks2
import android.content.Context
import android.content.Intent
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AmbientFallbackAudio
import com.example.audio.ScriptureTtsManager
import com.example.audio.WorshipAudioController
import com.example.audio.WorshipPlaybackService
import com.example.data.calendar.ChristianCalendarHelper
import com.example.data.db.AlarmScheduleEntity
import com.example.data.db.BibleVerseEntity
import com.example.data.db.MorningBibleDatabase
import com.example.data.prefs.AppPreferences
import com.example.data.prefs.AppPreferencesRepository
import com.example.data.seed.BundledBibleLoader
import com.example.data.seed.DailyDevotionalSeed
import com.example.data.seed.SeedScriptureData
import com.example.widget.DailyVerseWidgetProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.util.Calendar

/**
 * Simulates a budget ~1 GB RAM ZTE phone (Android 7.0 / API 24, 320x480 mdpi,
 * OS already occupying ~750-800 MB RAM, lowRamDevice = true, 64 MB heap class).
 * Measures real incremental JVM memory footprint across cold seeding, fade-in 5s,
 * audio service, TTS, ambient WAV, widget, and trim-memory pressure.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [24], qualifiers = "w320dp-h480dp-port-mdpi")
class ZteLowRamSimulationTest {

    private lateinit var context: Context
    private lateinit var app: MorningBibleApp
    private lateinit var db: MorningBibleDatabase

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        app = context as MorningBibleApp
        runBlocking {
            app.appScope.coroutineContext[Job]?.children?.forEach { it.join() }
        }
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        Shadows.shadowOf(am).setIsLowRamDevice(true)
        context.getSharedPreferences("morning_bible_seed_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("morning_bible_widget_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        db = Room.inMemoryDatabaseBuilder(context, MorningBibleDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun usedHeapMb(): Double {
        val rt = Runtime.getRuntime()
        return (rt.totalMemory() - rt.freeMemory()) / (1024.0 * 1024.0)
    }

    @Test
    fun fullAppStackRunsCleanlyUnder1GbLowRamZteProfile() = runBlocking {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        assertTrue("Expected low-RAM device simulation", am.isLowRamDevice)

        System.gc()
        Thread.sleep(60)
        val baselineMb = usedHeapMb()

        // 1) Verify new default smooth fade-in is 5s and editable via AppPreferencesRepository
        assertEquals(5, AppPreferences().fadeInSeconds)
        val sampleAlarm = AlarmScheduleEntity(label = "Утро", hour = 6, minute = 30, daysMask = 127)
        assertEquals(5, sampleAlarm.fadeInSeconds)

        val prefsRepo = AppPreferencesRepository(context)
        prefsRepo.setFadeInSeconds(20)
        assertEquals(20, prefsRepo.preferencesFlow.first().fadeInSeconds)
        prefsRepo.setFadeInSeconds(5)
        assertEquals(5, prefsRepo.preferencesFlow.first().fadeInSeconds)

        // 2) Full cold offline seeding of RU + UK Bibles + 366 promises + 366 golden verses + starter 5s alarm
        val startMs = System.currentTimeMillis()
        db.ensureSeeded(context)
        val seedMs = System.currentTimeMillis() - startMs
        val afterSeedMb = usedHeapMb()

        val dao = db.bibleDao()
        val ruCount = dao.getVerseCount(SeedScriptureData.RU_TRANSLATION_ID)
        val ukCount = dao.getVerseCount(BundledBibleLoader.UK_TRANSLATION_ID)
        assertTrue("Expected full RU Bible >= 35000, got $ruCount", ruCount >= 35_000)
        assertTrue("Expected full UK Bible >= 30000, got $ukCount", ukCount >= 30_000)
        assertEquals(366, dao.getPromiseCount())
        assertEquals(366, dao.getGoldenVerseCount())

        val seededAlarms = dao.getAlarmCount()
        assertTrue(seededAlarms >= 1)
        val defaultAlarm = dao.observeAlarms().first().first()
        assertEquals("Starter morning alarm must default to 5s fade-in", 5, defaultAlarm.fadeInSeconds)

        // 3) Check offline ambient WAV size stays tiny (< 1 MB) for low-RAM devices
        val wavFile = AmbientFallbackAudio.getOrCreateSync(context)
        assertTrue(wavFile.exists() && wavFile.length() in 10_000L..1_000_000L)

        // 4) Simulate heavy Android 7.0 OS memory pressure (OS loaded ~780MB of 1GB)
        app.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL)
        app.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_COMPLETE)
        app.onLowMemory()

        // 5) Exercise WorshipPlaybackService with 5s fade-in + trim pressure + stop
        val svcController = Robolectric.buildService(WorshipPlaybackService::class.java).create()
        val service = svcController.get()
        service.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL)
        service.onLowMemory()
        service.onStartCommand(
            Intent(context, WorshipPlaybackService::class.java).apply {
                action = WorshipPlaybackService.ACTION_SET_VOLUME
                putExtra(WorshipPlaybackService.EXTRA_VOLUME, 0.5f)
            },
            0, 1
        )
        service.onStartCommand(
            Intent(context, WorshipPlaybackService::class.java).apply {
                action = WorshipPlaybackService.ACTION_PLAY
                putExtra(WorshipPlaybackService.EXTRA_URI, wavFile.toURI().toString())
                putExtra(WorshipPlaybackService.EXTRA_TITLE, "Тихий фон")
                putExtra(WorshipPlaybackService.EXTRA_FADE_IN_SEC, 5)
            },
            0, 2
        )
        service.onStartCommand(
            Intent(context, WorshipPlaybackService::class.java).apply {
                action = WorshipPlaybackService.ACTION_STOP
            },
            0, 3
        )
        assertFalse(WorshipAudioController.state.value.isPlaying)
        svcController.destroy()

        // 6) Exercise TTS queueing, clamping, stop & release
        val tts = ScriptureTtsManager(context)
        tts.speakSingle("Господь — Пастырь мой", "Обетование дня", "ru")
        tts.readChapter(
            listOf(BibleVerseEntity(translationId = SeedScriptureData.RU_TRANSLATION_ID, bookNumber = 23, chapter = 22, verse = 1, text = "Господь — Пастырь мой")),
            1,
            "ru"
        )
        tts.stop()
        tts.release()
        assertFalse(tts.state.value.isSpeaking)

        // 7) Exercise DailyVerseWidgetProvider on 320x480 mdpi ZTE screen
        context.getSharedPreferences("morning_bible_widget_prefs", Context.MODE_PRIVATE).edit()
            .putString("ui_language", "ru")
            .putString("devotion_date", ChristianCalendarHelper.todayKey())
            .putInt("golden_offset", 3)
            .commit()
        val wm = AppWidgetManager.getInstance(context)
        val widgetId = Shadows.shadowOf(wm).createWidget(
            DailyVerseWidgetProvider::class.java,
            R.layout.widget_daily_verse
        )
        DailyVerseWidgetProvider().onUpdate(context, wm, intArrayOf(widgetId))
        val views = Shadows.shadowOf(wm).getViewFor(widgetId)
        val refView = views.findViewById<android.widget.TextView>(R.id.widget_reference)
        assertNotNull(refView)
        assertTrue(refView.text.isNotBlank())

        // 8) Verify enlarged launcher icon drawable resolves cleanly at mdpi
        assertNotNull(context.getDrawable(R.mipmap.ic_launcher))
        assertNotNull(context.getDrawable(R.drawable.ic_launcher_foreground))

        // Measure post-GC retained heap delta
        System.gc()
        Thread.sleep(60)
        val retainedDeltaMb = (usedHeapMb() - baselineMb).coerceAtLeast(0.0)
        val seedPeakDeltaMb = (afterSeedMb - baselineMb).coerceAtLeast(0.0)

        println(
            "ZTE_1GB_REPORT: ru=$ruCount uk=$ukCount promises=366 golden=366 " +
                "seedMs=${seedMs}ms wavKB=${wavFile.length() / 1024} " +
                "seedDeltaMB=${"%.1f".format(seedPeakDeltaMb)} retainedMB=${"%.1f".format(retainedDeltaMb)}"
        )

        // Must stay comfortably inside a 1GB budget device's available foreground app heap
        assertTrue(
            "Retained heap delta too high for 1GB ZTE: ${"%.1f".format(retainedDeltaMb)} MB",
            retainedDeltaMb < 48.0
        )

        val shifted = DailyDevotionalSeed.shiftDay(Calendar.getInstance().get(Calendar.DAY_OF_YEAR).coerceIn(1, 366), 3)
        assertNotNull(DailyDevotionalSeed.getGoldenVerseForDay(context, shifted))
    }
}
