package com.example.data

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

data class BackupCard(
    val front: String,
    val back: String,
    val hint: String? = null,
    val status: CardStatus = CardStatus.NEW,
    val reviewCount: Int = 0,
    val lastReviewedAt: Long? = null,
    val easeFactor: Float = 2.5f,
    val intervalDays: Int = 0,
    val repetitions: Int = 0,
    val nextReviewAt: Long = 0L,
    val lapseCount: Int = 0,
    val isFavorite: Boolean = false
)

data class BackupLabel(
    val name: String,
    val cards: List<BackupCard>
)

data class BackupPayload(
    val version: Int,
    val labels: List<BackupLabel>,
    val warnings: List<String> = emptyList()
)

sealed interface BackupParseResult {
    data class Success(val payload: BackupPayload) : BackupParseResult
    data class Error(val message: String) : BackupParseResult
}

enum class DuplicateImportMode {
    SKIP,
    IMPORT_ANYWAY
}

data class ImportSummary(
    val labelsCreated: Int,
    val cardsImported: Int,
    val duplicatesSkipped: Int,
    val hintsImported: Int = 0
)

data class JsonSchemaFieldDoc(
    val path: String,
    val type: String,
    val required: Boolean,
    val defaultValue: String,
    val description: String
)

/**
 * Encodes and strictly validates FlipDeck JSON backups (format version 1).
 * Extra progress, hint, spaced-repetition, and favorite fields are exported when present
 * and optional on import. Unknown fields are surfaced as warnings instead of silently dropped.
 */
object BackupJsonCodec {

    const val SUPPORTED_VERSION = 1

    private val ROOT_KEYS = setOf("version", "labels")
    private val LABEL_KEYS = setOf("name", "cards")
    private val CARD_KEYS = setOf(
        "front",
        "back",
        "hint",
        "status",
        "reviewCount",
        "lastReviewedAt",
        "easeFactor",
        "intervalDays",
        "repetitions",
        "nextReviewAt",
        "lapseCount",
        "isFavorite"
    )

    val SCHEMA_FIELDS: List<JsonSchemaFieldDoc> = listOf(
        JsonSchemaFieldDoc(
            path = "version",
            type = "Integer",
            required = true,
            defaultValue = "1",
            description = "Format version number. Must be exactly 1."
        ),
        JsonSchemaFieldDoc(
            path = "labels",
            type = "Array<Object>",
            required = true,
            defaultValue = "[]",
            description = "List of decks (labels) to import. Each object represents one deck."
        ),
        JsonSchemaFieldDoc(
            path = "labels[].name",
            type = "String",
            required = true,
            defaultValue = "—",
            description = "Non-empty name of the deck (e.g. \"Biology — Cells\")."
        ),
        JsonSchemaFieldDoc(
            path = "labels[].cards",
            type = "Array<Object>",
            required = true,
            defaultValue = "[]",
            description = "List of flashcards belonging to that deck."
        ),
        JsonSchemaFieldDoc(
            path = "cards[].front",
            type = "String",
            required = true,
            defaultValue = "—",
            description = "Question, term, or prompt shown before flipping. Must be non-empty."
        ),
        JsonSchemaFieldDoc(
            path = "cards[].back",
            type = "String",
            required = true,
            defaultValue = "—",
            description = "Answer or explanation shown after flipping. Must be non-empty."
        ),
        JsonSchemaFieldDoc(
            path = "cards[].hint",
            type = "String or null",
            required = false,
            defaultValue = "null",
            description = "Optional clue hidden behind \"Show Hint\" during study. Omit or use null when not needed."
        ),
        JsonSchemaFieldDoc(
            path = "cards[].status",
            type = "String",
            required = false,
            defaultValue = "\"new\"",
            description = "Card learning state: \"new\", \"learning\", or \"known\"."
        ),
        JsonSchemaFieldDoc(
            path = "cards[].reviewCount",
            type = "Integer >= 0",
            required = false,
            defaultValue = "0",
            description = "Total number of times the card has been reviewed."
        ),
        JsonSchemaFieldDoc(
            path = "cards[].lastReviewedAt",
            type = "Integer (ms) or null",
            required = false,
            defaultValue = "null",
            description = "Unix epoch timestamp in milliseconds of the last review, or null."
        ),
        JsonSchemaFieldDoc(
            path = "cards[].easeFactor",
            type = "Number (1.0–5.0)",
            required = false,
            defaultValue = "2.5",
            description = "SM-2 spaced-repetition ease multiplier."
        ),
        JsonSchemaFieldDoc(
            path = "cards[].intervalDays",
            type = "Integer >= 0",
            required = false,
            defaultValue = "0",
            description = "Current SM-2 interval length in days."
        ),
        JsonSchemaFieldDoc(
            path = "cards[].repetitions",
            type = "Integer >= 0",
            required = false,
            defaultValue = "0",
            description = "Consecutive successful review count."
        ),
        JsonSchemaFieldDoc(
            path = "cards[].nextReviewAt",
            type = "Integer (ms) >= 0",
            required = false,
            defaultValue = "0",
            description = "Unix epoch timestamp in milliseconds when the card is next due (0 = due now)."
        ),
        JsonSchemaFieldDoc(
            path = "cards[].lapseCount",
            type = "Integer >= 0",
            required = false,
            defaultValue = "0",
            description = "How many times the card was missed (rated Again)."
        ),
        JsonSchemaFieldDoc(
            path = "cards[].isFavorite",
            type = "Boolean",
            required = false,
            defaultValue = "false",
            description = "Whether the card is starred as a favorite."
        )
    )

