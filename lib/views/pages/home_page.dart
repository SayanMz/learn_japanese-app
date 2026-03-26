import 'package:flutter/material.dart';
import 'package:learn_japanese/views/pages/hiragana_page.dart';
import 'package:learn_japanese/views/widgets/neumorphic_button.dart';

class HomePage extends StatefulWidget {
  const HomePage({super.key});

  static const List<_LanguagesSection> _language = [
    _LanguagesSection(
      label: 'Hiragana',
      trailingLetter: '\u304c\u306a',
      gradientColors: [Color(0xFFFF80E5), Color(0xFFE040FB)],
      targetPage: HiraganaPage(),
    ),
    _LanguagesSection(
      label: 'Katakana',
      trailingLetter: '\u30ab\u30ca',
      gradientColors: [Color(0xFF7C4DFF), Color(0xFF448AFF)],
    ),
    _LanguagesSection(
      label: 'Kanji',
      trailingLetter: '\u6f22\u5b57',
      gradientColors: [Color(0xFF00B09B), Color(0xFF96C93D)],
    ),
    _LanguagesSection(
      label: 'Furigana',
      trailingLetter: '\u3075\u304c',
      gradientColors: [Color(0xFFF09819), Color(0xFFEDDE5D)],
    ),
  ];

  @override
  State<HomePage> createState() => _HomePageState();
}

class _HomePageState extends State<HomePage> {
  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: SingleChildScrollView(
        child: Padding(
          padding: const EdgeInsets.symmetric(vertical: 20),
          child: Column(
            children: HomePage._language.map((section) {
              return NeumorphicButton(
                text: section.label,
                trailingLetter: section.trailingLetter,
                gradientColors: section.gradientColors,
                onTap: () {
                  if (section.targetPage != null) {
                    Navigator.push(
                      context,
                      MaterialPageRoute(
                        builder: (context) => section.targetPage!,
                      ),
                    );
                  } else {
                    ScaffoldMessenger.of(context).showSnackBar(
                      SnackBar(
                        content: Text('${section.label} coming soon'),
                        behavior: SnackBarBehavior.floating,
                        duration: const Duration(seconds: 2),
                      ),
                    );
                  }
                },
              );
            }).toList(),
          ),
        ),
      ),
    );
  }
}

class _LanguagesSection {
  final String label;
  final String trailingLetter;
  final List<Color> gradientColors;
  final Widget? targetPage;

  const _LanguagesSection({
    required this.label,
    required this.trailingLetter,
    required this.gradientColors,
    this.targetPage,
  });
}
