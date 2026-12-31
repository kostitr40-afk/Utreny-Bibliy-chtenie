package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BibleDao {

    // Translations
    @Query("SELECT * FROM bible_translations ORDER BY importedAt ASC")
    fun observeTranslations(): Flow<List<BibleTranslationEntity>>

    @Query("SELECT * FROM bible_translations WHERE isActive = 1 LIMIT 1")
    fun observeActiveTranslation(): Flow<BibleTranslationEntity?>

    @Query("SELECT * FROM bible_translations WHERE id = :id LIMIT 1")
    suspend fun getTranslationById(id: String): BibleTranslationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTranslation(translation: BibleTranslationEntity)

    @Query("UPDATE bible_translations SET isActive = CASE WHEN id = :activeId THEN 1 ELSE 0 END")
    suspend fun setActiveTranslation(activeId: String)

    @Query("DELETE FROM bible_translations WHERE id = :id")
    suspend fun deleteTranslation(id: String)

    @Query("DELETE FROM bible_books WHERE translationId = :translationId")
    suspend fun deleteBooksForTranslation(translationId: String)

    @Query("DELETE FROM bible_verses WHERE translationId = :translationId")
    suspend fun deleteVersesForTranslation(translationId: String)

    // Books
    @Query("SELECT * FROM bible_books WHERE translationId = :translationId ORDER BY bookNumber ASC")
    fun observeBooks(translationId: String): Flow<List<BibleBookEntity>>

    @Query("SELECT * FROM bible_books WHERE translationId = :translationId AND bookNumber = :bookNumber LIMIT 1")
    suspend fun getBook(translationId: String, bookNumber: Int): BibleBookEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooks(books: List<BibleBookEntity>)

    // Verses
    @Query(
        """
        SELECT * FROM bible_verses
        WHERE translationId = :translationId AND bookNumber = :bookNumber AND chapter = :chapter
        ORDER BY verse ASC
        """
    )
    fun observeChapterVerses(
        translationId: String,
        bookNumber: Int,
        chapter: Int
    ): Flow<List<BibleVerseEntity>>

    @Query(
        """
        SELECT DISTINCT chapter FROM bible_verses
        WHERE translationId = :translationId AND bookNumber = :bookNumber
        ORDER BY chapter ASC
        """
    )
    fun observeAvailableChapters(
        translationId: String,
        bookNumber: Int
    ): Flow<List<Int>>

    @Query("SELECT COUNT(*) FROM bible_verses WHERE translationId = :translationId")
    suspend fun getVerseCount(translationId: String): Int

    @Query("SELECT COUNT(*) FROM bible_verses WHERE translationId = :translationId AND bookNumber = :bookNumber")
    suspend fun getVerseCountForBook(translationId: String, bookNumber: Int): Int

    @Query("DELETE FROM bible_verses WHERE translationId = :translationId AND bookNumber = :bookNumber")
    suspend fun deleteVersesForBook(translationId: String, bookNumber: Int)

    @Query("SELECT COUNT(*) FROM bible_books WHERE translationId = :translationId")
    suspend fun getBookCount(translationId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerses(verses: List<BibleVerseEntity>)

    // Full-Text Search (FTS4) with safe LIKE fallback for partial Cyrillic stems
    @Query(
        """
        SELECT v.id, v.translationId, v.bookNumber, b.nameRu AS bookNameRu, v.chapter, v.verse, v.text
        FROM bible_verses v
        JOIN bible_verses_fts fts ON v.id = fts.rowid
        JOIN bible_books b ON b.translationId = v.translationId AND b.bookNumber = v.bookNumber
        WHERE v.translationId = :translationId AND bible_verses_fts MATCH :ftsQuery
        ORDER BY v.bookNumber ASC, v.chapter ASC, v.verse ASC
        LIMIT 80
        """
    )
    suspend fun searchVersesFts(translationId: String, ftsQuery: String): List<VerseSearchResult>

    @Query(
        """
        SELECT v.id, v.translationId, v.bookNumber, b.nameRu AS bookNameRu, v.chapter, v.verse, v.text
        FROM bible_verses v
        JOIN bible_books b ON b.translationId = v.translationId AND b.bookNumber = v.bookNumber
        WHERE v.translationId = :translationId AND (v.text LIKE '%' || :query || '%' OR b.nameRu LIKE '%' || :query || '%' OR b.nameEn LIKE '%' || :query || '%')
        ORDER BY v.bookNumber ASC, v.chapter ASC, v.verse ASC
        LIMIT 80
        """
    )
    suspend fun searchVersesLike(translationId: String, query: String): List<VerseSearchResult>

    @Transaction
    suspend fun replaceTranslationContent(
        translation: BibleTranslationEntity,
        books: List<BibleBookEntity>,
        verses: List<BibleVerseEntity>
    ) {
        deleteVersesForTranslation(translation.id)
        deleteBooksForTranslation(translation.id)
        insertTranslation(translation)
        insertBooks(books)
        verses.chunked(500).forEach { chunk -> insertVerses(chunk) }
    }

    @Transaction
    suspend fun resetTranslationShell(
        translation: BibleTranslationEntity,
        books: List<BibleBookEntity>
    ) {
        deleteVersesForTranslation(translation.id)
        deleteBooksForTranslation(translation.id)
        insertTranslation(translation)
        insertBooks(books)
    }

    @Query("UPDATE bible_translations SET bookCount = :bookCount, verseCount = :verseCount WHERE id = :id")
    suspend fun updateTranslationStats(id: String, bookCount: Int, verseCount: Int)

    @Query("SELECT DISTINCT bookNumber FROM bible_verses WHERE translationId = :translationId")
    fun observeBookNumbersWithText(translationId: String): Flow<List<Int>>

    @Query("SELECT bookNumber, MAX(chapter) AS maxChapter FROM bible_verses WHERE translationId = :translationId GROUP BY bookNumber")
    fun observeLoadedMaxChapters(translationId: String): Flow<List<BookLoadedChapterInfo>>

    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query(
        """
        DELETE FROM bookmarks
        WHERE translationId = :translationId AND bookNumber = :bookNumber AND chapter = :chapter AND verse = :verse
        """
    )
    suspend fun deleteBookmark(translationId: String, bookNumber: Int, chapter: Int, verse: Int)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: Int)

    // Reading History
    @Query("SELECT * FROM reading_history ORDER BY openedAt DESC LIMIT 30")
    fun observeHistory(): Flow<List<ReadingHistoryEntity>>

    @Insert
    suspend fun insertHistory(entry: ReadingHistoryEntity)

    @Query("DELETE FROM reading_history")
    suspend fun clearHistory()

    // Daily Promises (366 entries)
    @Query("SELECT * FROM daily_promises WHERE dayOfYear = :dayOfYear LIMIT 1")
    fun observePromiseForDay(dayOfYear: Int): Flow<DailyPromiseEntity?>

    @Query("SELECT COUNT(*) FROM daily_promises")
    suspend fun getPromiseCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPromises(promises: List<DailyPromiseEntity>)

    @Query("DELETE FROM daily_promises")
    suspend fun deleteAllPromises()

    @Transaction
    suspend fun replaceAllPromises(promises: List<DailyPromiseEntity>) {
        deleteAllPromises()
        insertPromises(promises)
    }

    // Golden Verses (366 entries)
    @Query("SELECT * FROM golden_verses WHERE dayOfYear = :dayOfYear LIMIT 1")
    fun observeGoldenVerseForDay(dayOfYear: Int): Flow<GoldenVerseEntity?>

    @Query("SELECT COUNT(*) FROM golden_verses")
    suspend fun getGoldenVerseCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoldenVerses(verses: List<GoldenVerseEntity>)

    @Query("DELETE FROM golden_verses")
    suspend fun deleteAllGoldenVerses()

    @Transaction
    suspend fun replaceAllGoldenVerses(verses: List<GoldenVerseEntity>) {
        deleteAllGoldenVerses()
        insertGoldenVerses(verses)
    }

    // Personal Notes
    @Query("SELECT * FROM personal_notes WHERE targetType = :targetType AND targetKey = :targetKey LIMIT 1")
    fun observeNote(targetType: String, targetKey: String): Flow<PersonalNoteEntity?>

    @Query("SELECT * FROM personal_notes ORDER BY updatedAt DESC")
    fun observeAllNotes(): Flow<List<PersonalNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: PersonalNoteEntity)

    @Query("DELETE FROM personal_notes WHERE targetType = :targetType AND targetKey = :targetKey")
    suspend fun deleteNote(targetType: String, targetKey: String)

    // Alarm Schedules
    @Query("SELECT * FROM alarm_schedules ORDER BY hour ASC, minute ASC")
    fun observeAlarms(): Flow<List<AlarmScheduleEntity>>

    @Query("SELECT * FROM alarm_schedules WHERE enabled = 1 ORDER BY hour ASC, minute ASC")
    suspend fun getEnabledAlarms(): List<AlarmScheduleEntity>

    @Query("SELECT * FROM alarm_schedules WHERE id = :id LIMIT 1")
    suspend fun getAlarmById(id: Int): AlarmScheduleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlarm(alarm: AlarmScheduleEntity): Long

    @Update
    suspend fun updateAlarm(alarm: AlarmScheduleEntity)

    @Query("DELETE FROM alarm_schedules WHERE id = :id")
    suspend fun deleteAlarmById(id: Int)

    @Query("SELECT COUNT(*) FROM alarm_schedules")
    suspend fun getAlarmCount(): Int

    // Morning Check-Ins (Streak Tracker & Calendar)
    @Query("SELECT * FROM morning_check_ins ORDER BY dateKey DESC")
    fun observeMorningCheckIns(): Flow<List<MorningCheckInEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMorningCheckIn(checkIn: MorningCheckInEntity)

    @Query("DELETE FROM morning_check_ins WHERE dateKey = :dateKey")
    suspend fun deleteMorningCheckIn(dateKey: String)

    // Per-Chapter Reading Progress
    @Query("SELECT * FROM read_chapters")
    fun observeAllReadChapters(): Flow<List<ReadChapterEntity>>

    @Query("SELECT chapter FROM read_chapters WHERE bookNumber = :bookNumber ORDER BY chapter ASC")
    fun observeReadChaptersForBook(bookNumber: Int): Flow<List<Int>>

    @Query("SELECT bookNumber, COUNT(*) AS readCount FROM read_chapters GROUP BY bookNumber")
    fun observeReadCountsByBook(): Flow<List<BookReadCount>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markChapterRead(entity: ReadChapterEntity)

    @Query("DELETE FROM read_chapters WHERE bookNumber = :bookNumber AND chapter = :chapter")
    suspend fun unmarkChapterRead(bookNumber: Int, chapter: Int)

    // Daily Bible Reading Plans
    @Query("SELECT * FROM reading_plan_progress")
    fun observeAllPlanProgress(): Flow<List<ReadingPlanProgressEntity>>

    @Query("SELECT * FROM reading_plan_progress WHERE planId = :planId LIMIT 1")
    suspend fun getPlanProgress(planId: String): ReadingPlanProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlanProgress(progress: ReadingPlanProgressEntity)

    @Query("UPDATE reading_plan_progress SET isActive = CASE WHEN planId = :activePlanId THEN 1 ELSE 0 END")
    suspend fun setActivePlan(activePlanId: String)
}
