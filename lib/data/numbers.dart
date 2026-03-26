class JapaneseNumber {
  final String en; // "1"
  final String jp; // "いち"
  final String romaji; // "ichi"

  const JapaneseNumber({
    required this.jp,
    required this.en,
    required this.romaji
  });
}

class Numbers {
  static const List<JapaneseNumber> hiraganaNumbers = [
  JapaneseNumber(en: '0', jp: 'ぜろ', romaji: 'zero'), //
  JapaneseNumber(en: '1', jp: 'いち', romaji: 'ichi'), //
  JapaneseNumber(en: '2', jp: 'に', romaji: 'ni'), //
  JapaneseNumber(en: '3', jp: 'さん', romaji: 'san'), //
  JapaneseNumber(en: '4', jp: 'よん', romaji: 'yon'), //
  JapaneseNumber(en: '5', jp: 'ご', romaji: 'go'), //
  JapaneseNumber(en: '6', jp: 'ろく', romaji: 'roku'), //
  JapaneseNumber(en: '7', jp: 'なな', romaji: 'nana'), //
  JapaneseNumber(en: '8', jp: 'はち', romaji: 'hachi'), //
  JapaneseNumber(en: '9', jp: 'きゅう', romaji: 'kyuu'), //
  JapaneseNumber(en: '10', jp: 'じゅう', romaji: 'juu'), //
  ];
}