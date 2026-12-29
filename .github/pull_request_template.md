## Summary
<!-- Briefly describe what this PR changes and why. -->

## Checklist
- [ ] Keeps Flipdeck 100% offline (no `INTERNET` permission, cloud SDKs, or API keys)
- [ ] Preserves existing user data (proper Room migration if schema changed)
- [ ] No keystores, secrets, `local.properties`, or build artifacts committed
- [ ] `./gradlew :app:testDebugUnitTest` passes
- [ ] `./gradlew :app:assembleDebug` passes

## Testing notes
<!-- List automated tests and any manual device/emulator checks performed. -->
