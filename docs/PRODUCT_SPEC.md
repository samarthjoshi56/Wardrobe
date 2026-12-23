# Wardrobe — Product Specification v1.0

## Product
Offline-first native Android personal inventory with a clothing-first experience. Users can add clothing and arbitrary physical objects, name and photograph them, organize, search, and manage outfits.

## Locked decisions
- Kotlin and Jetpack Compose.
- Hybrid visual direction: Apple-like interaction clarity with premium editorial photography.
- Camera and gallery input.
- Collections plus custom categories.
- Local-only storage. No account, cloud sync, analytics upload, or network dependency for core operation.
- APK distribution.

## Navigation
Home, Collections, Outfits, Activity, Settings.

## Universal item
Stable ID and name are required. Collection is required. Category, brand, color, description, tags, custom attributes, photographs, purchase information, favorite/archive state, wear count and last-worn date are optional.

## Core operations
Create, view, edit, favorite, archive, delete, search, filter, move collection, and attach photographs. Custom collections and categories must not constrain object types.

## Clothing
Clothing-specific filters and attributes, outfit composition, and wear history.

## Privacy
Room database and private app image storage. Camera permission only when camera is used. Android Photo Picker for gallery selection. No INTERNET permission in the application manifest.

## Backup
Local export/import with validation, versioning, and safe restore. Backup must never upload data.

## Release acceptance
- Add 50+ objects with photos and custom names.
- Data persists across restarts.
- Collections, search, favorites, archive and outfits work.
- Wear history is recorded.
- Offline use works.
- Local backup and restore pass integrity tests.
- APK installs and runs on the target Android device.
