package com.example.data.backup

import com.example.data.MorningBibleRepository
import com.example.data.db.AlarmScheduleEntity
import com.example.data.db.BookmarkEntity
import com.example.data.db.MorningCheckInEntity
import com.example.data.db.PersonalNoteEntity
import com.example.data.db.ReadChapterEntity
import com.example.data.db.ReadingPlanProgressEntity
import com.example.data.prefs.AccentColorPreset
import com.example.data.prefs.AppPreferencesRepository
import com.example.data.prefs.BibleFontStyle
import com.example.data.prefs.BibleReadingMode
import com.example.data.prefs.ThemeMode
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

data class BackupSummary(
    val bookmarks: Int,
    val notes: Int,
    val checkIns: Int,
    val readChapters: Int,
    val plans: Int,
    val alarms: Int
)

/**
 * Pure local JSON backup/restore for all user-authored records (bookmarks, notes, morning streak,
 * reading progress, reading plans, alarms, favorite radio stations, and appearance preferences).
 * Zero cloud accounts, zero network, zero broad storage permissions (uses SAF CreateDocument/OpenDocument).
 */
object LocalBackupManager {

    private const val BACKUP_FORMAT_VERSION = 1

    suspend fun exportToJson(
        repo: MorningBibleRepository,
        prefsRepo: AppPreferencesRepository
    ): String {
        val prefs = prefsRepo.preferencesFlow.first()
        val bookmarks = repo.observeBookmarks().first()
        val notes = repo.observeAllNotes().first()
        val checkIns = repo.observeMorningCheckIns().first()
        val readChapters = repo.observeAllReadChapters().first()
        val plans = repo.observeAllPlanProgress().first()
        val alarms = repo.observeAlarms().first()

        val root = JSONObject()
        root.put("formatVersion", BACKUP_FORMAT_VERSION)
        root.put("exportedAt", System.currentTimeMillis())

        val prefsObj = JSONObject().apply {
            put("uiLanguage", prefs.uiLanguage)
            put("themeMode", prefs.themeMode.name)
            put("accentColorPreset", prefs.accentColorPreset.name)
            put("neonIntensity", prefs.neonIntensity.toDouble())
            put("readingNeonDimmer", prefs.readingNeonDimmer.toDouble())
            put("bibleFontStyle", prefs.bibleFontStyle.name)
            put("bibleFontSizeSp", prefs.bibleFontSizeSp.toDouble())
            put("bibleReadingMode", prefs.bibleReadingMode.name)
            put("biblePickerGridMode", prefs.biblePickerGridMode)
            put("morningPrayerText", prefs.morningPrayerText)
            put("savedStreamUrl", prefs.savedStreamUrl)
            put("savedStreamTitle", prefs.savedStreamTitle)
            put("favoriteStationIds", JSONArray(prefs.favoriteStationIds.toList()))
        }
        root.put("preferences", prefsObj)

        val bookmarksArr = JSONArray()
        bookmarks.forEach { b ->
            bookmarksArr.put(
                JSONObject().apply {
                    put("translationId", b.translationId)
                    put("bookNumber", b.bookNumber)
                    put("bookName", b.bookName)
                    put("chapter", b.chapter)
                    put("verse", b.verse)
                    put("excerpt", b.excerpt)
                    put("createdAt", b.createdAt)
                }
            )
        }
        root.put("bookmarks", bookmarksArr)

        val notesArr = JSONArray()
        notes.forEach { n ->
            notesArr.put(
                JSONObject().apply {
                    put("targetType", n.targetType)
                    put("targetKey", n.targetKey)
                    put("reference", n.reference)
                    put("noteText", n.noteText)
                    put("updatedAt", n.updatedAt)
                }
            )
        }
        root.put("notes", notesArr)

        val checkInsArr = JSONArray()
        checkIns.forEach { c ->
            checkInsArr.put(
                JSONObject().apply {
                    put("dateKey", c.dateKey)
                    put("completedAt", c.completedAt)
                    put("readReference", c.readReference)
                    put("note", c.note)
                }
            )
        }
        root.put("morningCheckIns", checkInsArr)

        val chaptersArr = JSONArray()
        readChapters.forEach { ch ->
            chaptersArr.put(
                JSONObject().apply {
                    put("bookNumber", ch.bookNumber)
                    put("chapter", ch.chapter)
                    put("readAt", ch.readAt)
                }
            )
        }
        root.put("readChapters", chaptersArr)

        val plansArr = JSONArray()
        plans.forEach { p ->
            plansArr.put(
                JSONObject().apply {
                    put("planId", p.planId)
                    put("currentDay", p.currentDay)
                    put("completedDaysCsv", p.completedDaysCsv)
                    put("startedAt", p.startedAt)
                    put("isActive", p.isActive)
                }
            )
        }
        root.put("readingPlans", plansArr)

        val alarmsArr = JSONArray()
        alarms.forEach { a ->
            alarmsArr.put(
                JSONObject().apply {
                    put("label", a.label)
                    put("hour", a.hour)
                    put("minute", a.minute)
                    put("daysMask", a.daysMask)
                    put("enabled", a.enabled)
                    put("fadeInSeconds", a.fadeInSeconds)
                    put("autoOpenBible", a.autoOpenBible)
                    put("autoStartMusic", a.autoStartMusic)
                }
            )
        }
        root.put("alarms", alarmsArr)

        return root.toString(2)
    }

