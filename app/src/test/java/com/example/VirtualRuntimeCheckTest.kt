package com.example

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.ScriptureTtsManager
import com.example.audio.WorshipAudioController
import com.example.audio.WorshipPlaybackService
import com.example.data.db.BibleVerseEntity
import com.example.data.db.BookmarkEntity
import com.example.data.db.DailyPromiseEntity
import com.example.data.db.MorningBibleDatabase
import com.example.data.db.PersonalNoteEntity
import com.example.data.seed.BundledBibleLoader
import com.example.data.seed.DailyDevotionalSeed
import com.example.data.seed.SeedScriptureData
import com.example.widget.DailyVerseWidgetProvider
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
import org.robolectric.annotation.Config

/**
 * Virtual JVM runtime verification targeting Android 7.0 (API 24):
 * exercises Room database seeding & in-place v18->v19 upgrade preserving user data,
 * TTS queueing/stop safety, WorshipPlaybackService intent handling, and the daily widget.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [24])
class VirtualRuntimeCheckTest {

    private lateinit var context: Context
    private lateinit var db: MorningBibleDatabase

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        // Wait for MorningBibleApp's background startup coroutine to finish completely so it cannot race with our simulated v18 state
        val app = context as MorningBibleApp
        runBlocking {
            app.appScope.coroutineContext[kotlinx.coroutines.Job]?.children?.forEach { it.join() }
        }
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

    @Test
    fun inPlaceUpgradeFromV18Rewrites366EntriesWithoutLosingUserData() = runBlocking {
        val dao = db.bibleDao()
        val seedPrefs = context.getSharedPreferences("morning_bible_seed_prefs", Context.MODE_PRIVATE)

        // Simulate an existing v1.8.0 install (seed ver 18) with old repeating promise + user bookmark & note
        seedPrefs.edit().putInt("devotional_seed_ver", 18).commit()
        dao.insertPromises(
            (1..366).map { day ->
                DailyPromiseEntity(day, 23, 22, 1, "Псалом 22:1", "Ps 23:1", "Старый текст", "Old", "Старый", "Old")
            }
        )
        dao.insertBookmark(
            BookmarkEntity(
                translationId = SeedScriptureData.RU_TRANSLATION_ID,
                bookNumber = 23,
                bookName = "Псалтирь",
                chapter = 22,
                verse = 1,
                excerpt = "Господь — Пастырь мой",
                createdAt = 123456L
            )
        )
        dao.upsertNote(
            PersonalNoteEntity(
                targetType = "PROMISE",
                targetKey = "day_1",
                reference = "Плач Иеремии 3:23",
                noteText = "Моя личная заметка",
                updatedAt = 123456L
            )
        )

        // Run real seed/upgrade check
        db.ensureSeeded(context)

        // Verify all 366 promises and 366 golden verses are now unique & updated to seed ver 19
        assertEquals(19, seedPrefs.getInt("devotional_seed_ver", 0))
        assertEquals(366, dao.getPromiseCount())
        assertEquals(366, dao.getGoldenVerseCount())

        val day1Promise = dao.observePromiseForDay(1).first()
        val day200Promise = dao.observePromiseForDay(200).first()
        assertNotNull(day1Promise)
        assertNotNull(day200Promise)
        assertTrue(day1Promise!!.referenceRu != "Псалом 22:1" || day1Promise.textRu != "Старый текст")
        assertTrue(day1Promise.reflectionRu != day200Promise!!.reflectionRu)

        // User's bookmark and note MUST remain untouched
        val bookmarks = dao.observeBookmarks().first()
        assertEquals(1, bookmarks.size)
        assertEquals("Господь — Пастырь мой", bookmarks.first().excerpt)
        val note = dao.observeNote("PROMISE", "day_1").first()
        assertEquals("Моя личная заметка", note?.noteText)

        // Full Bibles seeded
        assertTrue("Expected full Russian Bible verses", dao.getVerseCount(SeedScriptureData.RU_TRANSLATION_ID) >= 35_000)
        assertTrue("Expected full Ukrainian Bible verses", dao.getVerseCount(BundledBibleLoader.UK_TRANSLATION_ID) >= 30_000)
    }

    @Test
    fun ttsManagerHandlesEarlyReadAndStopSafelyOnApi24() {
        val tts = ScriptureTtsManager(context)
        val sampleVerses = listOf(
            BibleVerseEntity(translationId = SeedScriptureData.RU_TRANSLATION_ID, bookNumber = 23, chapter = 22, verse = 1, text = "Господь — Пастырь мой; я ни в чём не буду нуждаться."),
            BibleVerseEntity(translationId = SeedScriptureData.RU_TRANSLATION_ID, bookNumber = 23, chapter = 22, verse = 2, text = "Он покоит меня на злачных пажитях.")
        )

        // Trigger read before async TTS engine finishes binding — must NOT crash and should set status cleanly
        tts.speakSingle("Мир оставляю вам", "Обетование дня", "ru")
        assertFalse(tts.state.value.isSpeaking)

        tts.readChapter(sampleVerses, 1, "ru")
        tts.setSpeechRate(0.95f)
        assertEquals(0.95f, tts.state.value.speechRate, 0.001f)
        tts.setSpeechRate(5.0f) // must clamp safely
        assertEquals(1.5f, tts.state.value.speechRate, 0.001f)

        tts.skipNextVerse()
        tts.skipPrevVerse()
        tts.stop()
        assertFalse(tts.state.value.isSpeaking)
        assertFalse(WorshipAudioController.state.value.isDucked)
        tts.release()
    }

    @Test
    fun worshipServiceHandlesOfflineActionsAndSleepTimerOnApi24() {
        val controller = Robolectric.buildService(WorshipPlaybackService::class.java).create()
        val service = controller.get()

        val volIntent = Intent(context, WorshipPlaybackService::class.java).apply {
            action = WorshipPlaybackService.ACTION_SET_VOLUME
            putExtra(WorshipPlaybackService.EXTRA_VOLUME, 0.45f)
        }
        service.onStartCommand(volIntent, 0, 1)
        assertEquals(0.45f, WorshipAudioController.state.value.volume, 0.01f)

        val duckIntent = Intent(context, WorshipPlaybackService::class.java).apply {
            action = WorshipPlaybackService.ACTION_SET_DUCKING
            putExtra(WorshipPlaybackService.EXTRA_DUCKED, true)
        }
        service.onStartCommand(duckIntent, 0, 2)

        val timerIntent = Intent(context, WorshipPlaybackService::class.java).apply {
            action = WorshipPlaybackService.ACTION_SET_SLEEP_TIMER
            putExtra(WorshipPlaybackService.EXTRA_SLEEP_MIN, 5)
        }
        service.onStartCommand(timerIntent, 0, 3)
        assertEquals(300, WorshipAudioController.state.value.sleepTimerRemainingSec)

        val stopIntent = Intent(context, WorshipPlaybackService::class.java).apply {
            action = WorshipPlaybackService.ACTION_STOP
        }
        service.onStartCommand(stopIntent, 0, 4)
        assertFalse(WorshipAudioController.state.value.isPlaying)
        assertEquals(0, WorshipAudioController.state.value.sleepTimerRemainingSec)

        controller.destroy()
    }

    @Test
    fun dailyWidgetUpdatesSafelyWithShiftedDayOnApi24() {
        val widgetPrefs = context.getSharedPreferences("morning_bible_widget_prefs", Context.MODE_PRIVATE)
        widgetPrefs.edit()
            .putString("ui_language", "ru")
            .putString("devotion_date", com.example.data.calendar.ChristianCalendarHelper.todayKey())
            .putInt("golden_offset", 12)
            .commit()

        val provider = DailyVerseWidgetProvider()
        val manager = AppWidgetManager.getInstance(context)
        val widgetId = org.robolectric.Shadows.shadowOf(manager).createWidget(
            DailyVerseWidgetProvider::class.java,
            R.layout.widget_daily_verse
        )
        provider.onUpdate(context, manager, intArrayOf(widgetId))
        val views = org.robolectric.Shadows.shadowOf(manager).getViewFor(widgetId)
        val refView = views.findViewById<android.widget.TextView>(R.id.widget_reference)
        assertTrue("Widget reference should be non-blank", refView.text.isNotBlank())

        val day = DailyDevotionalSeed.shiftDay(
            java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR).coerceIn(1, 366),
            12
        )
        val entry = DailyDevotionalSeed.getGoldenVerseForDay(context, day)
        assertNotNull(entry)
        assertTrue(entry!!.textRu.isNotBlank())
    }
}