    val SAMPLE_VALID_JSON: String = """
        {
          "version": 1,
          "labels": [
            {
              "name": "Biology — Cell Basics",
              "cards": [
                {
                  "front": "Which organelle generates most of a cell's ATP?",
                  "back": "The mitochondrion, through cellular respiration.",
                  "hint": "Often nicknamed the powerhouse of the cell."
                },
                {
                  "front": "What is the role of ribosomes?",
                  "back": "They synthesize proteins by translating mRNA.",
                  "hint": "Found freely in the cytoplasm or on rough ER.",
                  "isFavorite": true
                }
              ]
            },
            {
              "name": "Spanish — Everyday Phrases",
              "cards": [
                {
                  "front": "Buenos días",
                  "back": "Good morning",
                  "hint": "Literally: good days."
                },
                {
                  "front": "Muchas gracias",
                  "back": "Thank you very much"
                }
              ]
            }
          ]
        }
    """.trimIndent()

    val SAMPLE_INVALID_JSON: String = """
        {
          "version": 2,
          "decks": [
            {
              "title": "Biology",
              "cards": [
                {
                  "front": "What is mitosis?",
                  "hint": 123
                }
              ]
            }
          ]
        }
    """.trimIndent()

    val SAMPLE_FIXED_JSON: String = """
        {
          "version": 1,
          "labels": [
            {
              "name": "Biology",
              "cards": [
                {
                  "front": "What is mitosis?",
                  "back": "Cell division producing two genetically identical daughter cells.",
                  "hint": "Think of growth and tissue repair."
                }
              ]
            }
          ]
        }
    """.trimIndent()

    val COMMON_MISTAKES: List<Pair<String, String>> = listOf(
        "Using \"decks\" or \"title\" instead of \"labels\" and \"name\"" to
            "FlipDeck expects a top-level \"labels\" array where each deck uses \"name\" and \"cards\".",
        "Omitting \"version\": 1 or quoting it as \"1\"" to
            "Always include \"version\": 1 as a number (not text).",
        "Leaving out \"back\" or using blank text" to
            "Every card must have non-empty strings for both \"front\" and \"back\".",
        "Trailing commas or smart quotes from rich-text editors" to
            "Standard JSON allows straight double quotes (\") only and forbids trailing commas after the last item.",
        "Saving markdown fences (```json) inside the file" to
            "When copying from an external AI, save only the raw JSON starting with { and ending with }."
    )

