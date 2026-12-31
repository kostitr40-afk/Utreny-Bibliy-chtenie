package com.example.data

import com.example.data.db.AlarmScheduleEntity
import com.example.data.db.BibleBookEntity
import com.example.data.db.BibleDao
import com.example.data.db.BibleTranslationEntity
import com.example.data.db.BibleVerseEntity
import com.example.data.db.BookmarkEntity
import com.example.data.db.DailyPromiseEntity
import com.example.data.db.GoldenVerseEntity
import com.example.data.db.PersonalNoteEntity
import com.example.data.db.ReadingHistoryEntity
import com.example.data.db.VerseSearchResult
import kotlinx.coroutines.flow.Flow

class MorningBibleRepository(private val dao: BibleDao) {

    fun observeTranslations(): Flow<List<BibleTranslationEntity>> = dao.observeTranslations()
    fun observeActiveTranslation(): Flow<BibleTranslationEntity?> = dao.observeActiveTranslation()
    fun observeBooks(translationId: String): Flow<List<BibleBookEntity>> = dao.observeBooks(translationId)
    fun observeChapterVerses(translationId: String, bookNumber: Int, chapter: Int): Flow<List<BibleVerseEntity>> =
        dao.observeChapterVerses(translationId, bookNumber, chapter)
    fun observeAvailableChapters(translationId: String, bookNumber: Int): Flow<List<Int>> =
        dao.observeAvailableChapters(translationId, bookNumber)
    fun observeLoadedMaxChapters(translationId: String): Flow<List<com.example.data.db.BookLoadedChapterInfo>> =
        dao.observeLoadedMaxChapters(translationId)

    fun observeBookmarks(): Flow<List<BookmarkEntity>> = dao.observeBookmarks()
    fun observeHistory(): Flow<List<ReadingHistoryEntity>> = dao.observeHistory()
    fun observePromiseForDay(dayOfYear: Int): Flow<DailyPromiseEntity?> = dao.observePromiseForDay(dayOfYear)
    fun observeGoldenVerseForDay(dayOfYear: Int): Flow<GoldenVerseEntity?> = dao.observeGoldenVerseForDay(dayOfYear)
    fun observeNote(targetType: String, targetKey: String): Flow<PersonalNoteEntity?> = dao.observeNote(targetType, targetKey)
    fun observeAllNotes(): Flow<List<PersonalNoteEntity>> = dao.observeAllNotes()
    fun observeAlarms(): Flow<List<AlarmScheduleEntity>> = dao.observeAlarms()

    suspend fun setActiveTranslation(id: String) = dao.setActiveTranslation(id)

    suspend fun deleteTranslation(id: String) {
        dao.deleteVersesForTranslation(id)
        dao.deleteBooksForTranslation(id)
        dao.deleteTranslation(id)
    }

    suspend fun searchVerses(translationId: String, query: String): List<VerseSearchResult> {
        val cleaned = query.trim()
        if (cleaned.length < 2) return emptyList()
        val ftsToken = cleaned.split(Regex("\\s+"))
            .filter { it.length >= 2 }
            .joinToString(" ") { token ->
                val safe = token.replace("\"", "").replace("*", "")
                "\"$safe*\""
            }
        val ftsResults = if (ftsToken.isNotBlank()) {
            runCatching { dao.searchVersesFts(translationId, ftsToken) }.getOrDefault(emptyList())
        } else {
            emptyList()
        }
        return ftsResults.ifEmpty { dao.searchVersesLike(translationId, cleaned) }
    }

    suspend fun toggleBookmark(
        translationId: String,
        bookNumber: Int,
        bookName: String,
        chapter: Int,
        verse: Int,
        excerpt: String,
        currentlyBookmarked: Boolean
    ) {
        if (currentlyBookmarked) {
            dao.deleteBookmark(translationId, bookNumber, chapter, verse)
        } else {
            dao.insertBookmark(
                BookmarkEntity(
                    translationId = translationId,
                    bookNumber = bookNumber,
                    bookName = bookName,
                    chapter = chapter,
                    verse = verse,
                    excerpt = excerpt.take(180)
                )
            )
        }
    }

    suspend fun deleteBookmarkById(id: Int) = dao.deleteBookmarkById(id)

