# Flipdeck

An offline-first Android flashcard app built with Kotlin, Jetpack Compose, Material 3, Room, and DataStore. Flipdeck uses SM-2 spaced repetition to schedule reviews and stores everything strictly on your device—no accounts, no cloud sync, no internet permission, and no API keys.

## Features

- **Decks & flashcards**: Create, rename, sort, and delete decks. Add, edit, star, search, and delete flashcards with optional study hints.
- **Spaced repetition study**: Tap-to-flip cards with `Again`, `Hard`, `Good`, and `Easy` ratings and interval previews computed with SM-2 scheduling.
- **Focus modes**: Study due cards, difficult cards, favorites, all decks, or a single deck with configurable session sizes and shuffle.
- **Analytics**: Real-data overview, activity bar chart (7D / 30D / 1Y), 16-week heatmap, week-over-week comparison, 30-day mastery progression, accuracy trend, rating breakdown, 7-day forecast, deck comparisons, struggling/overdue/neglected cards, and session history.
- **Streaks & achievements**: Daily and weekly goals, optional 1-day-per-week streak grace day, streak calendar, and 15 badges computed strictly from local study history.
- **Local JSON import & export**: Strict validation, BOM stripping, duplicate detection (`Skip` / `Import anyway`), destination options, and preview before saving.
- **External AI workflow (offline)**: Copy a customizable prompt from **More → External AI prompt**, run it in any external AI tool, save the returned `.json`, and import it locally through Android's file picker.
- **Home-screen widgets & reminders**: Two Jetpack Glance widgets (*Due & Streak* and *Random Flashcard*) plus optional local daily reminder notifications.
- **Customizable layout**: System/Light/Dark themes, optional feature toggles, hideable Study/Analytics tabs, and toggleable Home sections.

## Screenshots

*Screenshots are not bundled yet. Add emulator or device captures under `docs/screenshots/` before tagging a public release.*

## Offline & Privacy Design

Flipdeck declares only two manifest permissions:
- `POST_NOTIFICATIONS` (optional, Android 13+, only requested if daily reminders are enabled)
- `RECEIVE_BOOT_COMPLETED` (to reschedule enabled reminders after device restart)

It does **not** request `INTERNET` permission and does **not** include analytics, ads, crash reporting SDKs, cloud databases, or embedded AI SDKs.

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3 (adaptive `NavigationBar` / `NavigationRail`)
- **Storage**: Room (`flipdeck.db`, schema v5 with non-destructive migrations) + Preferences DataStore
- **Widgets**: Jetpack Glance
- **Testing**: JUnit + Robolectric (local JVM tests)

## Requirements

- Android Studio (latest stable supporting AGP 9.1.x)
- JDK 11+ (matching `compileOptions` Java 11 compatibility)
- Android SDK `compileSdk = 37`, `minSdk = 24`, `targetSdk = 37`

## Building & Running

1. Clone the repository and open it in Android Studio.
2. Note on local signing configs:
   - `app/build.gradle.kts` defines `debugConfig` pointing to `debug.keystore` at the repository root (password `"android"`, alias `"androiddebugkey"`). Generate a standard debug keystore locally if needed (never commit keystores).
   - Release signing reads `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` from environment variables.
3. Keep `.env.example` in place (the Secrets Gradle Plugin references it; Flipdeck uses no secrets or API keys).
4. Build and run unit/Robolectric tests:

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

## JSON Format (v1)

Backups and imports use schema version `1`. Note that the JSON field for decks remains `"labels"` for backward compatibility with existing backups:

```json
{
  "version": 1,
  "labels": [
    {
      "name": "Chemistry",
      "cards": [
        {
          "front": "Symbol for Gold?",
          "back": "Au",
          "hint": "From Latin 'aurum'."
        }
      ]
    }
  ]
}
```

Use **More → JSON format reference** inside the app for full field documentation, valid/invalid examples, and a downloadable sample file.

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt          # Entry point, theme & splash host
├── data/                    # Room DB, DAOs, entities, SM-2, analytics, JSON codec, DataStore
├── reminders/               # Local AlarmManager scheduler & boot/notification receivers
├── widgets/                 # Glance widgets & configuration activity
└── ui/
    ├── FlipdeckApp.kt       # Navigation state, SAF import/export launchers, feedback dialogs
    ├── FlashcardViewModel.kt
    ├── components/          # Charts, dialogs, progress & streak calendar components
    ├── screens/             # Home, Decks, Study, Analytics, More, Settings, JSON Guide, Onboarding
    └── theme/               # Material 3 color schemes, shapes, and bundled typography
```

## Current Limitations

- No cloud sync or cross-device automatic backup (use manual JSON export/import).
- No image or audio attachments on flashcards yet.
- Robolectric JVM tests are pinned to SDK 36 until Robolectric supports API 37.
- Automated UI verification on a physical device/emulator should be run before public releases.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.

## License

License selection is pending maintainer approval. Until a `LICENSE` file is added, all rights remain reserved by the repository author.
