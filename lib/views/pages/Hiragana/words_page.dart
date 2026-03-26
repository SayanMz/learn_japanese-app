import 'package:flutter/material.dart';
import 'package:learn_japanese/theme/app_typography.dart';
import 'package:learn_japanese/views/pages/Hiragana/animals_page.dart';
import 'package:learn_japanese/views/pages/Hiragana/colors_page.dart';
import 'package:learn_japanese/views/widgets/neumorphic_button.dart';

class WordsPage extends StatefulWidget {
  const WordsPage({super.key});

  @override
  State<WordsPage> createState() => _WordsPageState();
}

class _WordsPageState extends State<WordsPage> {
  final List<Word> words = [
    Word(text: 'Colors', targetpage: ColorsPage()),
    Word(
      text: 'Animals', targetpage: AnimalsPage(),
    ),
    Word(
      text: 'Birds',
    ),
    Word(
      text: 'Foods',
    ),
    Word(
      text: 'Places',
    ),
    Word(
      text: 'Countries',
    ),
    Word(
      text: 'Insects',
    ),
    Word(
      text: 'Trees',
    ),
    Word(
      text: 'Flowers',
    ),
    Word(
      text: 'Shapes',
    ),
  ];

  @override
  Widget build(BuildContext context) {

    return Scaffold(
        appBar: AppBar(
          backgroundColor: Colors.green,
          title: Text(
            'Learning Hiragana',
            style: AppTypography.english(fontWeight: FontWeight.bold),
          ),
        ),
        body: SafeArea(
          child: SingleChildScrollView(
            child: Column(
              children: List.generate(
                  words.length,
                  (index) => NeumorphicButton(
                      // margin: EdgeInsets.all(8.0),
                      text: words[index].text,
                      trailingLetter: '',
                      gradientColors: [
                        Color(0xFF4776E6),
                        Colors.lightBlue,
                      ],
                      onTap: () {
                        if (words[index].targetpage != null) {
                          Navigator.push(
                            context,
                            MaterialPageRoute(
                              builder: (context) => words[index].targetpage!,
                            ),
                          );
                        } else {
                          ScaffoldMessenger.of(context).showSnackBar(SnackBar(
                            content: Text('${words[index].text} coming soon'),
                            behavior: SnackBarBehavior.floating,
                            duration: const Duration(seconds: 2),
                          ));
                        }
                      })),
            ),
          ),
        ));
  }
}

class Word {
  final String text;
  final Widget? targetpage;

  const Word({
    required this.text,
    this.targetpage,
  });
}
