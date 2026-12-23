# Wardrobe

An offline-first personal inventory and digital wardrobe for Android.

Native Kotlin + Jetpack Compose. Item metadata is stored in Room/SQLite. Photographs are copied into private app storage. No account or cloud service is required.

## Build
```bash
chmod +x gradlew
./gradlew assembleDebug
```

Install the debug APK:
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

See [Development](docs/DEVELOPMENT.md) and [Product specification](docs/PRODUCT_SPEC.md).

## Current status
The initial native application foundation is committed. Backup/restore, broader tests, and device validation remain before a production-ready release.