    fun buildExternalAiPrompt(
        topicHint: String = "",
        cardCountHint: String = "10–15",
        includeHints: Boolean = true
    ): String {
        val topicLine = if (topicHint.isBlank()) {
            "Use the study notes or material I paste below."
        } else {
            "Focus on the topic: \"${topicHint.trim()}\" (and any notes I paste below)."
        }
        val hintRule = if (includeHints) {
            "- Include a short optional \"hint\" string on cards where a subtle clue helps recall without giving away the answer."
        } else {
            "- Omit the \"hint\" field unless specifically helpful."
        }
        return """
You are a flashcard generator creating a valid JSON file for the FlipDeck Android app.
$topicLine

Return ONLY raw, valid JSON (no markdown code fences, no commentary before or after).
Use this exact schema (format version 1):
{
  "version": 1,
  "labels": [
    {
      "name": "Deck Name",
      "cards": [
        {
          "front": "Clear, focused question or term",
          "back": "Concise, accurate answer"${if (includeHints) ",\n          \"hint\": \"Optional subtle clue that does not reveal the answer\"" else ""}
        }
      ]
    }
  ]
}

Rules:
- "version" MUST be the integer 1.
- Top-level key MUST be "labels" (an array of deck objects).
- Each deck object MUST have "name" (non-empty string) and "cards" (array of card objects).
- Each card object MUST have non-empty strings for "front" and "back".
$hintRule
- Create about $cardCountHint high-quality flashcards grouped logically into 1 or more decks.
- Optional fields (omit if unsure): "status" ("new" | "learning" | "known"), "isFavorite" (true/false).
- Do NOT include extra unknown keys, trailing commas, comments, or explanations.
- Verify the output is strict, valid UTF-8 JSON before replying.

Here is my study material:
[Paste your notes, textbook excerpt, or topic details here]
        """.trimIndent()
    }

    fun encode(labelsWithCards: List<Pair<Label, List<Flashcard>>>): String {
        val root = JSONObject()
        root.put("version", SUPPORTED_VERSION)

        val labelsArray = JSONArray()
        for ((label, cards) in labelsWithCards) {
            val labelObj = JSONObject()
            labelObj.put("name", label.name)

            val cardsArray = JSONArray()
            for (card in cards) {
                val cardObj = JSONObject()
                cardObj.put("front", card.front)
                cardObj.put("back", card.back)
                val cleanHint = card.hint?.trim()
                if (!cleanHint.isNullOrEmpty()) {
                    cardObj.put("hint", cleanHint)
                }
                cardObj.put("status", card.cardStatus.value)
                cardObj.put("reviewCount", card.reviewCount)
                if (card.lastReviewedAt != null) {
                    cardObj.put("lastReviewedAt", card.lastReviewedAt)
                }
                cardObj.put("easeFactor", card.easeFactor.toDouble())
                cardObj.put("intervalDays", card.intervalDays)
                cardObj.put("repetitions", card.repetitions)
                cardObj.put("nextReviewAt", card.nextReviewAt)
                cardObj.put("lapseCount", card.lapseCount)
                cardObj.put("isFavorite", card.isFavorite)
                cardsArray.put(cardObj)
            }

            labelObj.put("cards", cardsArray)
            labelsArray.put(labelObj)
        }

        root.put("labels", labelsArray)
        return root.toString(2)
    }

