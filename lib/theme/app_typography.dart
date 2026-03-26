import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';

class AppTypography {
  AppTypography._();

  static final String _japaneseFontFamily =
      GoogleFonts.mPlusRounded1c().fontFamily!;

  static TextStyle english({
    TextStyle? textStyle,
    double? fontSize,
    FontWeight? fontWeight,
    Color? color,
    double? letterSpacing,
  }) {
    final style = GoogleFonts.quicksand(
      textStyle: textStyle,
      fontSize: fontSize,
      fontWeight: fontWeight,
      color: color,
      letterSpacing: letterSpacing,
    );

    return style.copyWith(fontFamilyFallback: [_japaneseFontFamily]);
  }

  static TextStyle japanese({
    TextStyle? textStyle,
    double? fontSize,
    FontWeight? fontWeight,
    Color? color,
    double? letterSpacing,
  }) {
    return GoogleFonts.mPlusRounded1c(
      textStyle: textStyle,
      fontSize: fontSize,
      fontWeight: fontWeight,
      color: color,
      letterSpacing: letterSpacing,
    );
  }

  static TextTheme textTheme(TextTheme base) {
    return TextTheme(
      displayLarge: english(textStyle: base.displayLarge),
      displayMedium: english(textStyle: base.displayMedium),
      displaySmall: english(textStyle: base.displaySmall),
      headlineLarge: english(textStyle: base.headlineLarge),
      headlineMedium: english(textStyle: base.headlineMedium),
      headlineSmall: english(textStyle: base.headlineSmall),
      titleLarge: english(textStyle: base.titleLarge),
      titleMedium: english(textStyle: base.titleMedium),
      titleSmall: english(textStyle: base.titleSmall),
      bodyLarge: english(textStyle: base.bodyLarge),
      bodyMedium: english(textStyle: base.bodyMedium),
      bodySmall: english(textStyle: base.bodySmall),
      labelLarge: english(textStyle: base.labelLarge),
      labelMedium: english(textStyle: base.labelMedium),
      labelSmall: english(textStyle: base.labelSmall),
    );
  }
}
