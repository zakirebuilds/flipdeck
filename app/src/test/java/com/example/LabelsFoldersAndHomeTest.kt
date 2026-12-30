package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.AnalyticsEngine
import com.example.data.AppDatabase
import com.example.data.AppSettings
import com.example.data.BackupCard
import com.example.data.BackupFolder
import com.example.data.BackupJsonCodec
import com.example.data.BackupLabel
import com.example.data.BackupParseResult
import com.example.data.BackupPayload
import com.example.data.Flashcard
import com.example.data.FlashcardRepository
import com.example.data.FlashcardWithLabel
import com.example.data.Label
import com.example.data.LabelWithStats
import com.example.data.OverallProgressStats
import com.example.data.ReviewLog
import com.example.data.ReviewRating
import com.example.data.SettingsRepository
import com.example.data.StreakCalculator
import com.example.data.StreakSummary
import com.example.ui.HomeTab
import com.example.ui.ImportPreviewState
import com.example.ui.ImportTargetMode
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.FlipdeckTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class LabelsFoldersAndHomeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `nested folders CRUD recursive study and cascading delete work across 3 levels`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = FlashcardRepository(db)
            val labelId = repo.createLabel("History", colorKey = "amber", iconKey = "account_balance")
            val label = repo.getLabelById(labelId).first()!!
            assertEquals("amber", label.colorKey)
            assertEquals("account_balance", label.iconKey)

            val centuryId = repo.createFolder(labelId, null, "20th Century")
            val ww2Id = repo.createFolder(labelId, centuryId, "World War II")
            val europeId = repo.createFolder(labelId, ww2Id, "European Theater")

            repo.addCard(labelId, "Root Q", "Root A", folderId = null)
            repo.addCard(labelId, "Century Q", "Century A", folderId = centuryId)
            repo.addCard(labelId, "WW2 Q", "WW2 A", folderId = ww2Id)
            val deepCardId = repo.addCard(labelId, "Europe Q", "Europe A", folderId = europeId)
            repo.recordSpacedReview(deepCardId, ReviewRating.GOOD)

            val fromCentury = repo.getCardsForFolderRecursiveOnce(labelId, centuryId)
            assertEquals(3, fromCentury.size)
            assertTrue(fromCentury.any { it.front == "Europe Q" })
            assertFalse(fromCentury.any { it.front == "Root Q" })

            val fromWw2 = repo.getCardsForFolderRecursiveOnce(labelId, ww2Id)
            assertEquals(2, fromWw2.size)

            // Deleting mid-level folder cascades to nested folder, cards, and review logs
            val ww2Folder = repo.getFoldersForLabelOnce(labelId).first { it.id == ww2Id }
            repo.deleteFolder(ww2Folder)

            val remainingFolders = repo.getFoldersForLabelOnce(labelId)
            assertEquals(1, remainingFolders.size)
            assertEquals("20th Century", remainingFolders.single().name)

            val remainingCards = repo.getAllCardsOnce()
            assertEquals(2, remainingCards.size)
            assertTrue(remainingCards.any { it.front == "Root Q" })
            assertTrue(remainingCards.any { it.front == "Century Q" })
            assertTrue(repo.allReviewLogs.first().isEmpty())
        } finally {
            db.close()
        }
    }

    @Test
    fun `migration 6 to 7 adds label style columns folders table and card folderId preserving data`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_6_7_test.db"
        val dbFile = context.getDatabasePath(dbName)
        if (dbFile.exists()) dbFile.delete()

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(6) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            """
                            CREATE TABLE `labels` (
                                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `name` TEXT NOT NULL,
                                `createdAt` INTEGER NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            CREATE TABLE `flashcards` (
                                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `labelId` INTEGER NOT NULL,
                                `front` TEXT NOT NULL,
                                `back` TEXT NOT NULL,
                                `status` TEXT NOT NULL,
                                `reviewCount` INTEGER NOT NULL,
                                `lastReviewedAt` INTEGER,
                                `createdAt` INTEGER NOT NULL,
                                `easeFactor` REAL NOT NULL,
                                `intervalDays` INTEGER NOT NULL,
                                `repetitions` INTEGER NOT NULL,
                                `nextReviewAt` INTEGER NOT NULL,
                                `lapseCount` INTEGER NOT NULL,
                                `isFavorite` INTEGER NOT NULL,
                                `hint` TEXT,
                                `answersJson` TEXT,
                                FOREIGN KEY(`labelId`) REFERENCES `labels`(`id`) ON DELETE CASCADE
                            )
                            """.trimIndent()
                        )
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_flashcards_labelId` ON `flashcards` (`labelId`)")
                        db.execSQL(
                            """
                            CREATE TABLE `review_logs` (
                                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `cardId` INTEGER NOT NULL,
                                `rating` TEXT NOT NULL,
                                `reviewedAt` INTEGER NOT NULL,
                                `dayKey` TEXT NOT NULL,
                                `labelId` INTEGER NOT NULL,
                                `durationMs` INTEGER NOT NULL,
                                `sessionId` INTEGER,
                                `wasCorrect` INTEGER NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_review_logs_dayKey` ON `review_logs` (`dayKey`)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_review_logs_reviewedAt` ON `review_logs` (`reviewedAt`)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_review_logs_labelId` ON `review_logs` (`labelId`)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_review_logs_sessionId` ON `review_logs` (`sessionId`)")
                        db.execSQL(
                            """
                            CREATE TABLE `study_sessions` (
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
                            CREATE TABLE `achievement_unlocks` (
                                `achievementId` TEXT NOT NULL PRIMARY KEY,
                                `unlockedAt` INTEGER NOT NULL,
                                `celebrated` INTEGER NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL("INSERT INTO labels (id, name, createdAt) VALUES (1, 'Biology', 1000)")
                        db.execSQL(
                            "INSERT INTO flashcards (id, labelId, front, back, status, reviewCount, lastReviewedAt, createdAt, easeFactor, intervalDays, repetitions, nextReviewAt, lapseCount, isFavorite, hint, answersJson) " +
                                "VALUES (1, 1, 'ATP?', 'Energy', 'new', 0, NULL, 1000, 2.5, 0, 0, 0, 0, 0, NULL, NULL)"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        helper.writableDatabase.close()
        helper.close()

        val migrated = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(AppDatabase.MIGRATION_6_7)
            .allowMainThreadQueries()
            .build()
        try {
            runBlocking {
                val repo = FlashcardRepository(migrated)
                val labels = repo.getLabelById(1L).first()!!
                assertEquals("Biology", labels.name)
                assertEquals("teal", labels.colorKey)
                assertEquals("menu_book", labels.iconKey)

                val card = repo.getAllCardsOnce().single()
                assertEquals("ATP?", card.front)
                assertEquals(null, card.folderId)

                val folderId = repo.createFolder(1L, null, "Cells")
                assertTrue(folderId > 0L)
            }
        } finally {
            migrated.close()
            dbFile.delete()
        }
    }

    @Test
    fun `nested folders json sample parses and preview counts recursively`() {
        val result = BackupJsonCodec.parse(BackupJsonCodec.SAMPLE_NESTED_FOLDERS_JSON)
        assertTrue(result is BackupParseResult.Success)
        val payload = (result as BackupParseResult.Success).payload
        assertTrue(payload.warnings.isEmpty())

        val label = payload.labels.single()
        assertEquals("amber", label.color)
        assertEquals("account_balance", label.icon)
        assertEquals(2, label.totalFolderCount)
        assertEquals(1, label.totalCardCount)

        val preview = ImportPreviewState(
            fileName = "nested.json",
            payload = BackupPayload(
                version = 1,
                labels = listOf(
                    BackupLabel(
                        name = "History",
                        color = "amber",
                        icon = "account_balance",
                        cards = listOf(BackupCard("Root", "A")),
                        folders = listOf(
                            BackupFolder(
                                name = "Ch1",
                                cards = listOf(BackupCard("Q1", "A1")),
                                folders = listOf(
                                    BackupFolder(
                                        name = "Sec1.1",
                                        cards = listOf(BackupCard("Q2", "A2"))
                                    )
                                )
                            )
                        )
                    )
                )
            ),
            existingLabels = emptyList(),
            existingFrontsByLabelId = emptyMap(),
            labelIdByLowerName = emptyMap()
        )
        assertEquals(3, preview.totalCards)
        assertEquals(2, preview.totalFolders)
        assertEquals(0, preview.countDuplicates(ImportTargetMode.MatchFromFile))
    }

    @Test
    fun `analytics computes color-coded label study shares`() {
        val now = System.currentTimeMillis()
        val todayKey = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date(now))
        val history = Label(id = 1L, name = "History", colorKey = "amber", iconKey = "account_balance")
        val biology = Label(id = 2L, name = "Biology", colorKey = "emerald", iconKey = "biotech")
        val labelStats = listOf(
            LabelWithStats(
                label = history,
                cardCount = 1,
                newCount = 0,
                learningCount = 0,
                knownCount = 1,
                dueCount = 0,
                totalReviews = 3,
                lastReviewedAt = now - 1000,
                folderCount = 0
            ),
            LabelWithStats(
                label = biology,
                cardCount = 1,
                newCount = 0,
                learningCount = 1,
                knownCount = 0,
                dueCount = 1,
                totalReviews = 1,
                lastReviewedAt = now - 4000,
                folderCount = 0
            )
        )
        val allCards = listOf(
            FlashcardWithLabel(
                card = Flashcard(id = 1L, labelId = 1L, front = "Q1", back = "A1", reviewCount = 3),
                labelName = "History",
                labelColorKey = "amber",
                labelIconKey = "account_balance"
            ),
            FlashcardWithLabel(
                card = Flashcard(id = 2L, labelId = 2L, front = "Q2", back = "A2", reviewCount = 1),
                labelName = "Biology",
                labelColorKey = "emerald",
                labelIconKey = "biotech"
            )
        )
        val logs = listOf(
            ReviewLog(cardId = 1L, labelId = 1L, rating = "good", durationMs = 5000, dayKey = todayKey, reviewedAt = now - 1000),
            ReviewLog(cardId = 1L, labelId = 1L, rating = "good", durationMs = 5000, dayKey = todayKey, reviewedAt = now - 2000),
            ReviewLog(cardId = 1L, labelId = 1L, rating = "easy", durationMs = 5000, dayKey = todayKey, reviewedAt = now - 3000),
            ReviewLog(cardId = 2L, labelId = 2L, rating = "hard", durationMs = 5000, dayKey = todayKey, reviewedAt = now - 4000)
        )

        val snapshot = AnalyticsEngine.compute(
            labels = labelStats,
            allCards = allCards,
            reviewLogs = logs,
            sessions = emptyList(),
            streak = StreakSummary(currentStreak = 1, bestStreak = 1, reviewedToday = 4),
            weeklyGoal = 50,
            nowMillis = now
        )

        assertEquals(2, snapshot.labelStudyShares.size)
        val top = snapshot.labelStudyShares[0]
        assertEquals("History", top.labelName)
        assertEquals("amber", top.colorKey)
        assertEquals(75, top.sharePercent)

        val second = snapshot.labelStudyShares[1]
        assertEquals("Biology", second.labelName)
        assertEquals("emerald", second.colorKey)
        assertEquals(25, second.sharePercent)
    }

    @Test
    fun `core features default enabled and first card guide dismissal persists`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = SettingsRepository(context)
        val defaults = AppSettings()
        assertTrue(defaults.advancedFlashcardsEnabled)
        assertTrue(defaults.hintsEnabled)
        assertTrue(defaults.spacedRepetitionEnabled)
        assertTrue(defaults.streaksEnabled)
        assertTrue(defaults.achievementsEnabled)
        assertTrue(defaults.insightsEnabled)
        assertTrue(defaults.graceDayEnabled)
        assertTrue(defaults.homeShowSmartShortcuts)
        assertTrue(defaults.homeShowAttentionDecks)
        assertFalse(defaults.reverseFlashcardsEnabled)
        assertFalse(defaults.advancedAnalyticsEnabled)

        repo.setFirstCardGuideDismissed(false)
        assertFalse(repo.getSettingsOnce().firstCardGuideDismissed)

        repo.setFirstCardGuideDismissed(true)
        assertTrue(repo.getSettingsOnce().firstCardGuideDismissed)

        repo.setFirstCardGuideDismissed(false)
    }

    @Test
    fun `home screen has 3 bottom tabs compact fire badge study section and dismissible first card guide`() {
        assertEquals(
            listOf(HomeTab.HOME, HomeTab.DECKS, HomeTab.PROFILE),
            HomeTab.entries
        )

        val streak = StreakSummary(
            currentStreak = 12,
            bestStreak = 12,
            reviewedToday = 0,
            activeDayKeys = emptySet(),
            graceProtectedDates = emptySet(),
            graceDayAvailable = true,
            totalActiveDays = 12,
            nextMilestone = 14
        )
        var dismissed = false
        composeRule.setContent {
            FlipdeckTheme(darkTheme = false) {
                HomeScreen(
                    labels = emptyList(),
                    overall = OverallProgressStats(0, 0, 0, 0, 0),
                    streak = streak,
                    analytics = AnalyticsEngine.compute(
                        labels = emptyList(),
                        allCards = emptyList(),
                        reviewLogs = emptyList(),
                        sessions = emptyList(),
                        streak = streak,
                        weeklyGoal = 50
                    ),
                    dailyGoal = 10,
                    weeklyGoal = 50,
                    lastStudiedLabelId = -1L,
                    onStudyDueToday = {},
                    onStudyDifficult = {},
                    onStudyFavorites = {},
                    onStudyAll = {},
                    onStudyLabel = {},
                    onCardsPerSessionChange = {},
                    onOpenLabel = {},
                    onOpenAnalytics = {},
                    onOpenDecks = {},
                    onOpenGuide = {},
                    onDismissFirstCardGuide = { dismissed = true },
                    settings = AppSettings(firstCardGuideDismissed = false)
                )
            }
        }

        composeRule.onNodeWithTag("home_streak_fire_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("home_study_section").assertIsDisplayed()
        composeRule.onNodeWithTag("dismiss_first_card_guide_button").assertIsDisplayed()
        composeRule.onNodeWithTag("home_search_button").assertDoesNotExist()
        composeRule.onNodeWithTag("home_streak_hero").assertDoesNotExist()
        composeRule.onNodeWithText("12").assertIsDisplayed()

        composeRule.onNodeWithTag("dismiss_first_card_guide_button").performClick()
        assertTrue(dismissed)
    }
}
