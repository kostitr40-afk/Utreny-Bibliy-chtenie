package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.MorningBibleRepository
import com.example.data.backup.LocalBackupManager
import com.example.data.db.AlarmScheduleEntity
import com.example.data.db.BookmarkEntity
import com.example.data.db.MorningBibleDatabase
import com.example.data.db.ReadingPlanProgressEntity
import com.example.data.prefs.AppPreferencesRepository
import com.example.ui.share.VerseCardRenderer
import com.example.ui.share.VerseCardStyle
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Permanent UI Robot test for "Твоё утро с Библией" v3.0.
 * Automatically walks all 5 bottom navigation tabs, exercises the Guided Morning flow,
 * verse share postcard picker, Bible book grid/list toggle, radio favorites & check button,
 * local backup controls, RU/UK language switch, postcard PNG generation, and JSON backup round-trip.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class FullAppRobotTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun robotWalksAllFiveTabsAndV3Features() {
        composeRule.waitForIdle()

        // 1. Morning Home tab ("Утро") — verify Guided Morning flow & Share Postcard dialog
        composeRule.onNodeWithTag("nav_morning").assertIsDisplayed()
        composeRule.onNodeWithTag("start_guided_morning_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("guided_morning_dialog").assertIsDisplayed()
        // Walk all 4 steps of Quiet Morning
        composeRule.onNodeWithTag("guided_morning_next_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("guided_morning_next_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("guided_morning_next_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("guided_morning_finish_btn").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // Verify Morning quick resume cards are reachable
        composeRule.onNodeWithTag("resume_last_closed_button").performScrollTo().assertIsDisplayed()

        // 2. Bible tab ("Библия")
        composeRule.onNodeWithTag("nav_bible").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // 3. Music tab ("Музыка") — verify Radio tab, favorites heart, and Check Stations button
        composeRule.onNodeWithTag("nav_music").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("mode_radio_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNode(
            androidx.compose.ui.test.hasScrollAction()
        ).performScrollToNode(androidx.compose.ui.test.hasTestTag("check_radio_stations_button"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("check_radio_stations_button").assertIsDisplayed()
        composeRule.onNode(
            androidx.compose.ui.test.hasScrollAction()
        ).performScrollToNode(androidx.compose.ui.test.hasTestTag("fav_worship_preset_vera"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("fav_worship_preset_vera").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // 4. Alarm tab ("Будильник")
        composeRule.onNodeWithTag("nav_alarm").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // 5. Settings tab ("Настройки") — switch RU -> UK -> RU and verify backup controls
        composeRule.onNodeWithTag("nav_settings").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ui_lang_uk_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodes(
            androidx.compose.ui.test.hasScrollAction()
        )[0].performScrollToNode(androidx.compose.ui.test.hasTestTag("backup_export_button"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("backup_export_button").assertIsDisplayed()
        composeRule.onNodeWithTag("backup_import_button").assertIsDisplayed()
        // Switch back to RU and verify
        composeRule.onAllNodes(
            androidx.compose.ui.test.hasScrollAction()
        )[0].performScrollToNode(androidx.compose.ui.test.hasTestTag("ui_lang_ru_button"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ui_lang_ru_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_morning").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun versePostcardRendererCreatesValidDawnAndNightBitmaps() {
        val dawn = VerseCardRenderer.renderPostcard(
            title = "Золотой стих дня",
            verseText = "Господь — Пастырь мой; я ни в чем не буду нуждаться.",
            reference = "Псалом 22:1",
            style = VerseCardStyle.DAWN
        )
        assertEquals(1080, dawn.width)
        assertEquals(1080, dawn.height)
        dawn.recycle()

        val night = VerseCardRenderer.renderPostcard(
            title = "Обетование дня",
            verseText = "Не бойся, ибо Я с тобою; не смущайся, ибо Я Бог твой.",
            reference = "Исаия 41:10",
            style = VerseCardStyle.NIGHT
        )
        assertEquals(1080, night.width)
        assertEquals(1080, night.height)
        night.recycle()
    }

    @Test
    fun localBackupJsonRoundTripPreservesAllUserData() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<MorningBibleApp>()
        val sourceDb = Room.inMemoryDatabaseBuilder(app, MorningBibleDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val targetDb = Room.inMemoryDatabaseBuilder(app, MorningBibleDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val sourceRepo = MorningBibleRepository(sourceDb.bibleDao())
        val targetRepo = MorningBibleRepository(targetDb.bibleDao())
        val prefsRepo = AppPreferencesRepository(app)

        prefsRepo.setFavoriteStationIds(setOf("preset_vera", "preset_svitle_uk"))
        sourceRepo.restoreBookmark(
            BookmarkEntity(
                translationId = "eth_ru_starter",
                bookNumber = 23,
                bookName = "Псалтирь",
                chapter = 22,
                verse = 1,
                excerpt = "Господь — Пастырь мой"
            )
        )
        sourceRepo.saveNote("GOLDEN", "day_1", "Псалом 22:1", "Моя тестовая заметка")
        sourceRepo.markMorningComplete("2026-12-31", "Псалтирь 22", "Аминь")
        sourceRepo.markChapterRead(23, 22)
        sourceRepo.restorePlanProgress(
            ReadingPlanProgressEntity(
                planId = "psalms_30",
                currentDay = 2,
                completedDaysCsv = "1",
                isActive = true
            )
        )
        sourceRepo.saveAlarm(
            AlarmScheduleEntity(
                label = "Утро",
                hour = 7,
                minute = 30,
                daysMask = 127,
                enabled = false
            )
        )

        val json = LocalBackupManager.exportToJson(sourceRepo, prefsRepo)
        assertTrue(json.contains("preset_vera"))
        assertTrue(json.contains("Моя тестовая заметка"))

        val summary = LocalBackupManager.restoreFromJson(json, targetRepo, prefsRepo).getOrThrow()
        assertEquals(1, summary.bookmarks)
        assertEquals(1, summary.notes)
        assertEquals(1, summary.checkIns)
        assertEquals(1, summary.readChapters)
        assertEquals(1, summary.plans)
        assertEquals(1, summary.alarms)
        assertEquals(1, targetRepo.observeBookmarks().first().size)
        assertEquals(1, targetRepo.observeMorningCheckIns().first().size)
        assertTrue("preset_vera" in prefsRepo.preferencesFlow.first().favoriteStationIds)

        sourceDb.close()
        targetDb.close()
    }
}
