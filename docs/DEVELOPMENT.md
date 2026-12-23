# Development

## Requirements
- JDK 17
- Android SDK 35
- Android Studio or command-line Android SDK tools
- macOS, Linux, or Windows

## Build
The repository includes a Gradle bootstrap script. It downloads Gradle 8.11.1 on first use if it is not cached.

```bash
chmod +x gradlew
./gradlew assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`

Install with: `adb install -r app/build/outputs/apk/debug/app-debug.apk`

## Current foundation
- Native Compose application shell and five-tab navigation.
- Local Room database and default collections.
- Item create/edit, camera capture, gallery selection and private image copy.
- Search, favorite, archive, delete and item detail.
- Outfit creation and local activity history.
- No INTERNET permission in the manifest.
- GitHub Actions debug-build workflow.

## Remaining release work
- Run and fix the first CI build.
- Implement validated local backup and restore.
- Add multiple images and robust image cleanup.
- Add custom typed attributes and category management.
- Add outfit edit/delete and archived-item management.
- Add automated unit, migration and Compose UI tests.
- Add dark theme and accessibility verification.
- Test on the target OnePlus phone before release.