    suspend fun restoreFromJson(
        json: String,
        repo: MorningBibleRepository,
        prefsRepo: AppPreferencesRepository
    ): Result<BackupSummary> = runCatching {
        val root = JSONObject(json)
        val ver = root.optInt("formatVersion", 0)
        require(ver >= 1) { "Неизвестный формат файла резервной копии" }

        root.optJSONObject("preferences")?.let { p ->
            if (p.has("uiLanguage")) prefsRepo.setUiLanguage(p.optString("uiLanguage", "ru"))
            p.optString("themeMode", "").takeIf { it.isNotEmpty() }?.let { raw ->
                runCatching { ThemeMode.valueOf(raw) }.getOrNull()?.let { prefsRepo.setThemeMode(it) }
            }
            p.optString("accentColorPreset", "").takeIf { it.isNotEmpty() }?.let { raw ->
                runCatching { AccentColorPreset.valueOf(raw) }.getOrNull()?.let { prefsRepo.setAccentColorPreset(it) }
            }
            if (p.has("neonIntensity")) prefsRepo.setNeonIntensity(p.optDouble("neonIntensity", 0.78).toFloat())
            if (p.has("readingNeonDimmer")) prefsRepo.setReadingNeonDimmer(p.optDouble("readingNeonDimmer", 0.35).toFloat())
            p.optString("bibleFontStyle", "").takeIf { it.isNotEmpty() }?.let { raw ->
                runCatching { BibleFontStyle.valueOf(raw) }.getOrNull()?.let { prefsRepo.setBibleFontStyle(it) }
            }
            if (p.has("bibleFontSizeSp")) prefsRepo.setBibleFontSize(p.optDouble("bibleFontSizeSp", 16.0).toFloat())
            p.optString("bibleReadingMode", "").takeIf { it.isNotEmpty() }?.let { raw ->
                runCatching { BibleReadingMode.valueOf(raw) }.getOrNull()?.let { prefsRepo.setBibleReadingMode(it) }
            }
            if (p.has("biblePickerGridMode")) prefsRepo.setBiblePickerGridMode(p.optBoolean("biblePickerGridMode", true))
            if (p.has("morningPrayerText")) prefsRepo.setMorningPrayerText(p.optString("morningPrayerText"))
            val streamUrl = p.optString("savedStreamUrl", "")
            val streamTitle = p.optString("savedStreamTitle", "")
            if (streamUrl.isNotBlank()) prefsRepo.setSavedStream(streamUrl, streamTitle)
            p.optJSONArray("favoriteStationIds")?.let { arr ->
                val ids = mutableSetOf<String>()
                for (i in 0 until arr.length()) {
                    val s = arr.optString(i, "").trim()
                    if (s.isNotEmpty()) ids.add(s)
                }
                prefsRepo.setFavoriteStationIds(ids)
            }
        }

        var bCount = 0
        root.optJSONArray("bookmarks")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                repo.restoreBookmark(
                    BookmarkEntity(
                        translationId = o.optString("translationId", "eth_ru_starter"),
                        bookNumber = o.optInt("bookNumber", 1),
                        bookName = o.optString("bookName", ""),
                        chapter = o.optInt("chapter", 1),
                        verse = o.optInt("verse", 1),
                        excerpt = o.optString("excerpt", ""),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis())
                    )
                )
                bCount++
            }
        }

        var nCount = 0
        root.optJSONArray("notes")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                repo.saveNote(
                    targetType = o.optString("targetType", "VERSE"),
                    targetKey = o.optString("targetKey", ""),
                    reference = o.optString("reference", ""),
                    text = o.optString("noteText", "")
                )
                nCount++
            }
        }

        var cCount = 0
        root.optJSONArray("morningCheckIns")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val key = o.optString("dateKey", "")
                if (key.isNotBlank()) {
                    repo.markMorningComplete(
                        dateKey = key,
                        readReference = o.optString("readReference", ""),
                        note = o.optString("note", "")
                    )
                    cCount++
                }
            }
        }

        var chCount = 0
        root.optJSONArray("readChapters")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                repo.markChapterRead(o.optInt("bookNumber", 1), o.optInt("chapter", 1))
                chCount++
            }
        }

        var pCount = 0
        root.optJSONArray("readingPlans")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val planId = o.optString("planId", "")
                if (planId.isNotBlank()) {
                    repo.restorePlanProgress(
                        ReadingPlanProgressEntity(
                            planId = planId,
                            currentDay = o.optInt("currentDay", 1),
                            completedDaysCsv = o.optString("completedDaysCsv", ""),
                            startedAt = o.optLong("startedAt", System.currentTimeMillis()),
                            isActive = o.optBoolean("isActive", false)
                        )
                    )
                    pCount++
                }
            }
        }

        var aCount = 0
        root.optJSONArray("alarms")?.let { arr ->
            val existing = repo.observeAlarms().first()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val hour = o.optInt("hour", 7)
                val minute = o.optInt("minute", 0)
                val daysMask = o.optInt("daysMask", 127)
                val duplicate = existing.any { it.hour == hour && it.minute == minute && it.daysMask == daysMask }
                if (!duplicate) {
                    repo.saveAlarm(
                        AlarmScheduleEntity(
                            label = o.optString("label", "Утренняя молитва"),
                            hour = hour,
                            minute = minute,
                            daysMask = daysMask,
                            enabled = o.optBoolean("enabled", false),
                            fadeInSeconds = o.optInt("fadeInSeconds", 5),
                            autoOpenBible = o.optBoolean("autoOpenBible", true),
                            autoStartMusic = o.optBoolean("autoStartMusic", true)
                        )
                    )
                    aCount++
                }
            }
        }

        BackupSummary(
            bookmarks = bCount,
            notes = nCount,
            checkIns = cCount,
            readChapters = chCount,
            plans = pCount,
            alarms = aCount
        )
    }
}
