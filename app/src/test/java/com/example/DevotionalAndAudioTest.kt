package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AmbientFallbackAudio
import com.example.audio.WorshipAudioApi
import com.example.audio.WorshipAudioController
import com.example.data.seed.DailyDevotionalSeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DevotionalAndAudioTest {

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun all366PromisesAndGoldenVersesAreUniqueAndEdifying() {
        val promises = DailyDevotionalSeed.buildAll366Promises(context)
        val golden = DailyDevotionalSeed.buildAll366GoldenVerses(context)

        assertEquals("Expected 366 daily promises", 366, promises.size)
        assertEquals("Expected 366 golden verses", 366, golden.size)

        assertEquals((1..366).toList(), promises.map { it.dayOfYear })
        assertEquals((1..366).toList(), golden.map { it.dayOfYear })

        val pCoords = promises.map { Triple(it.bookNumber, it.chapter, it.verse) }
        val gCoords = golden.map { Triple(it.bookNumber, it.chapter, it.verse) }
        assertEquals("Promises must have 366 distinct verses", 366, pCoords.toSet().size)
        assertEquals("Golden verses must have 366 distinct verses", 366, gCoords.toSet().size)
        assertTrue("Promises and Golden verses must not share verses", (pCoords.toSet() intersect gCoords.toSet()).isEmpty())

        assertTrue("Every promise needs a real edifying reflection", promises.all { it.reflectionRu.length >= 30 })
        assertTrue("Every golden verse needs a real edifying thought", golden.all { it.themeRu.length >= 30 })
        assertEquals(732, (promises.map { it.reflectionRu } + golden.map { it.themeRu }).toSet().size)
    }

    @Test
    fun psalmReferencesUseSynodalNumbering() {
        val promises = DailyDevotionalSeed.buildAll366Promises(context)
        val golden = DailyDevotionalSeed.buildAll366GoldenVerses(context)
        val allPsalms = (promises.filter { it.bookNumber == 23 }.map { it.referenceRu to it.chapter } +
            golden.filter { it.bookNumber == 23 }.map { it.referenceRu to it.chapter })

        assertTrue("Should include rich selection of Psalms", allPsalms.size >= 80)
        allPsalms.forEach { (ref, chapter) ->
            assertTrue("Expected Synodal Psalm ref '$ref' to match chapter $chapter", ref.startsWith("Псалом $chapter:"))
        }
    }

    @Test
    fun dayShiftWrapsSafelyAndWidgetLookupMatchesFullList() {
        assertEquals(1, DailyDevotionalSeed.shiftDay(366, 1))
        assertEquals(366, DailyDevotionalSeed.shiftDay(1, -1))
        assertEquals(15, DailyDevotionalSeed.shiftDay(15, 366))

        val day120 = DailyDevotionalSeed.buildAll366GoldenVerses(context).first { it.dayOfYear == 120 }
        val widgetDay120 = DailyDevotionalSeed.getGoldenVerseForDay(context, 120)
        assertNotNull(widgetDay120)
        assertEquals(day120.referenceRu, widgetDay120?.referenceRu)
        assertEquals(day120.textRu, widgetDay120?.textRu)
    }

    @Test
    fun offlineFallbackWavAndWorshipPresetsAreValid() {
        val wav = AmbientFallbackAudio.getOrCreateSync(context)
        assertTrue("Offline pad WAV should exist and be non-empty", wav.exists() && wav.length() > 100_000L)
        assertTrue("Curated presets should include RU & UK stations", WorshipAudioApi.curatedPresets.size >= 10)
        assertTrue(WorshipAudioApi.curatedPresets.all { it.url.startsWith("http") })

        WorshipAudioController.setVolume(context, 1.5f)
        assertEquals(1.0f, WorshipAudioController.state.value.volume, 0.001f)
        WorshipAudioController.setVolume(context, -0.5f)
        assertEquals(0.0f, WorshipAudioController.state.value.volume, 0.001f)
        WorshipAudioController.setVolume(context, 0.7f)
    }
}
