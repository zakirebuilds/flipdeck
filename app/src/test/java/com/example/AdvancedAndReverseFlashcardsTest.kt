package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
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
import com.example.data.AppDatabase
import com.example.data.CardStatus
import com.example.data.Flashcard
import com.example.data.FlashcardRepository
import com.example.data.ReviewRating
import com.example.data.SettingsRepository
import com.example.ui.StudyUiState
import com.example.ui.screens.StudyScreen
import com.example.ui.theme.FlipdeckTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AdvancedAndReverseFlashcardsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `advanced defaults on reverse defaults off and both persist independently`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = SettingsRepository(context)

        val defaults = repo.getSettingsOnce()
        assertTrue(defaults.advancedFlashcardsEnabled)
        assertFalse(defaults.reverseFlashcardsEnabled)

        repo.setAdvancedFlashcardsEnabled(false)
        var current = repo.getSettingsOnce()
        assertFalse(current.advancedFlashcardsEnabled)
        assertFalse(current.reverseFlashcardsEnabled)

        repo.setReverseFlashcardsEnabled(true)
        current = repo.getSettingsOnce()
        assertFalse(current.advancedFlashcardsEnabled)
        assertTrue(current.reverseFlashcardsEnabled)

        repo.setAdvancedFlashcardsEnabled(true)
        current = repo.getSettingsOnce()
        assertTrue(current.advancedFlashcardsEnabled)
        assertTrue(current.reverseFlashcardsEnabled)

        // Reset back for clean state across Robolectric test runs sharing context files
        repo.setReverseFlashcardsEnabled(false)
    }

    @Test
    fun `flashcard multi-answer helpers preserve order and handle single or fallback values`() {
        val single = Flashcard(labelId = 1L, front = "Q", back = "Single answer")
        assertFalse(single.isMultiAnswer)
        assertEquals(listOf("Single answer"), single.answerList)
        assertNull(Flashcard.encodeAnswersJson(listOf("Only one")))

        val ordered = listOf("First", "Second", "Third")
        val encoded = Flashcard.encodeAnswersJson(ordered)
        val multi = Flashcard(
            labelId = 1L,
            front = "Q",
            back = ordered.joinToString("\n"),
            answersJson = encoded
        )
        assertTrue(multi.isMultiAnswer)
        assertEquals(ordered, multi.answerList)

        val corrupted = Flashcard(labelId = 1L, front = "Q", back = "Fallback", answersJson = "{bad")
        assertFalse(corrupted.isMultiAnswer)
        assertEquals(listOf("Fallback"), corrupted.answerList)
    }

    @Test
    fun `repository stores multi-answer card as single flashcard with single review record and preserves answers when disabled`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = FlashcardRepository(db)
            val labelId = repo.createLabel("World History")
            val ordered = listOf(
                "Germany invaded Poland.",
                "This marked the beginning of World War II in Europe."
            )
            val cardId = repo.addCard(
                labelId = labelId,
                front = "What happened on 1 September 1939?",
                back = ordered.joinToString("\n"),
                hint = "Early WWII",
                answers = ordered
            )

            val allCards = repo.getAllCardsOnce()
            assertEquals(1, allCards.size)
            val saved = allCards.single()
            assertTrue(saved.isMultiAnswer)
            assertEquals(ordered, saved.answerList)

            // Updating front/hint with answers = null must preserve answersJson
            repo.updateCard(
                card = saved,
                front = "Event on 1 September 1939?",
                back = saved.back,
                hint = "Updated hint",
                answers = null
            )
            val updated = repo.getAllCardsOnce().single()
            assertEquals("Event on 1 September 1939?", updated.front)
            assertEquals("Updated hint", updated.hint)
            assertEquals(ordered, updated.answerList)

            // Recording a review produces 1 review count and 1 ReviewLog entry for the whole card
            repo.recordSpacedReview(cardId, ReviewRating.AGAIN)
            val afterAgain = repo.getAllCardsOnce().single()
            assertEquals(1, afterAgain.reviewCount)
            assertEquals(1, afterAgain.lapseCount)
            assertEquals(CardStatus.LEARNING, afterAgain.cardStatus)
            assertEquals(1, repo.allReviewLogs.first().size)
        } finally {
            db.close()
        }
    }

    @Test
    fun `migration 5 to 6 adds answersJson and preserves existing flashcards`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_5_6_test.db"
        val dbFile = context.getDatabasePath(dbName)
        if (dbFile.exists()) dbFile.delete()

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(5) {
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
                                `createdAt` INTEGER NOT NULL,
                                `status` TEXT NOT NULL,
                                `reviewCount` INTEGER NOT NULL,
                                `lastReviewedAt` INTEGER,
                                `easeFactor` REAL NOT NULL,
                                `intervalDays` INTEGER NOT NULL,
                                `repetitions` INTEGER NOT NULL,
                                `nextReviewAt` INTEGER NOT NULL,
                                `lapseCount` INTEGER NOT NULL,
                                `isFavorite` INTEGER NOT NULL,
                                `hint` TEXT,
                                FOREIGN KEY(`labelId`) REFERENCES `labels`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                            )
                            """.trimIndent()
                        )
                        db.execSQL("INSERT INTO `labels` (`id`, `name`, `createdAt`) VALUES (1, 'Biology', 100)")
                        db.execSQL(
                            """
                            INSERT INTO `flashcards`
                            (`id`, `labelId`, `front`, `back`, `createdAt`, `status`, `reviewCount`, `lastReviewedAt`,
                             `easeFactor`, `intervalDays`, `repetitions`, `nextReviewAt`, `lapseCount`, `isFavorite`, `hint`)
                            VALUES (1, 1, 'ATP organelle?', 'Mitochondrion', 200, 'known', 4, 300, 2.5, 6, 2, 400, 0, 1, 'Powerhouse')
                            """.trimIndent()
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        try {
            val db = helper.writableDatabase
            AppDatabase.MIGRATION_5_6.migrate(db)
            db.query(
                "SELECT `front`, `back`, `reviewCount`, `hint`, `answersJson` FROM `flashcards` WHERE `id` = 1"
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("ATP organelle?", cursor.getString(0))
                assertEquals("Mitochondrion", cursor.getString(1))
                assertEquals(4, cursor.getInt(2))
                assertEquals("Powerhouse", cursor.getString(3))
                assertTrue(cursor.isNull(4))
            }
        } finally {
            helper.close()
            dbFile.delete()
        }
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
    fun `study screen reveals multi-answer items individually and stays independent per item`() {
        val answers = listOf(
            "Germany invaded Poland.",
            "Marked start of WWII in Europe."
        )
        val card = Flashcard(
            id = 1L,
            labelId = 1L,
            front = "What happened on 1 September 1939?",
            back = answers.joinToString("\n"),
            answersJson = Flashcard.encodeAnswersJson(answers)
        )

        composeRule.setContent {
            FlipdeckTheme {
                StudyScreen(
                    state = StudyUiState(
                        title = "History",
                        queue = listOf(card),
                        totalCards = 1,
                        isFlipped = true
                    ),
                    advancedFlashcardsEnabled = true,
                    reverseFlashcardsEnabled = false,
                    onFlipCard = {},
                    onRateCard = {},
                    onToggleFavorite = {},
                    onStudyAgain = {},
                    onExit = {}
                )
            }
        }

        composeRule.onNodeWithTag("multi_answer_summary").assertIsDisplayed()
        composeRule.onNodeWithText("2 answers · 0 of 2 revealed").assertIsDisplayed()
        composeRule.onNodeWithText("Germany invaded Poland.").assertDoesNotExist()
        composeRule.onNodeWithText("Marked start of WWII in Europe.").assertDoesNotExist()

        composeRule.onNodeWithTag("answer_reveal_item_0").performClick()
        composeRule.onNodeWithText("2 answers · 1 of 2 revealed").assertIsDisplayed()
        composeRule.onNodeWithText("Germany invaded Poland.").assertIsDisplayed()
        composeRule.onNodeWithText("Marked start of WWII in Europe.").assertDoesNotExist()

        composeRule.onNodeWithTag("answer_reveal_item_1").performClick()
        composeRule.onNodeWithText("2 answers · 2 of 2 revealed").assertIsDisplayed()
        composeRule.onNodeWithText("Marked start of WWII in Europe.").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
    fun `study screen reverse mode shows back collection on question side and front on answer side`() {
        val answers = listOf("Event A", "Event B")
        val card = Flashcard(
            id = 2L,
            labelId = 1L,
            front = "1 September 1939",
            back = answers.joinToString("\n"),
            answersJson = Flashcard.encodeAnswersJson(answers)
        )

        composeRule.setContent {
            FlipdeckTheme {
                StudyScreen(
                    state = StudyUiState(
                        title = "History",
                        queue = listOf(card),
                        totalCards = 1,
                        isFlipped = false
                    ),
                    advancedFlashcardsEnabled = true,
                    reverseFlashcardsEnabled = true,
                    onFlipCard = {},
                    onRateCard = {},
                    onToggleFavorite = {},
                    onStudyAgain = {},
                    onExit = {}
                )
            }
        }

        composeRule.onNodeWithTag("study_reversed_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("multi_answer_summary").assertIsDisplayed()
        composeRule.onNodeWithText("1 September 1939").assertDoesNotExist()
        composeRule.onNodeWithTag("answer_reveal_item_0").performClick()
        composeRule.onNodeWithText("Event A").assertIsDisplayed()
        composeRule.onNodeWithText("Event B").assertDoesNotExist()
    }
}
