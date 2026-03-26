# Learn Japanese

A Flutter app for beginners to practice Japanese through Hiragana lessons, number learning, translation, and text-to-speech support.

## Features

- Learn Hiragana characters by category
- Practice Japanese numbers and convert numeric input into Japanese text
- Translate English text into Japanese
- Listen to pronunciations with text-to-speech
- Save progress and theme preference locally

## Built With

- Flutter
- Dart
- `shared_preferences`
- `flutter_tts`
- `translator`
- `share_plus`

## Getting Started

### Prerequisites

- Flutter SDK
- Dart SDK
- A device, emulator, or Windows desktop environment
- Visual Studio with Desktop development with C++ for Windows builds

### Run Locally

```bash
git clone https://github.com/SayanMz/learn_japanese.git
cd learn_japanese
flutter pub get
flutter run
```

### Windows Build

```bash
flutter build windows
```

If Windows build files break after moving the project folder, run:

```bash
flutter clean
flutter pub get
flutter run -d windows
```

## Roadmap

- Add Katakana lessons
- Add Kanji and Furigana sections
- Expand Hiragana practice with sentences

## Notes

- Translation requires an internet connection
- Japanese speech may require the device language pack to be installed

