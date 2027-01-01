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
    val isFavorite: Boolean = false,
    val answers: List<String> = emptyList()
)

data class BackupFolder(
    val name: String,
    val cards: List<BackupCard> = emptyList(),
    val folders: List<BackupFolder> = emptyList()
) {
    val totalCardCount: Int
        get() = cards.size + folders.sumOf { it.totalCardCount }

    val totalFolderCount: Int
        get() = folders.size + folders.sumOf { it.totalFolderCount }
}

data class BackupLabel(
    val name: String,
    val cards: List<BackupCard> = emptyList(),
    val color: String? = null,
    val icon: String? = null,
    val folders: List<BackupFolder> = emptyList()
) {
    val totalCardCount: Int
        get() = cards.size + folders.sumOf { it.totalCardCount }

    val totalFolderCount: Int
        get() = folders.size + folders.sumOf { it.totalFolderCount }
}

enum class ExportScope(
    val key: String,
    val includeLabels: Boolean,
    val includeProgress: Boolean,
    val includeSettings: Boolean
) {
    ALL("all", includeLabels = true, includeProgress = true, includeSettings = true),
    PROGRESS("progress", includeLabels = true, includeProgress = true, includeSettings = false),
    DECKS("decks", includeLabels = true, includeProgress = false, includeSettings = false),
    SETTINGS("settings", includeLabels = false, includeProgress = false, includeSettings = true)
}

data class BackupSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val amoledBlackEnabled: Boolean = false,
    val curatedThemeKey: String = "",
    val shuffleEnabled: Boolean = false,
    val cardsPerSession: Int = 20,
    val dailyGoal: Int = 10,
    val weeklyGoal: Int = 50,
    val graceDayEnabled: Boolean = true,
    val remindersEnabled: Boolean = false,
    val reminderHour: Int = 19,
    val reminderMinute: Int = 0,
    val reverseFlashcardsEnabled: Boolean = false,
    val profileName: String = "",
    val advancedSettingsUnlocked: Boolean = false,
    val advancedAnalyticsEnabled: Boolean = false
) {
    companion object {
        fun fromAppSettings(settings: AppSettings): BackupSettings = BackupSettings(
            themeMode = settings.themeMode,
            amoledBlackEnabled = settings.amoledBlackEnabled,
            curatedThemeKey = settings.curatedThemeKey,
            shuffleEnabled = settings.shuffleEnabled,
            cardsPerSession = settings.cardsPerSession,
            dailyGoal = settings.dailyGoal,
            weeklyGoal = settings.weeklyGoal,
            graceDayEnabled = settings.graceDayEnabled,
            remindersEnabled = settings.remindersEnabled,
            reminderHour = settings.reminderHour,
            reminderMinute = settings.reminderMinute,
            reverseFlashcardsEnabled = settings.reverseFlashcardsEnabled,
            profileName = settings.profileName,
            advancedSettingsUnlocked = settings.advancedSettingsUnlocked,
            advancedAnalyticsEnabled = settings.advancedAnalyticsEnabled
        )
    }
}