    fun parse(rawJson: String): BackupParseResult {
        val trimmed = rawJson.trim().removePrefix("\uFEFF")
        if (trimmed.isEmpty()) {
            return BackupParseResult.Error("The selected file is empty. Choose a FlipDeck JSON file containing {\"version\": 1, \"labels\": [...]}.")
        }
        if (trimmed.startsWith("```")) {
            return BackupParseResult.Error(
                "Markdown code fences (```json) were found. Remove the ``` lines so the file starts with { and ends with }."
            )
        }

        val root = try {
            JSONObject(trimmed)
        } catch (e: JSONException) {
            val detail = e.message?.take(120)?.let { " Details: $it" } ?: ""
            return BackupParseResult.Error("This file is not valid JSON. Check for missing quotes, commas, or brackets.$detail")
        }

        val warnings = mutableListOf<String>()
        collectUnknownKeys(root, ROOT_KEYS, "root object", warnings)

        if (!root.has("version")) {
            return BackupParseResult.Error("Missing required field \"version\" at root. Add \"version\": 1.")
        }
        val version = parseStrictInt(root.opt("version"))
            ?: return BackupParseResult.Error("Field \"version\" must be the integer 1 (not text or decimal).")
        if (version != SUPPORTED_VERSION) {
            return BackupParseResult.Error("Unsupported \"version\": $version. FlipDeck currently supports \"version\": 1.")
        }

        if (!root.has("labels")) {
            return BackupParseResult.Error("Missing required array \"labels\" at root. (Note: use \"labels\", not \"decks\".)")
        }
        val labelsArray = root.optJSONArray("labels")
            ?: return BackupParseResult.Error("Field \"labels\" must be a JSON array [...].")

        val parsedLabels = mutableListOf<BackupLabel>()
        for (i in 0 until labelsArray.length()) {
            val labelObj = labelsArray.optJSONObject(i)
                ?: return BackupParseResult.Error("Deck at labels[$i] must be a JSON object {...}.")

            val labelName = labelObj.optStringStrict("name")?.trim()
            if (labelName.isNullOrEmpty()) {
                return BackupParseResult.Error(
                    "Deck at labels[$i] is missing a non-empty string \"name\" field."
                )
            }

            collectUnknownKeys(labelObj, LABEL_KEYS, "deck \"$labelName\"", warnings)

            if (!labelObj.has("cards")) {
                return BackupParseResult.Error("Deck \"$labelName\" is missing the required \"cards\" array.")
            }
            val cardsArray = labelObj.optJSONArray("cards")
                ?: return BackupParseResult.Error("Field \"cards\" in deck \"$labelName\" must be a JSON array [...].")

            val parsedCards = mutableListOf<BackupCard>()
            for (j in 0 until cardsArray.length()) {
                val cardLocation = "card #${j + 1} in deck \"$labelName\""
                val cardObj = cardsArray.optJSONObject(j)
                    ?: return BackupParseResult.Error("$cardLocation must be a JSON object {...}.")

                collectUnknownKeys(cardObj, CARD_KEYS, cardLocation, warnings)

                val front = cardObj.optStringStrict("front")?.trim()
                if (front.isNullOrEmpty()) {
                    return BackupParseResult.Error(
                        "Missing or invalid \"front\" string in $cardLocation."
                    )
                }

                val back = cardObj.optStringStrict("back")?.trim()
                if (back.isNullOrEmpty()) {
                    return BackupParseResult.Error(
                        "Missing or invalid \"back\" string in $cardLocation."
                    )
                }

                val hintResult = parseOptionalString(cardObj, "hint")
                if (!hintResult.valid) {
                    return BackupParseResult.Error(
                        "Invalid \"hint\" in $cardLocation. Expected a string or null."
                    )
                }

                val status = parseOptionalStatus(cardObj)
                    ?: return BackupParseResult.Error(
                        "Invalid \"status\" in $cardLocation. Use \"new\", \"learning\", or \"known\"."
                    )

                val reviewCount = parseOptionalNonNegInt(cardObj, "reviewCount", 0)
                    ?: return BackupParseResult.Error(
                        "Invalid \"reviewCount\" in $cardLocation. Expected a non-negative integer."
                    )

                val lastReviewedAtResult = parseOptionalTimestamp(cardObj, "lastReviewedAt")
                if (!lastReviewedAtResult.valid) {
                    return BackupParseResult.Error(
                        "Invalid \"lastReviewedAt\" in $cardLocation. Expected epoch milliseconds (integer >= 0) or null."
                    )
                }

                val easeFactor = parseOptionalEaseFactor(cardObj)
                    ?: return BackupParseResult.Error(
                        "Invalid \"easeFactor\" in $cardLocation. Expected a number between 1.0 and 5.0."
                    )

                val intervalDays = parseOptionalNonNegInt(cardObj, "intervalDays", 0)
                    ?: return BackupParseResult.Error(
                        "Invalid \"intervalDays\" in $cardLocation. Expected a non-negative integer."
                    )

                val repetitions = parseOptionalNonNegInt(cardObj, "repetitions", 0)
                    ?: return BackupParseResult.Error(
                        "Invalid \"repetitions\" in $cardLocation. Expected a non-negative integer."
                    )

                val nextReviewAtResult = parseOptionalTimestamp(cardObj, "nextReviewAt")
                if (!nextReviewAtResult.valid) {
                    return BackupParseResult.Error(
                        "Invalid \"nextReviewAt\" in $cardLocation. Expected epoch milliseconds (integer >= 0) or null."
                    )
                }

                val lapseCount = parseOptionalNonNegInt(cardObj, "lapseCount", 0)
                    ?: return BackupParseResult.Error(
                        "Invalid \"lapseCount\" in $cardLocation. Expected a non-negative integer."
                    )

                val isFavorite = parseOptionalBoolean(cardObj, "isFavorite")
                    ?: return BackupParseResult.Error(
                        "Invalid \"isFavorite\" in $cardLocation. Expected true or false."
                    )

                parsedCards.add(
                    BackupCard(
                        front = front,
                        back = back,
                        hint = hintResult.value?.trim()?.takeIf { it.isNotEmpty() },
                        status = status,
                        reviewCount = reviewCount,
                        lastReviewedAt = lastReviewedAtResult.value,
                        easeFactor = easeFactor,
                        intervalDays = intervalDays,
                        repetitions = repetitions,
                        nextReviewAt = nextReviewAtResult.value ?: 0L,
                        lapseCount = lapseCount,
                        isFavorite = isFavorite
                    )
                )
            }

            parsedLabels.add(BackupLabel(name = labelName, cards = parsedCards))
        }

        return BackupParseResult.Success(
            BackupPayload(
                version = SUPPORTED_VERSION,
                labels = parsedLabels,
                warnings = warnings
            )
        )
    }

