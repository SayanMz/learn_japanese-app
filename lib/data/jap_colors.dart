import 'package:flutter/material.dart';

class JapaneseColor {
  final String engWord, japWord, romaji;
  final Color displayColor;

  const JapaneseColor({
    required this.engWord,
    required this.japWord,
    required this.romaji,
    required this.displayColor,
  });
}

class JapColors {
  static final List<JapaneseColor> colors = [
    JapaneseColor(
        engWord: "Red",
        japWord: 'あか',
        romaji: 'aka',
        displayColor: Colors.redAccent),
    JapaneseColor(
      engWord: 'Blue',
      japWord: 'あお',
      romaji: 'ao',
      displayColor: Colors.blueAccent,
    ),
    JapaneseColor(
      engWord: 'White',
      japWord: 'しろ',
      romaji: 'shiro',
      displayColor: Colors.white,
    ),
    JapaneseColor(
      engWord: 'Black',
      japWord: 'くろ',
      romaji: 'kuro',
      displayColor: Colors.black,
    ),
    JapaneseColor(
      engWord: 'Yellow',
      japWord: 'きいろ',
      romaji: 'kiiro',
      displayColor: Colors.yellow,
    ),
    JapaneseColor(
      engWord: 'Green',
      japWord: 'みどり',
      romaji: 'midori',
      displayColor: Colors.greenAccent,
    ),
    JapaneseColor(
      engWord: 'Purple',
      japWord: 'むらさき',
      romaji: 'murasaki',
      displayColor: Colors.purpleAccent,
    ),
    JapaneseColor(
        engWord: "Pink",
        japWord: 'ももいろ', //
        romaji: 'momoiro',
        displayColor: Colors.pinkAccent),
    JapaneseColor(
      engWord: 'Orange',
      japWord: 'だいだいいろ', //
      romaji: 'daidaiiro',
      displayColor: Colors.orangeAccent,
    ),
    JapaneseColor(
      engWord: 'Brown',
      japWord: 'ちゃいろ', //
      romaji: 'chairo',
      displayColor: Colors.brown,
    ),
    JapaneseColor(
        engWord: 'Gray',
        japWord: 'はいいろ', //
        romaji: 'haiiro',
        displayColor: Colors.grey),
    JapaneseColor(
      engWord: 'Sky Blue',
      japWord: 'みずいろ', //
      romaji: 'mizuiro',
      displayColor: Colors.lightBlueAccent,
    ),
    JapaneseColor(
        engWord: 'Gold',
        japWord: 'きんいろ', //
        romaji: 'kin-iro',
        displayColor: const Color(0xFFFFD700)),
    JapaneseColor(
      engWord: 'Silver',
      japWord: 'ぎんいろ', //
      romaji: 'gin-iro',
      displayColor: const Color(0xFFC0C0C0),
    ),
    JapaneseColor(
      engWord: 'Beige',
      japWord: 'ベージュ',
      romaji: 'beeju',
      displayColor: const Color(0xFFF5F5DC),
    ),
    JapaneseColor(
      engWord: 'Navy',
      japWord: 'こん',
      romaji: 'kon',
      displayColor: const Color(0xFF000080),
    ),
    JapaneseColor(
      engWord: 'Olive',
      japWord: 'オリーブいろ',
      romaji: 'oriibu iro',
      displayColor: const Color(0xFF808000),
    ),
    JapaneseColor(
      engWord: 'Maroon',
      japWord: 'えびちゃいろ',
      romaji: 'ebichairo',
      displayColor: const Color(0xFF800000),
    ),
    JapaneseColor(
      engWord: 'Turquoise',
      japWord: 'ターコイズ',
      romaji: 'taakoizu',
      displayColor: const Color(0xFF40E0D0),
    ),
    JapaneseColor(
      engWord: 'Cream',
      japWord: 'クリームいろ',
      romaji: 'kuriimu iro',
      displayColor: const Color(0xFFFFFDD0),
    ),
  ];
}
