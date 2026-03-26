import 'package:intl/intl.dart'; // Standard for BCA/Professional projects

class NumbersGenerator {
  /// Main entry point: Handles decimals, formatting, and Hiragana conversion
  static String getFormattedJapanese(double n) {
    if (n == 0) return '0 (ぜろ)';
    
    // 1. Handle Negative Numbers
    bool isNegative = n < 0;
    double absValue = n.abs();

    // 2. Split into Integer and Fractional parts
    // We use a string split to ensure we don't lose precision
    List<String> parts = absValue.toString().split('.');
    int integerPart = int.parse(parts[0]);
    int fractionalPart = parts.length > 1 ? int.parse(parts[1]) : 0;

    // 3. Format the number with commas (e.g., 1,000.50)
    final formatter = NumberFormat('#,###.${'#' * parts.last.length}');
    String formattedNumber = formatter.format(n);

    // 4. Generate Hiragana for the Integer part
    String hiraganaResult = getHiragana(integerPart);

    // 5. Handle Decimal Hiragana (Read digit by digit)
    if (parts.length > 1 && fractionalPart > 0) {
      hiraganaResult += ' てん'; // Japanese decimal point "ten"
      const digitUnits = ['ぜろ', 'いち', 'に', 'さん', 'よん', 'ご', 'ろく', 'なな', 'はち', 'きゅう'];
      for (var char in parts[1].split('')) {
        int digit = int.parse(char);
        hiraganaResult += ' ${digitUnits[digit]}';
      }
    }

    if (isNegative) hiraganaResult = 'まいなす $hiraganaResult';

    return '$formattedNumber ($hiraganaResult)';
  }

  /// Internal logic: Grouping by 4 digits (Myriad system)
  static String getHiragana(int n) {
    if (n == 0) return ''; // Used for recursion empty states
    
    const units = ['', 'いち', 'に', 'さん', 'よん', 'ご', 'ろく', 'なな', 'はち', 'きゅう'];

    String processBase(int block) {
      String res = '';
      int temp = block;

      if (temp >= 1000) {
        int th = temp ~/ 1000;
        if (th == 1) {
          res += 'せん';
        } else if (th == 3) res += 'さんぜん';
        else if (th == 8) res += 'はっせん';
        else res += '${units[th]}せん';
        temp %= 1000;
      }
      if (temp >= 100) {
        int h = temp ~/ 100;
        if (h == 1) {
          res += 'ひゃく';
        } else if (h == 3) res += 'さんびゃく';
        else if (h == 6) res += 'ろっぴゃく';
        else if (h == 8) res += 'はっぴゃく';
        else res += '${units[h]}ひゃく';
        temp %= 100;
      }
      if (temp >= 10) {
        int t = temp ~/ 10;
        if (t == 1) {
          res += 'じゅう';
        } else {
          res += '${units[t]}じゅう';
        }
        temp %= 10;
      }
      res += units[temp];
      return res;
    }

    String finalResult = '';
    int currentN = n;

    if (currentN >= 1000000000000) {
      finalResult += '${processBase(currentN ~/ 1000000000000)}ちょう';
      currentN %= 1000000000000;
    }
    if (currentN >= 100000000) {
      finalResult += '${processBase(currentN ~/ 100000000)}おく';
      currentN %= 100000000;
    }
    if (currentN >= 10000) {
      finalResult += '${processBase(currentN ~/ 10000)}まん';
      currentN %= 10000;
    }
    finalResult += processBase(currentN);

    return finalResult.isEmpty ? 'ぜろ' : finalResult;
  }
}