data class BackupPayload(
    val version: Int,
    val labels: List<BackupLabel>,
    val warnings: List<String> = emptyList(),
    val settings: BackupSettings? = null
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
    val hintsImported: Int = 0,
    val multiAnswerCardsImported: Int = 0,
    val foldersCreated: Int = 0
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
 * Supports optional label colors & icons, unlimited recursive folders, advanced multi-answer
 * flashcards, hints, spaced-repetition fields, and favorite flags while remaining fully
 * backward-compatible with older version 1 files.
 */
object BackupJsonCodec {

    const val SUPPORTED_VERSION = 1
    private const val MAX_FOLDER_DEPTH = 64

    private val ROOT_KEYS = setOf("version", "labels", "settings")
    private val SETTINGS_KEYS = setOf(
        "themeMode",
        "amoledBlackEnabled",
        "curatedThemeKey",
        "shuffleEnabled",
        "cardsPerSession",
        "dailyGoal",
        "weeklyGoal",
        "graceDayEnabled",
        "remindersEnabled",
        "reminderHour",
        "reminderMinute",
        "reverseFlashcardsEnabled",
        "profileName",
        "advancedSettingsUnlocked",
        "advancedAnalyticsEnabled",
        // Legacy keys accepted silently for backward compatibility
        "accentColorKey",
        "surfaceStyleKey"
    )
    private val LABEL_KEYS = setOf("name", "color", "icon", "cards", "folders")
    private val FOLDER_KEYS = setOf("name", "cards", "folders")
    private val CARD_KEYS = setOf(
        "front",
        "back",
        "answers",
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
            description = "List of labels (subjects/decks) to import. Each object represents one label."
        ),
        JsonSchemaFieldDoc(
            path = "labels[].name",
            type = "String",
            required = true,
            defaultValue = "—",
            description = "Non-empty name of the label (e.g. \"History\")."
        ),
        JsonSchemaFieldDoc(
            path = "labels[].color",
            type = "String",
            required = false,
            defaultValue = "\"teal\"",
            description = "Optional color key used across Decks and Analytics: ${LabelStyleDefaults.COLOR_KEYS.joinToString(", ")}."
        ),
        JsonSchemaFieldDoc(
            path = "labels[].icon",
            type = "String",
            required = false,
            defaultValue = "\"menu_book\"",
            description = "Optional study icon key (e.g. account_balance, science, calculate, code, translate, medical_services, palette, music_note, gavel, school)."
        ),
        JsonSchemaFieldDoc(
            path = "labels[].cards",
            type = "Array<Object>",
            required = false,
            defaultValue = "[]",
            description = "Flashcards stored directly at the top level of the label. May be omitted when \"folders\" is provided."
        ),
        JsonSchemaFieldDoc(
            path = "labels[].folders",
            type = "Array<Object>",
            required = false,
            defaultValue = "[]",
            description = "Optional list of folders inside this label. Each folder can hold \"cards\" and nested \"folders\" recursively."
        ),
        JsonSchemaFieldDoc(
            path = "folders[].name",
            type = "String",
            required = true,
            defaultValue = "—",
            description = "Non-empty folder name (e.g. \"World War II\")."
        ),
        JsonSchemaFieldDoc(
            path = "folders[].cards",
            type = "Array<Object>",
            required = false,
            defaultValue = "[]",
            description = "Flashcards directly inside this folder."
        ),
        JsonSchemaFieldDoc(
            path = "folders[].folders",
            type = "Array<Object>",
            required = false,
            defaultValue = "[]",
            description = "Subfolders nested inside this folder. Repeat this structure for as many nested levels as needed."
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
            required = false,
            defaultValue = "Joined answers",
            description = "Single answer or explanation shown after flipping. Required unless a non-empty \"answers\" array is provided."
        ),
        JsonSchemaFieldDoc(
            path = "cards[].answers",
            type = "Array<String>",
            required = false,
            defaultValue = "omitted",
            description = "Optional ordered list of multiple answers for an advanced flashcard. Studied as one card with individual reveal tiles."
        ),
        JsonSchemaFieldDoc(
            path = "cards[].hint",
            type = "String or null",
            required = false,
            defaultValue = "null",
            description = "Optional clue hidden behind \"Show Hint\" during study."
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
              "name": "Biology",
              "color": "emerald",
              "icon": "biotech",
              "cards": [
                {
                  "front": "Which organelle generates most of a cell's ATP?",
                  "back": "The mitochondrion, through cellular respiration.",
                  "hint": "Often nicknamed the powerhouse of the cell."
                }
              ],
              "folders": [
                {
                  "name": "Cell Structure",
                  "cards": [
                    {
                      "front": "What is the role of ribosomes?",
                      "back": "They synthesize proteins by translating mRNA.",
                      "isFavorite": true
                    }
                  ]
                }
              ]
            }
          ]
        }
    """.trimIndent()

    val SAMPLE_NESTED_FOLDERS_JSON: String = """
        {
          "version": 1,
          "labels": [
            {
              "name": "History",
              "color": "amber",
              "icon": "account_balance",
              "cards": [],
              "folders": [
                {
                  "name": "20th Century",
                  "cards": [],
                  "folders": [
                    {
                      "name": "World War II",
                      "cards": [
                        {
                          "front": "What happened on 1 September 1939?",
                          "answers": [
                            "Germany invaded Poland.",
                            "This invasion marked the start of World War II in Europe."
                          ]
                        }
                      ]
                    }
                  ]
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
              "color": "emerald",
              "icon": "biotech",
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

    val SAMPLE_ADVANCED_JSON: String = """
        {
          "version": 1,
          "labels": [
            {
              "name": "World History",
              "color": "coral",
              "icon": "account_balance",
              "cards": [
                {
                  "front": "What happened on 1 September 1939?",
                  "answers": [
                    "Germany invaded Poland.",
                    "This invasion marked the beginning of World War II in Europe."
                  ]
                },
                {
                  "front": "Name the three main branches of a republic.",
                  "answers": [
                    "Executive",
                    "Legislative",
                    "Judicial"
                  ]
                }
              ]
            }
          ]
        }
    """.trimIndent()

    val COMMON_MISTAKES: List<Pair<String, String>> = listOf(
        "Using \"decks\" or \"title\" instead of \"labels\" and \"name\"" to
            "FlipDeck expects a top-level \"labels\" array where each label uses \"name\", optional \"color\"/\"icon\", and \"cards\" and/or \"folders\".",
        "Putting \"folder\": \"Name\" as a string instead of a \"folders\" array" to
            "To create folders or nested folders, add a \"folders\" array containing objects with \"name\", \"cards\", and optional child \"folders\".",
        "Omitting \"version\": 1 or quoting it as \"1\"" to
            "Always include \"version\": 1 as a number (not text).",
        "Leaving out both \"back\" and \"answers\", or using empty text" to
            "Every card must have a non-empty \"front\" and either a non-empty \"back\" string or a non-empty \"answers\" array of strings.",
        "Saving markdown fences (```json) inside the file" to
            "When copying from an external AI, save only the raw JSON starting with { and ending with }."
    )

    fun buildExternalAiPrompt(
        topicHint: String = "",
        cardCountHint: String = "10–15",
        includeHints: Boolean = true,
        includeFolders: Boolean = true,
        includeAdvancedAnswers: Boolean = true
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
        val folderRule = if (includeFolders) {
            """
            - Organize subtopics into "folders" inside each label, and nest subfolders inside "folders" whenever a chapter has smaller units.
            - Put cards belonging directly to a label in "labels[].cards", and cards belonging to a folder inside that folder's "cards" array.
            """.trimIndent()
        } else {
            "- Put all cards inside \"labels[].cards\" (folders are optional)."
        }
        val advancedRule = if (includeAdvancedAnswers) {
            "- For multi-part questions, use \"answers\": [\"First point.\", \"Second point.\"] instead of stuffing everything into \"back\". Each card remains ONE flashcard whose answers are revealed individually."
        } else {
            "- Use a single concise \"back\" string per card."
        }
        val foldersSnippet = if (includeFolders) {
            """,
      "folders": [
        {
          "name": "Chapter 1",
          "cards": [
            {
              "front": "Question inside Chapter 1",
              "back": "Concise answer"
            }
          ],
          "folders": [
            {
              "name": "Section 1.1",
              "cards": [
                {
                  "front": "Question inside nested subfolder",
                  ${if (includeAdvancedAnswers) "\"answers\": [\"Key point 1.\", \"Key point 2.\"]" else "\"back\": \"Concise answer\""}
                }
              ]
            }
          ]
        }
      ]"""
        } else {
            ""
        }

        return """
You are a flashcard generator creating a valid JSON file for the offline FlipDeck Android app.
$topicLine

Return ONLY raw, valid JSON (no markdown code fences, no commentary before or after).
Use this exact schema (format version 1):
{
  "version": 1,
  "labels": [
    {
      "name": "Subject Label Name",
      "color": "indigo",
      "icon": "school",
      "cards": [
        {
          "front": "Clear, focused question or term",
          "back": "Concise, accurate answer"${if (includeHints) ",\n          \"hint\": \"Optional subtle clue\"" else ""}
        }
      ]$foldersSnippet
    }
  ]
}

Rules:
- "version" MUST be the integer 1.
- Top-level key MUST be "labels" (an array of label objects).
- Each label can include optional "color" from: ${LabelStyleDefaults.COLOR_KEYS.joinToString(", ")}.
- Each label can include optional "icon" from study icons such as: account_balance (History), science (Science), biotech (Biology), calculate (Math), code (Coding), translate (Languages), menu_book (Reading), auto_stories (Literature), public (Geography), medical_services (Medicine), psychology (Psychology), gavel (Law), business_center (Business), trending_up (Economics), palette (Art), music_note (Music), school (School), engineering (Engineering), architecture (Architecture), bolt (Physics), eco (Ecology), lightbulb (Ideas).
$folderRule
$advancedRule
$hintRule
- Create about $cardCountHint high-quality flashcards grouped logically into labels and folders.
- Do NOT include unknown keys, trailing commas, smart quotes, comments, or explanations.
- Verify the output is strict, valid UTF-8 JSON before replying.

Here is my study material:
[Paste your notes, textbook excerpt, or topic details here]
        """.trimIndent()
    }

    fun encode(
        labelsWithCards: List<Pair<Label, List<Flashcard>>>,
        allFolders: List<Folder> = emptyList(),
        includeLabels: Boolean = true,
        includeProgress: Boolean = true,
        settings: BackupSettings? = null
    ): String {
        val root = JSONObject()
        root.put("version", SUPPORTED_VERSION)

        if (includeLabels) {
            val foldersByLabel = allFolders.groupBy { it.labelId }
            val labelsArray = JSONArray()

            for ((label, cards) in labelsWithCards) {
                val labelObj = JSONObject()
                labelObj.put("name", label.name)
                labelObj.put("color", LabelStyleDefaults.normalizeColorKey(label.colorKey))
                labelObj.put("icon", LabelStyleDefaults.normalizeIconKey(label.iconKey))

                val labelFolders = foldersByLabel[label.id].orEmpty()
                val validFolderIds = labelFolders.map { it.id }.toSet()
                val cardsByFolder = cards.groupBy { card ->
                    card.folderId?.takeIf { it in validFolderIds }
                }

                labelObj.put(
                    "cards",
                    encodeCardsArray(cardsByFolder[null].orEmpty(), includeProgress = includeProgress)
                )

                val childrenByParent = labelFolders.groupBy { folder ->
                    folder.parentFolderId?.takeIf { it in validFolderIds }
                }
                val topLevelFolders = childrenByParent[null].orEmpty()
                if (topLevelFolders.isNotEmpty()) {
                    labelObj.put(
                        "folders",
                        encodeFoldersArray(
                            topLevelFolders,
                            childrenByParent,
                            cardsByFolder,
                            depth = 0,
                            includeProgress = includeProgress
                        )
                    )
                }

                labelsArray.put(labelObj)
            }

            root.put("labels", labelsArray)
        }

        if (settings != null) {
            val settingsObj = JSONObject()
            settingsObj.put("themeMode", settings.themeMode.key)
            settingsObj.put("amoledBlackEnabled", settings.amoledBlackEnabled)
            settingsObj.put("curatedThemeKey", settings.curatedThemeKey)
            settingsObj.put("shuffleEnabled", settings.shuffleEnabled)
            settingsObj.put("cardsPerSession", settings.cardsPerSession)
            settingsObj.put("dailyGoal", settings.dailyGoal)
            settingsObj.put("weeklyGoal", settings.weeklyGoal)
            settingsObj.put("graceDayEnabled", settings.graceDayEnabled)
            settingsObj.put("remindersEnabled", settings.remindersEnabled)
            settingsObj.put("reminderHour", settings.reminderHour)
            settingsObj.put("reminderMinute", settings.reminderMinute)
            settingsObj.put("reverseFlashcardsEnabled", settings.reverseFlashcardsEnabled)
            settingsObj.put("profileName", settings.profileName)
            settingsObj.put("advancedSettingsUnlocked", settings.advancedSettingsUnlocked)
            settingsObj.put("advancedAnalyticsEnabled", settings.advancedAnalyticsEnabled)
            root.put("settings", settingsObj)
        }

        return root.toString(2)
    }

    private fun encodeFoldersArray(
        folders: List<Folder>,
        childrenByParent: Map<Long?, List<Folder>>,
        cardsByFolder: Map<Long?, List<Flashcard>>,
        depth: Int,
        includeProgress: Boolean
    ): JSONArray {
        val array = JSONArray()
        if (depth >= MAX_FOLDER_DEPTH) return array
        for (folder in folders.sortedBy { it.createdAt }) {
            val obj = JSONObject()
            obj.put("name", folder.name)
            obj.put(
                "cards",
                encodeCardsArray(cardsByFolder[folder.id].orEmpty(), includeProgress = includeProgress)
            )
            val subfolders = childrenByParent[folder.id].orEmpty()
            if (subfolders.isNotEmpty()) {
                obj.put(
                    "folders",
                    encodeFoldersArray(
                        subfolders,
                        childrenByParent,
                        cardsByFolder,
                        depth + 1,
                        includeProgress = includeProgress
                    )
                )
            }
            array.put(obj)
        }
        return array
    }

    private fun encodeCardsArray(
        cards: List<Flashcard>,
        includeProgress: Boolean = true
    ): JSONArray {
        val cardsArray = JSONArray()
        for (card in cards) {
            val cardObj = JSONObject()
            cardObj.put("front", card.front)
            val answers = card.answerList
            if (answers.size > 1) {
                cardObj.put("back", answers.joinToString("\n"))
                val answersArray = JSONArray()
                for (answer in answers) {
                    answersArray.put(answer)
                }
                cardObj.put("answers", answersArray)
            } else {
                cardObj.put("back", card.back)
            }
            val cleanHint = card.hint?.trim()
            if (!cleanHint.isNullOrEmpty()) {
                cardObj.put("hint", cleanHint)
            }
            if (includeProgress) {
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
            }
            cardObj.put("isFavorite", card.isFavorite)
            cardsArray.put(cardObj)
        }
        return cardsArray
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

        val hasSettings = root.has("settings") && !root.isNull("settings")
        val parsedSettings: BackupSettings? = if (hasSettings) {
            val settingsObj = root.optJSONObject("settings")
                ?: return BackupParseResult.Error("Field \"settings\" must be a JSON object {...}.")
            parseSettingsObject(settingsObj, warnings)
        } else {
            null
        }

        if (!root.has("labels") && parsedSettings == null) {
            return BackupParseResult.Error("Missing required array \"labels\" at root. (Note: use \"labels\", not \"decks\".)")
        }

        val parsedLabels = mutableListOf<BackupLabel>()
        if (root.has("labels") && !root.isNull("labels")) {
            val labelsArray = root.optJSONArray("labels")
                ?: return BackupParseResult.Error("Field \"labels\" must be a JSON array [...].")

            for (i in 0 until labelsArray.length()) {
                val labelObj = labelsArray.optJSONObject(i)
                    ?: return BackupParseResult.Error("Label at labels[$i] must be a JSON object {...}.")

                val labelName = labelObj.optStringStrict("name")?.trim()
                if (labelName.isNullOrEmpty()) {
                    return BackupParseResult.Error(
                        "Label at labels[$i] is missing a non-empty string \"name\" field."
                    )
                }

                collectUnknownKeys(labelObj, LABEL_KEYS, "label \"$labelName\"", warnings)

                val colorResult = parseOptionalString(labelObj, "color")
                if (!colorResult.valid) {
                    return BackupParseResult.Error("Invalid \"color\" in label \"$labelName\". Expected a string key.")
                }
                val resolvedColor = colorResult.value?.trim()?.takeIf { it.isNotEmpty() }?.let { raw ->
                    if (!LabelStyleDefaults.isKnownColorKey(raw)) {
                        warnings.add("Unknown color \"$raw\" on label \"$labelName\" will default to teal.")
                    }
                    LabelStyleDefaults.normalizeColorKey(raw)
                }

                val iconResult = parseOptionalString(labelObj, "icon")
                if (!iconResult.valid) {
                    return BackupParseResult.Error("Invalid \"icon\" in label \"$labelName\". Expected a string key.")
                }
                val resolvedIcon = iconResult.value?.trim()?.takeIf { it.isNotEmpty() }?.let { raw ->
                    if (!LabelStyleDefaults.isKnownIconKey(raw)) {
                        warnings.add("Unknown icon \"$raw\" on label \"$labelName\" will default to menu_book.")
                    }
                    LabelStyleDefaults.normalizeIconKey(raw)
                }

                if (!labelObj.has("cards") && !labelObj.has("folders")) {
                    return BackupParseResult.Error(
                        "Label \"$labelName\" is missing the \"cards\" (or \"folders\") array."
                    )
                }

                val cardsResult = if (labelObj.has("cards") && !labelObj.isNull("cards")) {
                    val cardsArray = labelObj.optJSONArray("cards")
                        ?: return BackupParseResult.Error("Field \"cards\" in label \"$labelName\" must be a JSON array [...].")
                    parseCardsArray(cardsArray, "deck \"$labelName\"", warnings)
                } else {
                    CardsParseResult.Success(emptyList())
                }
                if (cardsResult is CardsParseResult.Error) {
                    return BackupParseResult.Error(cardsResult.message)
                }

                val foldersResult = if (labelObj.has("folders") && !labelObj.isNull("folders")) {
                    val foldersArray = labelObj.optJSONArray("folders")
                        ?: return BackupParseResult.Error("Field \"folders\" in label \"$labelName\" must be a JSON array [...].")
                    parseFoldersArray(foldersArray, "label \"$labelName\"", depth = 1, warnings = warnings)
                } else {
                    FoldersParseResult.Success(emptyList())
                }
                if (foldersResult is FoldersParseResult.Error) {
                    return BackupParseResult.Error(foldersResult.message)
                }

                parsedLabels.add(
                    BackupLabel(
                        name = labelName,
                        cards = (cardsResult as CardsParseResult.Success).cards,
                        color = resolvedColor,
                        icon = resolvedIcon,
                        folders = (foldersResult as FoldersParseResult.Success).folders
                    )
                )
            }
        }

        return BackupParseResult.Success(
            BackupPayload(
                version = SUPPORTED_VERSION,
                labels = parsedLabels,
                warnings = warnings,
                settings = parsedSettings
            )
        )
    }

    private fun parseSettingsObject(
        obj: JSONObject,
        warnings: MutableList<String>
    ): BackupSettings {
        collectUnknownKeys(obj, SETTINGS_KEYS, "settings", warnings)
        return BackupSettings(
            themeMode = ThemeMode.fromKey(obj.optStringStrict("themeMode")),
            amoledBlackEnabled = parseOptionalBoolean(obj, "amoledBlackEnabled") ?: false,
            curatedThemeKey = obj.optStringStrict("curatedThemeKey").orEmpty(),
            shuffleEnabled = parseOptionalBoolean(obj, "shuffleEnabled") ?: false,
            cardsPerSession = (parseOptionalNonNegInt(obj, "cardsPerSession", 20) ?: 20).coerceAtLeast(0),
            dailyGoal = (parseOptionalNonNegInt(obj, "dailyGoal", 10) ?: 10).coerceAtLeast(1),
            weeklyGoal = (parseOptionalNonNegInt(obj, "weeklyGoal", 50) ?: 50).coerceAtLeast(5),
            graceDayEnabled = if (obj.has("graceDayEnabled") && !obj.isNull("graceDayEnabled")) {
                parseOptionalBoolean(obj, "graceDayEnabled") ?: true
            } else {
                true
            },
            remindersEnabled = parseOptionalBoolean(obj, "remindersEnabled") ?: false,
            reminderHour = (parseOptionalNonNegInt(obj, "reminderHour", 19) ?: 19).coerceIn(0, 23),
            reminderMinute = (parseOptionalNonNegInt(obj, "reminderMinute", 0) ?: 0).coerceIn(0, 59),
            reverseFlashcardsEnabled = parseOptionalBoolean(obj, "reverseFlashcardsEnabled") ?: false,
            profileName = obj.optStringStrict("profileName").orEmpty(),
            advancedSettingsUnlocked = parseOptionalBoolean(obj, "advancedSettingsUnlocked") ?: false,
            advancedAnalyticsEnabled = parseOptionalBoolean(obj, "advancedAnalyticsEnabled") ?: false
        )
    }

    private sealed interface CardsParseResult {
        data class Success(val cards: List<BackupCard>) : CardsParseResult
        data class Error(val message: String) : CardsParseResult
    }

    private sealed interface FoldersParseResult {
        data class Success(val folders: List<BackupFolder>) : FoldersParseResult
        data class Error(val message: String) : FoldersParseResult
    }

    private fun parseFoldersArray(
        foldersArray: JSONArray,
        parentLocation: String,
        depth: Int,
        warnings: MutableList<String>
    ): FoldersParseResult {
        if (depth > MAX_FOLDER_DEPTH) {
            return FoldersParseResult.Error(
                "Folder nesting exceeds maximum supported depth ($MAX_FOLDER_DEPTH) inside $parentLocation."
            )
        }
        val parsed = mutableListOf<BackupFolder>()
        for (i in 0 until foldersArray.length()) {
            val folderObj = foldersArray.optJSONObject(i)
                ?: return FoldersParseResult.Error("Folder #${i + 1} in $parentLocation must be a JSON object {...}.")

            val folderName = folderObj.optStringStrict("name")?.trim()
            if (folderName.isNullOrEmpty()) {
                return FoldersParseResult.Error("Folder #${i + 1} in $parentLocation is missing a non-empty string \"name\".")
            }

            val location = "$parentLocation / \"$folderName\""
            collectUnknownKeys(folderObj, FOLDER_KEYS, "folder $location", warnings)

            val cardsResult = if (folderObj.has("cards") && !folderObj.isNull("cards")) {
                val arr = folderObj.optJSONArray("cards")
                    ?: return FoldersParseResult.Error("Field \"cards\" in folder $location must be a JSON array [...].")
                parseCardsArray(arr, "folder $location", warnings)
            } else {
                CardsParseResult.Success(emptyList())
            }
            if (cardsResult is CardsParseResult.Error) {
                return FoldersParseResult.Error(cardsResult.message)
            }

            val childrenResult = if (folderObj.has("folders") && !folderObj.isNull("folders")) {
                val arr = folderObj.optJSONArray("folders")
                    ?: return FoldersParseResult.Error("Field \"folders\" in folder $location must be a JSON array [...].")
                parseFoldersArray(arr, location, depth + 1, warnings)
            } else {
                FoldersParseResult.Success(emptyList())
            }
            if (childrenResult is FoldersParseResult.Error) {
                return childrenResult
            }

            parsed.add(
                BackupFolder(
                    name = folderName,
                    cards = (cardsResult as CardsParseResult.Success).cards,
                    folders = (childrenResult as FoldersParseResult.Success).folders
                )
            )
        }
        return FoldersParseResult.Success(parsed)
    }

    private fun parseCardsArray(
        cardsArray: JSONArray,
        containerLocation: String,
        warnings: MutableList<String>
    ): CardsParseResult {
        val parsedCards = mutableListOf<BackupCard>()
        for (j in 0 until cardsArray.length()) {
            val cardLocation = "card #${j + 1} in $containerLocation"
            val cardObj = cardsArray.optJSONObject(j)
                ?: return CardsParseResult.Error("$cardLocation must be a JSON object {...}.")

            collectUnknownKeys(cardObj, CARD_KEYS, cardLocation, warnings)

            val front = cardObj.optStringStrict("front")?.trim()
            if (front.isNullOrEmpty()) {
                return CardsParseResult.Error("Missing or invalid \"front\" string in $cardLocation.")
            }

            val answersResult = parseOptionalAnswersArray(cardObj)
            if (!answersResult.valid) {
                return CardsParseResult.Error(
                    answersResult.errorMessage ?: "Invalid \"answers\" array in $cardLocation."
                )
            }

            val hasExplicitBack = cardObj.has("back") && !cardObj.isNull("back")
            val backValue = if (hasExplicitBack) {
                cardObj.optStringStrict("back")?.trim()?.takeIf { it.isNotEmpty() }
                    ?: return CardsParseResult.Error(
                        "Invalid \"back\" string in $cardLocation. Must be a non-empty string."
                    )
            } else {
                null
            }

            val parsedAnswers = answersResult.values
            if (parsedAnswers == null && backValue == null) {
                return CardsParseResult.Error(
                    "Missing \"back\" (or non-empty \"answers\" array) in $cardLocation."
                )
            }

            val resolvedBack = when {
                parsedAnswers != null -> parsedAnswers.joinToString("\n")
                else -> backValue!!
            }
            val resolvedMultiAnswers = if (parsedAnswers != null && parsedAnswers.size > 1) {
                parsedAnswers
            } else {
                emptyList()
            }

            val hintResult = parseOptionalString(cardObj, "hint")
            if (!hintResult.valid) {
                return CardsParseResult.Error("Invalid \"hint\" in $cardLocation. Expected a string or null.")
            }

            val status = parseOptionalStatus(cardObj)
                ?: return CardsParseResult.Error(
                    "Invalid \"status\" in $cardLocation. Use \"new\", \"learning\", or \"known\"."
                )

            val reviewCount = parseOptionalNonNegInt(cardObj, "reviewCount", 0)
                ?: return CardsParseResult.Error(
                    "Invalid \"reviewCount\" in $cardLocation. Expected a non-negative integer."
                )

            val lastReviewedAtResult = parseOptionalTimestamp(cardObj, "lastReviewedAt")
            if (!lastReviewedAtResult.valid) {
                return CardsParseResult.Error(
                    "Invalid \"lastReviewedAt\" in $cardLocation. Expected epoch milliseconds (integer >= 0) or null."
                )
            }

            val easeFactor = parseOptionalEaseFactor(cardObj)
                ?: return CardsParseResult.Error(
                    "Invalid \"easeFactor\" in $cardLocation. Expected a number between 1.0 and 5.0."
                )

            val intervalDays = parseOptionalNonNegInt(cardObj, "intervalDays", 0)
                ?: return CardsParseResult.Error(
                    "Invalid \"intervalDays\" in $cardLocation. Expected a non-negative integer."
                )

            val repetitions = parseOptionalNonNegInt(cardObj, "repetitions", 0)
                ?: return CardsParseResult.Error(
                    "Invalid \"repetitions\" in $cardLocation. Expected a non-negative integer."
                )

            val nextReviewAtResult = parseOptionalTimestamp(cardObj, "nextReviewAt")
            if (!nextReviewAtResult.valid) {
                return CardsParseResult.Error(
                    "Invalid \"nextReviewAt\" in $cardLocation. Expected epoch milliseconds (integer >= 0) or null."
                )
            }

            val lapseCount = parseOptionalNonNegInt(cardObj, "lapseCount", 0)
                ?: return CardsParseResult.Error(
                    "Invalid \"lapseCount\" in $cardLocation. Expected a non-negative integer."
                )

            val isFavorite = parseOptionalBoolean(cardObj, "isFavorite")
                ?: return CardsParseResult.Error(
                    "Invalid \"isFavorite\" in $cardLocation. Expected true or false."
                )

            parsedCards.add(
                BackupCard(
                    front = front,
                    back = resolvedBack,
                    hint = hintResult.value?.trim()?.takeIf { it.isNotEmpty() },
                    status = status,
                    reviewCount = reviewCount,
                    lastReviewedAt = lastReviewedAtResult.value,
                    easeFactor = easeFactor,
                    intervalDays = intervalDays,
                    repetitions = repetitions,
                    nextReviewAt = nextReviewAtResult.value ?: 0L,
                    lapseCount = lapseCount,
                    isFavorite = isFavorite,
                    answers = resolvedMultiAnswers
                )
            )
        }
        return CardsParseResult.Success(parsedCards)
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

    private data class OptionalAnswersResult(
        val valid: Boolean,
        val values: List<String>? = null,
        val errorMessage: String? = null
    )

    private fun parseOptionalAnswersArray(obj: JSONObject): OptionalAnswersResult {
        if (!obj.has("answers") || obj.isNull("answers")) {
            return OptionalAnswersResult(valid = true, values = null)
        }
        val array = obj.optJSONArray("answers")
            ?: return OptionalAnswersResult(
                valid = false,
                errorMessage = "Field \"answers\" must be a JSON array of non-empty strings."
            )
        if (array.length() == 0) {
            return OptionalAnswersResult(
                valid = false,
                errorMessage = "Field \"answers\" must contain at least one non-empty answer."
            )
        }
        val answers = mutableListOf<String>()
        for (i in 0 until array.length()) {
            val raw = array.opt(i)
            val text = (raw as? String)?.trim()
            if (text.isNullOrEmpty()) {
                return OptionalAnswersResult(
                    valid = false,
                    errorMessage = "Invalid entry at answers[$i]. Every answer must be a non-empty string."
                )
            }
            answers.add(text)
        }
        return OptionalAnswersResult(valid = true, values = answers)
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
