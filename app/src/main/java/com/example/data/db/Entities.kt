package com.example.data.db

import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "bible_translations")
data class BibleTranslationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val language: String,
    val shortCode: String,
    val sourceFormat: String,
    val bookCount: Int,
    val verseCount: Int,
    val isActive: Boolean,
    val importedAt: Long
)

@Entity(
    tableName = "bible_books",
    indices = [Index(value = ["translationId", "bookNumber"], unique = true)]
)
data class BibleBookEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val translationId: String,
    val bookNumber: Int,
    val code: String,
    val nameRu: String,
    val nameEn: String,
    val testament: String, // "OLD" or "NEW"
    val category: String,
    val chapterCount: Int,
    val isExtendedCanon: Boolean
)

@Entity(
    tableName = "bible_verses",
    indices = [Index(value = ["translationId", "bookNumber", "chapter", "verse"], unique = true)]
)
data class BibleVerseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val translationId: String,
    val bookNumber: Int,
    val chapter: Int,
    val verse: Int,
    val text: String
)

@Fts4(contentEntity = BibleVerseEntity::class)
@Entity(tableName = "bible_verses_fts")
data class BibleVerseFtsEntity(
    val text: String
)

@Entity(
    tableName = "bookmarks",
    indices = [Index(value = ["translationId", "bookNumber", "chapter", "verse"], unique = true)]
)
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val translationId: String,
    val bookNumber: Int,
    val bookName: String,
    val chapter: Int,
    val verse: Int,
    val excerpt: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reading_history")
data class ReadingHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val translationId: String,
    val bookNumber: Int,
    val bookName: String,
    val chapter: Int,
    val verse: Int,
    val scrollIndex: Int = 0,
    val openedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_promises")
data class DailyPromiseEntity(
    @PrimaryKey val dayOfYear: Int,
    val bookNumber: Int,
    val chapter: Int,
    val verse: Int,
    val referenceRu: String,
    val referenceEn: String,
    val textRu: String,
    val textEn: String,
    val reflectionRu: String,
    val reflectionEn: String
)

@Entity(tableName = "golden_verses")
data class GoldenVerseEntity(
    @PrimaryKey val dayOfYear: Int,
    val bookNumber: Int,
    val chapter: Int,
    val verse: Int,
    val referenceRu: String,
    val referenceEn: String,
    val textRu: String,
    val textEn: String,
    val themeRu: String,
    val themeEn: String
)

@Entity(
    tableName = "personal_notes",
    indices = [Index(value = ["targetType", "targetKey"], unique = true)]
)
data class PersonalNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val targetType: String, // "PROMISE", "GOLDEN", "VERSE"
    val targetKey: String,
    val reference: String,
    val noteText: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "alarm_schedules")
data class AlarmScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val label: String,
    val hour: Int,
    val minute: Int,
    val daysMask: Int, // bit 0 = Mon .. bit 6 = Sun (127 = every day)
    val enabled: Boolean = true,
    val fadeInSeconds: Int = 5,
    val autoOpenBible: Boolean = true,
    val autoStartMusic: Boolean = true
)

@Entity(tableName = "morning_check_ins")
data class MorningCheckInEntity(
    @PrimaryKey val dateKey: String, // "yyyy-MM-dd"
    val completedAt: Long = System.currentTimeMillis(),
    val readReference: String = "",
    val note: String = ""
)

data class VerseSearchResult(
    val id: Int,
    val translationId: String,
    val bookNumber: Int,
    val bookNameRu: String,
    val chapter: Int,
    val verse: Int,
    val text: String
)

data class BookLoadedChapterInfo(
    val bookNumber: Int,
    val maxChapter: Int
)

@Entity(
    tableName = "read_chapters",
    primaryKeys = ["bookNumber", "chapter"]
)
data class ReadChapterEntity(
    val bookNumber: Int,
    val chapter: Int,
    val readAt: Long = System.currentTimeMillis()
)

data class BookReadCount(
    val bookNumber: Int,
    val readCount: Int
)

@Entity(tableName = "reading_plan_progress")
data class ReadingPlanProgressEntity(
    @PrimaryKey val planId: String,
    val currentDay: Int = 1,
    val completedDaysCsv: String = "",
    val startedAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = false
) {
    fun completedDaysSet(): Set<Int> {
        if (completedDaysCsv.isBlank()) return emptySet()
        return completedDaysCsv.split(",").mapNotNull { it.toIntOrNull() }.toSet()
    }
}
