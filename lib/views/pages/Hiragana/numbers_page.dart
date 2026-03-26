import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:learn_japanese/data/constants.dart';
import 'package:learn_japanese/views/widgets/squircle_button.dart';
import 'package:learn_japanese/views/widgets/ttsService.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:learn_japanese/data/numbers.dart';
import 'package:learn_japanese/data/classes/numbersGenerator.dart';
import 'package:learn_japanese/theme/app_typography.dart';

class NumbersPage extends StatefulWidget {
  const NumbersPage({super.key});

  @override
  State<NumbersPage> createState() => _NumbersPageState();
}

class _NumbersPageState extends State<NumbersPage> {
  final Set<String> _learnedCharacters = {};
  final TextEditingController _numberController = TextEditingController();

  String translatedText = " ";

  @override
  void initState() {
    initLearnedCharacter();
    super.initState();
  }

  Future<void> initLearnedCharacter() async {
    final SharedPreferences prefs = await SharedPreferences.getInstance();
    final List<String>? savedList =
        prefs.getStringList(KConstants.learnedNumbers);

    if (savedList != null) {
      setState(() {
        _learnedCharacters.addAll(savedList);
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;
    return Scaffold(
      appBar: AppBar(
        leading: const BackButton(),
        actions: [
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 10.0),
            child: IconButton(
                onPressed: () async {
                  final SharedPreferences prefs =
                      await SharedPreferences.getInstance();
                  await prefs.remove(KConstants.learnedNumbers);
                  setState(() {
                    _learnedCharacters.clear();
                  });
                },
                icon: const Icon(Icons.refresh)),
          )
        ],
        backgroundColor: Colors.green,
        title: Text(
          'Learning Hiragana',
          style: AppTypography.english(fontWeight: FontWeight.bold),
        ),
      ),
      body: SafeArea(
        child: Column(
          children: [
            Expanded(
              child: GridView.builder(
                padding: const EdgeInsets.all(15),
                gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                  crossAxisCount: 4,
                  crossAxisSpacing: 10,
                  mainAxisSpacing: 10,
                  childAspectRatio: 1.0,
                ),
                itemCount: Numbers.hiraganaNumbers.length,
                itemBuilder: (context, index) {
                  final char = Numbers.hiraganaNumbers[index];
                  final isLearned = _learnedCharacters.contains(char.jp);
                  return SquircleButton(
                    englishAlphabet: "${char.en}=${char.romaji}",
                    japaneseAlphabet: char.jp,
                    isLearned: isLearned,
                    onPressed: () async {
                      setState(() {
                        _learnedCharacters.add(char.jp);
                      });
                      final SharedPreferences prefs =
                          await SharedPreferences.getInstance();
                      await prefs.setStringList(
                        KConstants.learnedNumbers,
                        _learnedCharacters.toList(),
                      );
                    },
                  );
                },
              ),
            ),
            Container(
              margin: const EdgeInsets.only(left: 20, right: 20, bottom: 20),
              padding:
                  const EdgeInsets.symmetric(horizontal: 20, vertical: 10),
              height: 165.0,
              decoration: BoxDecoration(
                color: isDark ? Colors.grey[900] : Colors.white,
                borderRadius: BorderRadius.circular(25),
                boxShadow: [
                  BoxShadow(
                    color: Colors.black.withOpacity(0.1),
                    blurRadius: 15,
                    offset: const Offset(0, 8),
                  )
                ],
              ),
              child: Row(
                crossAxisAlignment: CrossAxisAlignment.end,
                children: [
                  Expanded(
                    child: TextField(
                      keyboardType: const TextInputType.numberWithOptions(
                          decimal: true), // Shows the number pad
                      inputFormatters: [
                        // This RegEx allows only numbers and a single decimal point
                        FilteringTextInputFormatter.allow(
                            RegExp(r'^\d*\.?\d*')),
                      ],
                      onChanged: (value) {
                        if (value.isNotEmpty) {
                          // safely parse and send to your NumbersGenerator
                          double val = double.parse(value);
                          translatedText =
                              NumbersGenerator.getFormattedJapanese(val);
                        }
                      },
                      controller: _numberController,
                      maxLines: 5,
                      style: AppTypography.english(fontSize: 18),
                      decoration: InputDecoration(
                        hintText: 'Type numbers here..',
                        border: InputBorder.none,
                        hintStyle: AppTypography.english(
                          textStyle: Theme.of(context).textTheme.bodyLarge,
                          color: Theme.of(context)
                              .textTheme
                              .bodyLarge
                              ?.color
                              ?.withValues(alpha: 0.6),
                        ),
                      ),
                    ),
                  ),
                  const SizedBox(width: 8),
                  Container(
                    margin: EdgeInsets.symmetric(vertical: 10.0),
                    child: Row(
                      children: [
                        IconButton(
                            onPressed: () {
                              setState(() {
                                _numberController.text = translatedText;
                              });
                            },
                            icon: Icon(
                              Icons.g_translate_sharp,
                              color: Colors.blue,
                              size: 30.0,
                            )),
                        IconButton(
                          onPressed: () {
                            TtsService.speak(translatedText);
                          },
                          icon: const Icon(
                            Icons.volume_up,
                            size: 30.0,
                          ),
                        ),
                      ],
                    ),
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}