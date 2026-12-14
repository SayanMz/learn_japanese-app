# Learn Japanese

Native Android app built with Kotlin and Jetpack Compose for learning Hiragana, numbers, and Japanese vocabulary.

Features include Japanese text-to-speech, number conversion, vocabulary progress persistence, dark mode, color swatches, and English-to-Japanese translation.

## Architecture

- `app/src/main/kotlin/com/sayan/learnjapanese/data/` — vocabulary datasets and translation service.
- `app/src/main/kotlin/com/sayan/learnjapanese/ui/` — Compose screens, reusable components, and theme.
- `app/src/main/kotlin/com/sayan/learnjapanese/util/` — number conversion and text-to-speech helpers.
- `app/src/test/` — Robolectric, Compose UI, service, persistence, and JaCoCo-covered JVM tests.

## Requirements

- Android SDK 35
- Java 17 or newer
- Network access for the first Gradle build and translation requests

## Build and verification

```bash
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew assembleRelease
./gradlew jacocoTestReport
```

The HTML coverage report is generated at `app/build/reports/jacoco/jacocoTestReport/html/index.html`.

Release builds use R8 and resource shrinking. For a signed release, put these keys in `local.properties` (never commit it) or provide the corresponding environment variables:

```properties
RELEASE_STORE_FILE=release-keystore.jks
RELEASE_STORE_PASSWORD=...
RELEASE_KEY_ALIAS=...
RELEASE_KEY_PASSWORD=...
```

Environment equivalents are `ANDROID_KEYSTORE_FILE`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, and `ANDROID_KEY_PASSWORD`.

## CI

GitHub Actions runs unit tests, Android lint, and the release build for every push and pull request. See `.github/workflows/android.yml`.