    suspend fun addHistoryEntry(
        translationId: String,
        bookNumber: Int,
        bookName: String,
        chapter: Int,
        verse: Int,
        scrollIndex: Int = 0
    ) {
        dao.insertHistory(
            ReadingHistoryEntity(
                translationId = translationId,
                bookNumber = bookNumber,
                bookName = bookName,
                chapter = chapter,
                verse = verse,
                scrollIndex = scrollIndex
            )
        )
    }

    suspend fun clearHistory() = dao.clearHistory()

    suspend fun saveNote(targetType: String, targetKey: String, reference: String, text: String) {
        if (text.isBlank()) {
            dao.deleteNote(targetType, targetKey)
        } else {
            dao.upsertNote(
                PersonalNoteEntity(
                    targetType = targetType,
                    targetKey = targetKey,
                    reference = reference,
                    noteText = text.trim(),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun saveAlarm(alarm: AlarmScheduleEntity): Int = dao.insertAlarm(alarm).toInt()
    suspend fun updateAlarm(alarm: AlarmScheduleEntity) = dao.updateAlarm(alarm)
    suspend fun deleteAlarmById(id: Int) = dao.deleteAlarmById(id)

    fun observeMorningCheckIns(): Flow<List<com.example.data.db.MorningCheckInEntity>> =
        dao.observeMorningCheckIns()

    suspend fun markMorningComplete(dateKey: String, readReference: String, note: String = "") {
        dao.upsertMorningCheckIn(
            com.example.data.db.MorningCheckInEntity(
                dateKey = dateKey,
                completedAt = System.currentTimeMillis(),
                readReference = readReference,
                note = note
            )
        )
    }

    suspend fun unmarkMorningComplete(dateKey: String) {
        dao.deleteMorningCheckIn(dateKey)
    }

    // Per-Chapter Reading Progress
    fun observeAllReadChapters(): Flow<List<com.example.data.db.ReadChapterEntity>> =
        dao.observeAllReadChapters()

    fun observeReadCountsByBook(): Flow<List<com.example.data.db.BookReadCount>> =
        dao.observeReadCountsByBook()

    suspend fun toggleChapterRead(bookNumber: Int, chapter: Int, isCurrentlyRead: Boolean) {
        if (isCurrentlyRead) {
            dao.unmarkChapterRead(bookNumber, chapter)
        } else {
            dao.markChapterRead(com.example.data.db.ReadChapterEntity(bookNumber, chapter))
        }
    }

    suspend fun markChapterRead(bookNumber: Int, chapter: Int) {
        dao.markChapterRead(com.example.data.db.ReadChapterEntity(bookNumber, chapter))
    }

    // Daily Bible Reading Plans
    fun observeAllPlanProgress(): Flow<List<com.example.data.db.ReadingPlanProgressEntity>> =
        dao.observeAllPlanProgress()

    suspend fun activateReadingPlan(planId: String) {
        val existing = dao.getPlanProgress(planId)
        if (existing == null) {
            dao.upsertPlanProgress(
                com.example.data.db.ReadingPlanProgressEntity(
                    planId = planId,
                    currentDay = 1,
                    completedDaysCsv = "",
                    startedAt = System.currentTimeMillis(),
                    isActive = true
                )
            )
        }
        dao.setActivePlan(planId)
    }

    suspend fun togglePlanDayCompleted(planId: String, dayNumber: Int, totalDays: Int) {
        val existing = dao.getPlanProgress(planId)
            ?: com.example.data.db.ReadingPlanProgressEntity(planId = planId, currentDay = dayNumber, isActive = true)
        val set = existing.completedDaysSet().toMutableSet()
        if (dayNumber in set) {
            set.remove(dayNumber)
        } else {
            set.add(dayNumber)
        }
        val nextUncompleted = (1..totalDays).firstOrNull { it !in set } ?: totalDays
        dao.upsertPlanProgress(
            existing.copy(
                currentDay = nextUncompleted,
                completedDaysCsv = set.sorted().joinToString(",")
            )
        )
    }

    suspend fun restoreBookmark(bookmark: BookmarkEntity) {
        dao.insertBookmark(bookmark)
    }

    suspend fun restorePlanProgress(progress: com.example.data.db.ReadingPlanProgressEntity) {
        dao.upsertPlanProgress(progress)
    }
}
