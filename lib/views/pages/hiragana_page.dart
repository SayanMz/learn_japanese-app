import 'package:flutter/material.dart';
import 'package:learn_japanese/theme/app_typography.dart';
import 'package:learn_japanese/views/pages/Hiragana/alphabets_page.dart';
import 'package:learn_japanese/views/pages/Hiragana/numbers_page.dart';
import 'package:learn_japanese/views/pages/Hiragana/words_page.dart';
import 'package:learn_japanese/views/widgets/hero_widget.dart';
import 'package:learn_japanese/views/widgets/neumorphic_button.dart';

class HiraganaPage extends StatefulWidget {
  const HiraganaPage({super.key});

  static const List<_HiraganaSection> _sections = [
    _HiraganaSection(label: 'Alphabets', targetPage: AlphabetsPage()),
    _HiraganaSection(label: 'Numbers', targetPage: NumbersPage()),
    _HiraganaSection(label: 'Words', targetPage: WordsPage()),
    _HiraganaSection(label: 'Sentences'),
  ];

  static const List<Color> _buttonGradient = [
    Color(0xFF4776E6),
    Color(0xFF8E54E9),
  ];

  @override
  State<HiraganaPage> createState() => _HiraganaPageState();
}

class _HiraganaPageState extends State<HiraganaPage> {
  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text(
          'Learning Hiragana \u3072',
          style: AppTypography.english(
            fontWeight: FontWeight.bold,
            fontSize: 30,
          ),
        ),
      ),
      body: SafeArea(
        child: SingleChildScrollView(
          child: LayoutBuilder(
            builder: (context, constraints) {
              final isNarrow = constraints.maxWidth < 560;
              final buttonWidth = isNarrow
                  ? constraints.maxWidth - 40
                  : (constraints.maxWidth / 2) - 40;
        
              return Column(
                children: [
                  const HeroWidget(),
                  Wrap(
                    alignment: WrapAlignment.center,
                    children: HiraganaPage._sections
                        .map(
                          (section) => NeumorphicButton(
                            text: section.label,
                            trailingLetter: '',
                            width: buttonWidth,
                            height: isNarrow ? 96 : 120,
                            gradientColors: HiraganaPage._buttonGradient,
                            fontSize: isNarrow ? 24 : 30,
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
                          ),
                        )
                        .toList(),
                  ),
                ],
              );
            },
          ),
        ),
      ),
    );
  }
}

class _HiraganaSection {
  final String label;
  final Widget? targetPage;

  const _HiraganaSection({
    required this.label,
    this.targetPage,
  });
}
