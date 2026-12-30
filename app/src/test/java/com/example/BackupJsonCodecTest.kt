package com.example

import com.example.data.BackupJsonCodec
import com.example.data.BackupLabel
import com.example.data.BackupCard
import com.example.data.BackupParseResult
import com.example.data.BackupPayload
import com.example.data.CardStatus
import com.example.data.Flashcard
import com.example.data.Label
import com.example.ui.ImportPreviewState
import com.example.ui.ImportTargetMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BackupJsonCodecTest {

    @Test
    fun `encode and parse round trips hints and omits blank hints`() {
        val label = Label(id = 1L, name = "Chemistry", createdAt = 1000L)
        val cards = listOf(
            Flashcard(
                id = 1L,
                labelId = 1L,
                front = "Symbol for Gold?",
                back = "Au",
                hint = "From Latin 'aurum'.",
                status = CardStatus.LEARNING.value,
                reviewCount = 3,
                lastReviewedAt = 2000L,
                easeFactor = 2.4f,
                intervalDays = 4,
                repetitions = 2,
                nextReviewAt = 5000L,
                lapseCount = 1,
                isFavorite = true
            ),
            Flashcard(
                id = 2L,
                labelId = 1L,
                front = "Symbol for Sodium?",
                back = "Na",
                hint = "   "
            )
        )

        val encoded = BackupJsonCodec.encode(listOf(label to cards))
        assertTrue(encoded.contains("\"hint\": \"From Latin 'aurum'.\""))
        val parsed = BackupJsonCodec.parse(encoded)
        assertTrue(parsed is BackupParseResult.Success)
        val payload = (parsed as BackupParseResult.Success).payload
        assertTrue(payload.warnings.isEmpty())
        assertEquals(1, payload.labels.size)
        val parsedCards = payload.labels.first().cards
        assertEquals(2, parsedCards.size)
        assertEquals("From Latin 'aurum'.", parsedCards[0].hint)
        assertEquals(CardStatus.LEARNING, parsedCards[0].status)
        assertTrue(parsedCards[0].isFavorite)
        assertNull(parsedCards[1].hint)
    }

    @Test
    fun `parse remains backward compatible without hint or optional fields`() {
        val legacyJson = """
            {
              "version": 1,
              "labels": [
                {
                  "name": "History",
                  "cards": [
                    { "front": "Year the printing press debuted?", "back": "Around 1440" }
                  ]
                }
              ]
            }
        """.trimIndent()

        val result = BackupJsonCodec.parse(legacyJson)
        assertTrue(result is BackupParseResult.Success)
        val payload = (result as BackupParseResult.Success).payload
        assertTrue(payload.warnings.isEmpty())
        val card = payload.labels.single().cards.single()
        assertNull(card.hint)
        assertEquals(CardStatus.NEW, card.status)
        assertEquals(2.5f, card.easeFactor)
        assertEquals(0, card.reviewCount)
    }

    @Test
    fun `parse surfaces warnings for unknown keys and unknown label color or icon values`() {
        val jsonWithExtras = """
            {
              "version": 1,
              "exportedBy": "notes-tool",
              "labels": [
                {
                  "name": "Physics",
                  "color": "neon_rainbow",
                  "icon": "nonexistent_icon",
                  "customTag": "semester1",
                  "cards": [
                    {
                      "front": "Unit of force?",
                      "back": "Newton",
                      "difficultyTag": "easy"
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val result = BackupJsonCodec.parse(jsonWithExtras)
        assertTrue(result is BackupParseResult.Success)
        val payload = (result as BackupParseResult.Success).payload
        val warnings = payload.warnings
        assertTrue(warnings.any { it.contains("exportedBy") })
        assertTrue(warnings.any { it.contains("customTag") })
        assertTrue(warnings.any { it.contains("difficultyTag") })
        assertTrue(warnings.any { it.contains("neon_rainbow") })
        assertTrue(warnings.any { it.contains("nonexistent_icon") })
        assertEquals("teal", payload.labels.single().color)
        assertEquals("menu_book", payload.labels.single().icon)
    }

    @Test
    fun `parse gives clear pinpointed errors for common invalid inputs`() {
        val empty = BackupJsonCodec.parse("   ")
        assertTrue(empty is BackupParseResult.Error)
        assertTrue((empty as BackupParseResult.Error).message.contains("empty", ignoreCase = true))

        val fenced = BackupJsonCodec.parse("```json\n{\"version\":1,\"labels\":[]}\n```")
        assertTrue(fenced is BackupParseResult.Error)
        assertTrue((fenced as BackupParseResult.Error).message.contains("```"))

        val wrongVersion = BackupJsonCodec.parse("""{"version": 2, "labels": []}""")
        assertTrue(wrongVersion is BackupParseResult.Error)
        assertTrue((wrongVersion as BackupParseResult.Error).message.contains("2"))

        val wrongRootKey = BackupJsonCodec.parse("""{"version": 1, "decks": []}""")
        assertTrue(wrongRootKey is BackupParseResult.Error)
        assertTrue((wrongRootKey as BackupParseResult.Error).message.contains("labels"))

        val missingBack = BackupJsonCodec.parse(
            """{"version":1,"labels":[{"name":"Bio","cards":[{"front":"ATP?"}]}]}"""
        )
        assertTrue(missingBack is BackupParseResult.Error)
        assertTrue((missingBack as BackupParseResult.Error).message.contains("back"))
        assertTrue(missingBack.message.contains("Bio"))

        val nonStringHint = BackupJsonCodec.parse(
            """{"version":1,"labels":[{"name":"Bio","cards":[{"front":"ATP?","back":"Energy","hint":42}]}]}"""
        )
        assertTrue(nonStringHint is BackupParseResult.Error)
        assertTrue((nonStringHint as BackupParseResult.Error).message.contains("hint"))
    }

    @Test
    fun `built in documentation samples match parser expectations`() {
        val validResult = BackupJsonCodec.parse(BackupJsonCodec.SAMPLE_VALID_JSON)
        assertTrue(validResult is BackupParseResult.Success)
        assertTrue((validResult as BackupParseResult.Success).payload.warnings.isEmpty())

        val invalidResult = BackupJsonCodec.parse(BackupJsonCodec.SAMPLE_INVALID_JSON)
        assertTrue(invalidResult is BackupParseResult.Error)

        val fixedResult = BackupJsonCodec.parse(BackupJsonCodec.SAMPLE_FIXED_JSON)
        assertTrue(fixedResult is BackupParseResult.Success)
        assertTrue((fixedResult as BackupParseResult.Success).payload.warnings.isEmpty())

        val advancedResult = BackupJsonCodec.parse(BackupJsonCodec.SAMPLE_ADVANCED_JSON)
        assertTrue(advancedResult is BackupParseResult.Success)
        val advancedPayload = (advancedResult as BackupParseResult.Success).payload
        assertTrue(advancedPayload.warnings.isEmpty())
        val firstCard = advancedPayload.labels.single().cards.first()
        assertEquals(2, firstCard.answers.size)
        assertEquals("Germany invaded Poland.", firstCard.answers[0])
        assertEquals("This invasion marked the beginning of World War II in Europe.", firstCard.answers[1])
    }

    @Test
    fun `encode and parse round trips multi-answer cards in original order and omits answers for single cards`() {
        val label = Label(id = 1L, name = "History", createdAt = 1000L)
        val orderedAnswers = listOf(
            "Germany invaded Poland.",
            "This invasion marked the beginning of World War II in Europe."
        )
        val cards = listOf(
            Flashcard(
                id = 1L,
                labelId = 1L,
                front = "What happened on 1 September 1939?",
                back = orderedAnswers.joinToString("\n"),
                answersJson = Flashcard.encodeAnswersJson(orderedAnswers)
            ),
            Flashcard(
                id = 2L,
                labelId = 1L,
                front = "Capital of France?",
                back = "Paris"
            )
        )

        val encoded = BackupJsonCodec.encode(listOf(label to cards))
        assertTrue(encoded.contains("\"answers\""))

        val parsed = BackupJsonCodec.parse(encoded)
        assertTrue(parsed is BackupParseResult.Success)
        val parsedCards = (parsed as BackupParseResult.Success).payload.labels.single().cards
        assertEquals(orderedAnswers, parsedCards[0].answers)
        assertEquals(orderedAnswers.joinToString("\n"), parsedCards[0].back)
        assertTrue(parsedCards[1].answers.isEmpty())
        assertEquals("Paris", parsedCards[1].back)

        // Single-answer-only export must not contain "answers"
        val singleOnlyEncoded = BackupJsonCodec.encode(listOf(label to listOf(cards[1])))
        assertTrue(!singleOnlyEncoded.contains("\"answers\""))
    }

    @Test
    fun `parse validates answers arrays and rejects invalid or empty entries`() {
        val emptyAnswers = BackupJsonCodec.parse(
            """{"version":1,"labels":[{"name":"Hist","cards":[{"front":"Q","answers":[]}]}]}"""
        )
        assertTrue(emptyAnswers is BackupParseResult.Error)
        assertTrue((emptyAnswers as BackupParseResult.Error).message.contains("answers"))

        val nonArrayAnswers = BackupJsonCodec.parse(
            """{"version":1,"labels":[{"name":"Hist","cards":[{"front":"Q","answers":"not an array"}]}]}"""
        )
        assertTrue(nonArrayAnswers is BackupParseResult.Error)
        assertTrue((nonArrayAnswers as BackupParseResult.Error).message.contains("answers"))

        val blankItem = BackupJsonCodec.parse(
            """{"version":1,"labels":[{"name":"Hist","cards":[{"front":"Q","answers":["Valid","   "]}]}]}"""
        )
        assertTrue(blankItem is BackupParseResult.Error)
        assertTrue((blankItem as BackupParseResult.Error).message.contains("answers[1]"))

        val nonStringItem = BackupJsonCodec.parse(
            """{"version":1,"labels":[{"name":"Hist","cards":[{"front":"Q","answers":["Valid",42]}]}]}"""
        )
        assertTrue(nonStringItem is BackupParseResult.Error)
        assertTrue((nonStringItem as BackupParseResult.Error).message.contains("answers[1]"))

        val missingBoth = BackupJsonCodec.parse(
            """{"version":1,"labels":[{"name":"Hist","cards":[{"front":"Q"}]}]}"""
        )
        assertTrue(missingBoth is BackupParseResult.Error)
        assertTrue((missingBoth as BackupParseResult.Error).message.contains("back"))
        assertTrue(missingBoth.message.contains("answers"))

        val singleAnswerArray = BackupJsonCodec.parse(
            """{"version":1,"labels":[{"name":"Hist","cards":[{"front":"Q","answers":["Only one"]}]}]}"""
        )
        assertTrue(singleAnswerArray is BackupParseResult.Success)
        val singleCard = (singleAnswerArray as BackupParseResult.Success).payload.labels.single().cards.single()
        assertEquals("Only one", singleCard.back)
        assertTrue(singleCard.answers.isEmpty())
    }

    @Test
    fun `external ai prompt includes schema rules topic and optional hint instruction`() {
        val withHints = BackupJsonCodec.buildExternalAiPrompt(
            topicHint = "Organic Chemistry",
            cardCountHint = "20",
            includeHints = true
        )
        assertTrue(withHints.contains("\"version\": 1"))
        assertTrue(withHints.contains("\"labels\""))
        assertTrue(withHints.contains("Organic Chemistry"))
        assertTrue(withHints.contains("20"))
        assertTrue(withHints.contains("\"hint\":"))

        val withoutHints = BackupJsonCodec.buildExternalAiPrompt(includeHints = false)
        assertTrue(withoutHints.contains("Omit the \"hint\" field"))
    }

    @Test
    fun `import preview counts duplicates accurately across all target modes`() {
        val existingBio = Label(id = 10L, name = "Biology", createdAt = 100L)
        val payload = BackupPayload(
            version = 1,
            labels = listOf(
                BackupLabel(
                    name = "biology",
                    cards = listOf(
                        BackupCard(front = "ATP", back = "Energy"),
                        BackupCard(front = "ATP", back = "Duplicate within file"),
                        BackupCard(front = "Ribosome", back = "Protein synthesis")
                    )
                ),
                BackupLabel(
                    name = "Chemistry",
                    cards = listOf(
                        BackupCard(front = "ATP", back = "Adenosine triphosphate")
                    )
                )
            )
        )

        val preview = ImportPreviewState(
            fileName = "cards.json",
            payload = payload,
            existingLabels = listOf(existingBio),
            existingFrontsByLabelId = mapOf(10L to setOf("atp")),
            labelIdByLowerName = mapOf("biology" to 10L)
        )

        assertEquals(4, preview.totalCards)
        // MatchFromFile: biology -> existing id 10 (both "ATP" match existing -> 2 dupes); Chemistry -> new (0 dupes)
        assertEquals(2, preview.countDuplicates(ImportTargetMode.MatchFromFile))
        // ExistingDeck(10): all 4 go into Biology (3 "ATP" match -> 3 dupes)
        assertEquals(3, preview.countDuplicates(ImportTargetMode.ExistingDeck(10L)))
        // SingleNewDeck: all 4 go into one fresh deck (2nd & 3rd "ATP" are dupes -> 2 dupes)
        assertEquals(2, preview.countDuplicates(ImportTargetMode.SingleNewDeck("Combined")))
    }
}