    private fun collectUnknownKeys(
        obj: JSONObject,
        allowed: Set<String>,
        location: String,
        warnings: MutableList<String>
    ) {
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            if (key !in allowed) {
                warnings.add("Unknown field \"$key\" in $location will not be imported.")
            }
        }
    }

    private fun JSONObject.optStringStrict(key: String): String? {
        if (!has(key) || isNull(key)) return null
        return opt(key) as? String
    }

    private data class OptionalStringResult(val valid: Boolean, val value: String?)

    private fun parseOptionalString(obj: JSONObject, key: String): OptionalStringResult {
        if (!obj.has(key) || obj.isNull(key)) {
            return OptionalStringResult(valid = true, value = null)
        }
        val raw = obj.opt(key)
        return if (raw is String) {
            OptionalStringResult(valid = true, value = raw)
        } else {
            OptionalStringResult(valid = false, value = null)
        }
    }

    private fun parseStrictInt(value: Any?): Int? {
        return when (value) {
            is Int -> value
            is Long -> if (value in Int.MIN_VALUE..Int.MAX_VALUE) value.toInt() else null
            else -> null
        }
    }

    private fun parseOptionalStatus(obj: JSONObject): CardStatus? {
        if (!obj.has("status") || obj.isNull("status")) return CardStatus.NEW
        val raw = obj.opt("status") as? String ?: return null
        val normalized = raw.trim().lowercase()
        return CardStatus.entries.firstOrNull { it.value == normalized }
    }

    private fun parseOptionalNonNegInt(obj: JSONObject, key: String, defaultValue: Int): Int? {
        if (!obj.has(key) || obj.isNull(key)) return defaultValue
        val parsed = parseStrictInt(obj.opt(key)) ?: return null
        return if (parsed >= 0) parsed else null
    }

    private fun parseOptionalEaseFactor(obj: JSONObject): Float? {
        if (!obj.has("easeFactor") || obj.isNull("easeFactor")) return 2.5f
        val parsed = when (val raw = obj.opt("easeFactor")) {
            is Number -> raw.toFloat()
            else -> return null
        }
        return if (parsed.isFinite() && parsed >= 1.0f && parsed <= 5.0f) parsed else null
    }

    private fun parseOptionalBoolean(obj: JSONObject, key: String): Boolean? {
        if (!obj.has(key) || obj.isNull(key)) return false
        return obj.opt(key) as? Boolean
    }

    private data class OptionalLongResult(val valid: Boolean, val value: Long?)

    private fun parseOptionalTimestamp(obj: JSONObject, key: String): OptionalLongResult {
        if (!obj.has(key) || obj.isNull(key)) {
            return OptionalLongResult(valid = true, value = null)
        }
        return when (val raw = obj.opt(key)) {
            is Int -> if (raw >= 0) OptionalLongResult(true, raw.toLong()) else OptionalLongResult(false, null)
            is Long -> if (raw >= 0L) OptionalLongResult(true, raw) else OptionalLongResult(false, null)
            else -> OptionalLongResult(false, null)
        }
    }
}
