# Wardrobe

An offline-first Android inventory and digital wardrobe with local outfit recommendations.

## Core technology

- Kotlin and Jetpack Compose
- Room / SQLite for item, collection, outfit and activity data
- Private app storage for photographs
- Android bitmap sampling for dominant-colour estimation
- Local rule-based candidate generation and compatibility scoring
- Personalized logistic ranking with eight signed INT8 weights
- No account, cloud inference, model download or network permission

## Build

```bash
chmod +x gradlew
./gradlew testDebugUnitTest assembleDebug
```

Install the debug APK:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Offline intelligence

See [Offline Intelligence](docs/OFFLINE_INTELLIGENCE.md) for the architecture, quantization approach, storage boundaries and current limitations.

The preference ranker stores eight INT8 coefficients (8 bytes before preference-storage encoding). It learns from Like / Not for me feedback. Image colour estimation uses downsampled bitmap sampling. The first version deliberately does not bundle a large pretrained image-classification model. Garment roles are inferred from item category, name and tags.

## Current status

The Android app builds through GitHub Actions. Device validation is still required. The recommendation engine is an initial offline implementation; its accuracy must be evaluated with real wardrobe data and user feedback before making stronger claims.
