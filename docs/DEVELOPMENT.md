# Development

## Requirements
- JDK 17
- Android SDK 35
- Android Studio or command-line Android SDK tools
- macOS, Linux, or Windows

## Build
The repository includes a small Gradle bootstrap script. It downloads Gradle 8.11.1 on first use if it is not cached.

```bash
chmod +x gradlew
./gradlew assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`

Install with: `adb install -r app/build/outputs/apk/debug/app-debug.apk`

## Implemented foundation
- Native Compose application shell.
- Local Room database.
- Built-in collections.
- Item create/edit, camera capture, gallery selection and private image copy.
- Search, favorite, archive, delete and item detail.
- Outfit creation and local activity history.

## Remaining release work
- Validated local backup and restore.
- Multi-image support and image cleanup.
- Custom typed attributes and category management.
- Outfit edit/delete and archived-item management.
- Automated unit, migration and Compose UI tests.
- Dark theme and accessibility verification.
- Successful build and real-device testing before release.
