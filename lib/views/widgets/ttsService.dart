import 'package:flutter_tts/flutter_tts.dart';

class TtsService {
  static final FlutterTts _flutterTts = FlutterTts();

  // Call this once at app startup
  static Future<void> init() async {
    await _flutterTts.setLanguage("ja-JP");
    await _flutterTts.setPitch(1.0);
    print("TTS Initialized for Japanese");
  }

  static Future<void> speak(String text) async {
    await _flutterTts.speak(text);
  }
}