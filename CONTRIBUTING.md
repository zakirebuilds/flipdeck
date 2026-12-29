# Contributing to Flipdeck

Thanks for considering contributing to Flipdeck.

## Core Principles

1. **Offline-first & private**: Do not add internet permissions, remote APIs, cloud databases, analytics, ads, crash trackers, or embedded AI SDKs.
2. **Preserve user data**: Any Room schema change must include an explicit non-destructive `Migration` and test coverage. Keep `BackupJsonCodec` v1 imports backward compatible (`"labels"` root key).
3. **Keep UI calm and focused**: Follow Material 3 spacing, avoid unnecessary cards/gradients/emojis, keep wording concise, and maintain `48.dp` minimum touch targets and accessibility labels.
4. **No secrets in git**: Never commit keystores (`*.keystore`, `*.jks`, `*.p12`, `*.pem`), signing passwords, `local.properties`, or `.env` files.

## Development Setup

- Open the project in Android Studio with JDK 11+ and Android SDK 37.
- Keep `applicationId = "com.zaki.flipdeck"` and `namespace = "com.example"` unchanged unless coordinated with the maintainer.
- Run local verification before opening a pull request:

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

## Pull Request Expectations

- Keep PRs focused on one logical change.
- Update or add JUnit / Robolectric unit tests for logic, Room migration, or JSON codec changes.
- Note any manual device/emulator checks performed (especially for widgets, reminders, and SAF import/export).
- Describe UI changes briefly; screenshots are helpful when modifying layouts.
