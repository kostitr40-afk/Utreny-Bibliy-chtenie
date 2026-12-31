package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.seed.DailyDevotionalSeed
import com.example.data.seed.EthiopianCanonCatalog
import com.example.data.seed.SeedScriptureData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Database(
    entities = [
        BibleTranslationEntity::class,
        BibleBookEntity::class,
        BibleVerseEntity::class,
        BibleVerseFtsEntity::class,
        BookmarkEntity::class,
        ReadingHistoryEntity::class,
        DailyPromiseEntity::class,
        GoldenVerseEntity::class,
        PersonalNoteEntity::class,
        AlarmScheduleEntity::class,
        MorningCheckInEntity::class,
        ReadChapterEntity::class,
        ReadingPlanProgressEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class MorningBibleDatabase : RoomDatabase() {

    abstract fun bibleDao(): BibleDao

    suspend fun ensureSeeded(
        context: Context,
        onStatus: ((String?) -> Unit)? = null
    ) = seedMutex.withLock { withContext(Dispatchers.IO) {
        try {
        val seedPrefs = context.getSharedPreferences(SEED_PREFS_NAME, Context.MODE_PRIVATE)
        val dao = bibleDao()
        val expectedBookCount = EthiopianCanonCatalog.allBooks.size

        // 1) Full Russian Synodal Orthodox Bible (78 books) + Ethiopian starter excerpts (15, 16, 44)
        val existingRu = dao.getTranslationById(SeedScriptureData.RU_TRANSLATION_ID)
        val ruVerseCount = if (existingRu != null) dao.getVerseCount(SeedScriptureData.RU_TRANSLATION_ID) else 0
        val ruBookCount = if (existingRu != null) dao.getBookCount(SeedScriptureData.RU_TRANSLATION_ID) else 0
        val shouldSeedRu = existingRu == null || existingRu.verseCount == 0 || ruVerseCount < 30000

        if (shouldSeedRu) {
            if (com.example.data.seed.BundledBibleLoader.assetExists(
                    context,
                    com.example.data.seed.BundledBibleLoader.RU_ASSET_NAME
                )
            ) {
                onStatus?.invoke("Подготовка полной русской Библии офлайн...")
                val extraEth = SeedScriptureData.buildRussianVerses()
                    .filter { it.bookNumber in setOf(44) }
                val keepActive = existingRu?.isActive ?: true
                com.example.data.seed.BundledBibleLoader.loadIntoDatabase(
                    context = context,
                    dao = dao,
                    translation = BibleTranslationEntity(
                        id = SeedScriptureData.RU_TRANSLATION_ID,
                        name = "Русская Библия (Синод. + Эфиоп. канон + Апокрифы)",
                        language = "ru",
                        shortCode = "RU",
                        sourceFormat = "BUILT-IN",
                        bookCount = expectedBookCount,
                        verseCount = 0,
                        isActive = keepActive,
                        importedAt = existingRu?.importedAt ?: System.currentTimeMillis()
                    ),
                    assetName = com.example.data.seed.BundledBibleLoader.RU_ASSET_NAME,
                    extraVerses = extraEth,
                    onProgress = { loaded ->
                        if (loaded % 5000 == 0 || loaded >= 37000) {
                            onStatus?.invoke("Русская Библия: загружено $loaded ст. (офлайн)...")
                        }
                    }
                )
            } else if (existingRu == null) {
                val ruVerses = SeedScriptureData.buildRussianVerses()
                dao.replaceTranslationContent(
                    translation = BibleTranslationEntity(
                        id = SeedScriptureData.RU_TRANSLATION_ID,
                        name = "Эфиопский канон (Русский, базовый пакет)",
                        language = "ru",
                        shortCode = "RU",
                        sourceFormat = "BUILT-IN",
                        bookCount = expectedBookCount,
                        verseCount = ruVerses.size,
                        isActive = true,
                        importedAt = System.currentTimeMillis()
                    ),
                    books = EthiopianCanonCatalog.toEntities(SeedScriptureData.RU_TRANSLATION_ID),
                    verses = ruVerses
                )
            }
        } else if (ruBookCount < expectedBookCount) {
            // Preserve all existing verses/bookmarks/notes while adding new catalog book rows
            dao.insertBooks(EthiopianCanonCatalog.toEntities(SeedScriptureData.RU_TRANSLATION_ID))
        }

        // 1b) Upgrade/add full Ethiopian (1 Enoch, Jubilees) & apocryphal books (94..99) in-place (runs once per seed version)
        val needsExtraUpgrade = seedPrefs.getInt(KEY_EXTRA_BOOKS_VER, 0) < CURRENT_SEED_VERSION ||
            ruBookCount < expectedBookCount || shouldSeedRu
        if (needsExtraUpgrade && com.example.data.seed.BundledBibleLoader.assetExists(
                context,
                com.example.data.seed.BundledBibleLoader.EXTRA_RU_ASSET_NAME
            )
        ) {
            val upgraded = com.example.data.seed.BundledBibleLoader.upgradeExtraBooksIfMissing(
                context = context,
                dao = dao,
                translationId = SeedScriptureData.RU_TRANSLATION_ID,
                assetName = com.example.data.seed.BundledBibleLoader.EXTRA_RU_ASSET_NAME
            )
            if (upgraded > 0 || ruBookCount < expectedBookCount) {
                dao.updateTranslationStats(
                    SeedScriptureData.RU_TRANSLATION_ID,
                    expectedBookCount,
                    dao.getVerseCount(SeedScriptureData.RU_TRANSLATION_ID)
                )
                val latestRu = dao.getTranslationById(SeedScriptureData.RU_TRANSLATION_ID)
                if (latestRu != null && latestRu.sourceFormat == "BUILT-IN") {
                    dao.insertTranslation(
                        latestRu.copy(name = "Русская Библия (Синод. + Эфиоп. + Апокрифы)")
                    )
                }
            }
            seedPrefs.edit().putInt(KEY_EXTRA_BOOKS_VER, CURRENT_SEED_VERSION).apply()
        }

        // 2) Full Ukrainian Bible (Ivan Ohienko, 66 books, 31,050 verses)
        val ukId = com.example.data.seed.BundledBibleLoader.UK_TRANSLATION_ID
        if (com.example.data.seed.BundledBibleLoader.assetExists(
                context,
                com.example.data.seed.BundledBibleLoader.UK_ASSET_NAME
            )
        ) {
            val existingUk = dao.getTranslationById(ukId)
            val ukVerseCount = if (existingUk != null) dao.getVerseCount(ukId) else 0
            val ukBookCount = if (existingUk != null) dao.getBookCount(ukId) else 0
            if (existingUk == null || existingUk.verseCount == 0 || ukVerseCount < 25000 || ukBookCount < expectedBookCount) {
                onStatus?.invoke("Подготовка полной української Біблії офлайн...")
                com.example.data.seed.BundledBibleLoader.loadIntoDatabase(
                    context = context,
                    dao = dao,
                    translation = BibleTranslationEntity(
                        id = ukId,
                        name = "Українська Біблія (І. Огієнко, повна)",
                        language = "uk",
                        shortCode = "UK",
                        sourceFormat = "BUILT-IN",
                        bookCount = expectedBookCount,
                        verseCount = 0,
                        isActive = existingUk?.isActive ?: false,
                        importedAt = existingUk?.importedAt ?: (System.currentTimeMillis() + 1L)
                    ),
                    assetName = com.example.data.seed.BundledBibleLoader.UK_ASSET_NAME,
                    onProgress = { loaded ->
                        if (loaded % 5000 == 0 || loaded >= 31000) {
                            onStatus?.invoke("Українська Біблія: загружено $loaded ст. (офлайн)...")
                        }
                    }
                )
            }
        }

        // 3) English Ethiopian starter pack
        val existingEn = dao.getTranslationById(SeedScriptureData.EN_TRANSLATION_ID)
        if (existingEn == null) {
            val enVerses = SeedScriptureData.buildEnglishVerses()
            dao.replaceTranslationContent(
                translation = BibleTranslationEntity(
                    id = SeedScriptureData.EN_TRANSLATION_ID,
                    name = "English Starter Pack (Ethiopian excerpts)",
                    language = "en",
                    shortCode = "EN",
                    sourceFormat = "BUILT-IN",
                    bookCount = expectedBookCount,
                    verseCount = enVerses.size,
                    isActive = false,
                    importedAt = System.currentTimeMillis() + 2L
                ),
                books = EthiopianCanonCatalog.toEntities(SeedScriptureData.EN_TRANSLATION_ID),
                verses = enVerses
            )
        } else if (dao.getBookCount(SeedScriptureData.EN_TRANSLATION_ID) < expectedBookCount) {
            dao.insertBooks(EthiopianCanonCatalog.toEntities(SeedScriptureData.EN_TRANSLATION_ID))
            dao.updateTranslationStats(
                SeedScriptureData.EN_TRANSLATION_ID,
                expectedBookCount,
                dao.getVerseCount(SeedScriptureData.EN_TRANSLATION_ID)
            )
        }

        // Rewrite devotional quotes atomically once per seed version so existing installs get all 366 unique promises & golden verses in-place
        val savedDevotionalVer = seedPrefs.getInt(KEY_DEVOTIONAL_VER, 0)
        if (savedDevotionalVer < CURRENT_SEED_VERSION || dao.getPromiseCount() < 366) {
            dao.replaceAllPromises(DailyDevotionalSeed.buildAll366Promises(context))
        }
        if (savedDevotionalVer < CURRENT_SEED_VERSION || dao.getGoldenVerseCount() < 366) {
            dao.replaceAllGoldenVerses(DailyDevotionalSeed.buildAll366GoldenVerses(context))
        }
        if (savedDevotionalVer < CURRENT_SEED_VERSION) {
            seedPrefs.edit().putInt(KEY_DEVOTIONAL_VER, CURRENT_SEED_VERSION).apply()
        }

        if (dao.getAlarmCount() == 0) {
            dao.insertAlarm(
                AlarmScheduleEntity(
                    label = "Утренняя молитва",
                    hour = 6,
                    minute = 30,
                    daysMask = 0b0111111, // Mon-Sat
                    enabled = false,
                    fadeInSeconds = 5,
                    autoOpenBible = true,
                    autoStartMusic = true
                )
            )
        }

        } finally {
            onStatus?.invoke(null)
        }
    } }

    companion object {
        private const val SEED_PREFS_NAME = "morning_bible_seed_prefs"
        private const val KEY_DEVOTIONAL_VER = "devotional_seed_ver"
        private const val KEY_EXTRA_BOOKS_VER = "extra_books_seed_ver"
        private const val CURRENT_SEED_VERSION = 19
        private val seedMutex = Mutex()
        val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `morning_check_ins` (
                        `dateKey` TEXT NOT NULL,
                        `completedAt` INTEGER NOT NULL,
                        `readReference` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        PRIMARY KEY(`dateKey`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : androidx.room.migration.Migration(2, 3) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `read_chapters` (
                        `bookNumber` INTEGER NOT NULL,
                        `chapter` INTEGER NOT NULL,
                        `readAt` INTEGER NOT NULL,
                        PRIMARY KEY(`bookNumber`, `chapter`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `reading_plan_progress` (
                        `planId` TEXT NOT NULL,
                        `currentDay` INTEGER NOT NULL,
                        `completedDaysCsv` TEXT NOT NULL,
                        `startedAt` INTEGER NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        PRIMARY KEY(`planId`)
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var INSTANCE: MorningBibleDatabase? = null

        fun getInstance(context: Context): MorningBibleDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MorningBibleDatabase::class.java,
                    "morning_bible_ethiopian.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
