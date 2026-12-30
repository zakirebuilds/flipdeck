package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Local Room database stored entirely on the device.
 * - Version 2: migrates `decks` to `labels` and adds card progress fields.
 * - Version 3: adds SM-2 spaced repetition columns, `lapseCount`, `isFavorite`,
 *   and `review_logs` table for streaks and the 30-day chart.
 * - Version 5: adds optional nullable `hint` column to `flashcards`.
 * - Version 6: adds optional nullable `answersJson` column to `flashcards` for multi-answer cards.
 * - Version 7: adds `colorKey` & `iconKey` to `labels`, adds hierarchical `folders` table,
 *   and adds nullable indexed `folderId` column to `flashcards`.
 */
@Database(
    entities = [
        Label::class,
        Folder::class,
        Flashcard::class,
        ReviewLog::class,
        StudySession::class,
        AchievementUnlock::class
    ],
    version = 7,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun flashcardDao(): FlashcardDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `labels` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `labels` (`id`, `name`, `createdAt`)
                    SELECT `id`, `name`, `createdAt` FROM `decks`
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `flashcards_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `labelId` INTEGER NOT NULL,
                        `front` TEXT NOT NULL,
                        `back` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `status` TEXT NOT NULL DEFAULT 'new',
                        `reviewCount` INTEGER NOT NULL DEFAULT 0,
                        `lastReviewedAt` INTEGER,
                        FOREIGN KEY(`labelId`) REFERENCES `labels`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `flashcards_new` (`id`, `labelId`, `front`, `back`, `createdAt`, `status`, `reviewCount`, `lastReviewedAt`)
                    SELECT `id`, `deckId`, `front`, `back`, `createdAt`, 'new', 0, NULL FROM `flashcards`
                    """.trimIndent()
                )

                db.execSQL("DROP TABLE `flashcards`")
                db.execSQL("ALTER TABLE `flashcards_new` RENAME TO `flashcards`")
                db.execSQL("DROP TABLE `decks`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_flashcards_labelId` ON `flashcards` (`labelId`)")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `flashcards` ADD COLUMN `easeFactor` REAL NOT NULL DEFAULT 2.5")
                db.execSQL("ALTER TABLE `flashcards` ADD COLUMN `intervalDays` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `flashcards` ADD COLUMN `repetitions` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `flashcards` ADD COLUMN `nextReviewAt` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `flashcards` ADD COLUMN `lapseCount` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `flashcards` ADD COLUMN `isFavorite` INTEGER NOT NULL DEFAULT 0")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `review_logs` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `cardId` INTEGER NOT NULL,
                        `rating` TEXT NOT NULL,
                        `reviewedAt` INTEGER NOT NULL,
                        `dayKey` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_review_logs_dayKey` ON `review_logs` (`dayKey`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_review_logs_reviewedAt` ON `review_logs` (`reviewedAt`)")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `review_logs` ADD COLUMN `labelId` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `review_logs` ADD COLUMN `durationMs` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `review_logs` ADD COLUMN `sessionId` INTEGER")
                db.execSQL("ALTER TABLE `review_logs` ADD COLUMN `wasCorrect` INTEGER NOT NULL DEFAULT 0")

                // Backfill labelId from existing flashcards and wasCorrect from rating
                db.execSQL(
                    """
                    UPDATE `review_logs`
                    SET `labelId` = COALESCE(
                        (SELECT `labelId` FROM `flashcards` WHERE `flashcards`.`id` = `review_logs`.`cardId`),
                        0
                    ),
                    `wasCorrect` = CASE WHEN `rating` IN ('good', 'easy') THEN 1 ELSE 0 END
                    """.trimIndent()
                )

                db.execSQL("CREATE INDEX IF NOT EXISTS `index_review_logs_labelId` ON `review_logs` (`labelId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_review_logs_sessionId` ON `review_logs` (`sessionId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `study_sessions` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `sourceType` TEXT NOT NULL,
                        `labelId` INTEGER,
                        `title` TEXT NOT NULL,
                        `startedAt` INTEGER NOT NULL,
                        `endedAt` INTEGER NOT NULL,
                        `durationMs` INTEGER NOT NULL,
                        `totalCards` INTEGER NOT NULL,
                        `cardsCompleted` INTEGER NOT NULL,
                        `totalReviews` INTEGER NOT NULL,
                        `uniqueCardsReviewed` INTEGER NOT NULL,
                        `correctCount` INTEGER NOT NULL,
                        `incorrectCount` INTEGER NOT NULL,
                        `againCount` INTEGER NOT NULL,
                        `hardCount` INTEGER NOT NULL,
                        `goodCount` INTEGER NOT NULL,
                        `easyCount` INTEGER NOT NULL,
                        `isCompleted` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_study_sessions_startedAt` ON `study_sessions` (`startedAt`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_study_sessions_labelId` ON `study_sessions` (`labelId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `achievement_unlocks` (
                        `achievementId` TEXT NOT NULL PRIMARY KEY,
                        `unlockedAt` INTEGER NOT NULL,
                        `celebrated` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `flashcards` ADD COLUMN `hint` TEXT")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `flashcards` ADD COLUMN `answersJson` TEXT")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `labels` ADD COLUMN `colorKey` TEXT NOT NULL DEFAULT '${LabelStyleDefaults.DEFAULT_COLOR_KEY}'"
                )
                db.execSQL(
                    "ALTER TABLE `labels` ADD COLUMN `iconKey` TEXT NOT NULL DEFAULT '${LabelStyleDefaults.DEFAULT_ICON_KEY}'"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `folders` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `labelId` INTEGER NOT NULL,
                        `parentFolderId` INTEGER,
                        `name` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        FOREIGN KEY(`labelId`) REFERENCES `labels`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`parentFolderId`) REFERENCES `folders`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_folders_labelId` ON `folders` (`labelId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_folders_parentFolderId` ON `folders` (`parentFolderId`)")
                db.execSQL("ALTER TABLE `flashcards` ADD COLUMN `folderId` INTEGER")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_flashcards_folderId` ON `flashcards` (`folderId`)")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "flipdeck.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7
                    )
                    .build()
                    .also { instance = it }
            }
        }
    }
}
