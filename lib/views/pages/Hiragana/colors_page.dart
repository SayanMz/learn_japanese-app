import 'package:flutter/material.dart';
import 'package:learn_japanese/data/constants.dart';
import 'package:learn_japanese/data/jap_colors.dart';
import 'package:learn_japanese/theme/app_typography.dart';
import 'package:learn_japanese/views/widgets/ttsService.dart';
import 'package:shared_preferences/shared_preferences.dart';

class ColorsPage extends StatefulWidget {
  const ColorsPage({super.key});

  @override
  State<ColorsPage> createState() => _ColorsPageState();
}

class _ColorsPageState extends State<ColorsPage> {
  final Set<String> _learnedCharacters = {};

  @override
  void initState() {
    initLearnedCharacter();
    super.initState();
  }

  Future<void> initLearnedCharacter() async {
    final SharedPreferences prefs = await SharedPreferences.getInstance();
    final List<String>? savedList =
        prefs.getStringList(KConstants.learnedColors);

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
      // Improved AppBar to match your Hiragana page style
      appBar: AppBar(
        title: Text(
          "Color Vocabulary",
          style: AppTypography.english(fontWeight: FontWeight.bold),
        ),
        backgroundColor: Colors.green,
        actions: [
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 10.0),
            child: IconButton(
                onPressed: () async {
                  final SharedPreferences prefs =
                      await SharedPreferences.getInstance();
                  await prefs.remove(KConstants.learnedColors);
                  setState(() {
                    _learnedCharacters.clear();
                  });
                },
                icon: const Icon(Icons.refresh)),
          )
        ],
      ),
      // Using GridView for a more modern, Duolingo-style look
      body: SafeArea(
        child: LayoutBuilder(
          builder: (context, constraints) {
            final crossAxisCount = constraints.maxWidth < 520 ? 2 : 3;
        
            return GridView.builder(
              padding: const EdgeInsets.all(16),
              itemCount: JapColors.colors.length,
              gridDelegate: SliverGridDelegateWithFixedCrossAxisCount(
                crossAxisCount: crossAxisCount,
                mainAxisSpacing: 16,
                crossAxisSpacing: 16,
                childAspectRatio: constraints.maxWidth < 520 ? 0.95 : 0.85,
              ),
              itemBuilder: (context, index) {
                final colorItem = JapColors.colors[index];
                final isLearned = _learnedCharacters.contains(colorItem.engWord);
                return GestureDetector(
                  onTap: () async {
                    TtsService.speak(colorItem.japWord);
                    setState(() {
                      _learnedCharacters.add(colorItem.engWord);
                    });
                    final SharedPreferences prefs =
                        await SharedPreferences.getInstance();
                    await prefs.setStringList(
                      KConstants.learnedColors,
                      _learnedCharacters.toList(),
                    );
                  },
                  //colorItem.onPressed,
                  child: Container(
                    padding: const EdgeInsets.all(12),
                    decoration: BoxDecoration(
                      color: isDark ? Colors.grey[900] : Colors.white,
                      borderRadius: BorderRadius.circular(25),
                      border: Border.all(
                        color: isLearned ? Colors.green : Colors.blue,
                        width: 5,
                      ),
                      boxShadow: [
                        BoxShadow(
                          color: Colors.black.withValues(alpha: 0.1),
                          blurRadius: 15,
                          offset: const Offset(0, 8),
                        ),
                      ],
                    ),
                    child: Column(
                      mainAxisAlignment: MainAxisAlignment.spaceEvenly,
                      children: [
                        CircleAvatar(
                          backgroundColor: colorItem.displayColor,
                          radius: 25,
                          child: Container(
                            decoration: BoxDecoration(
                              shape: BoxShape.circle,
                              border: Border.all(color: Colors.white24, width: 2),
                            ),
                          ),
                        ),
                        FittedBox(
                          fit: BoxFit.scaleDown,
                          child: Text(
                            colorItem.japWord,
                            style: AppTypography.japanese(
                              fontSize: 30,
                              fontWeight: FontWeight.bold,
                              color: isDark ? Colors.white : Colors.black87,
                            ),
                          ),
                        ),
                        Text(
                          "${colorItem.engWord}\n(${colorItem.romaji})",
                          textAlign: TextAlign.center,
                          style: AppTypography.english(
                            fontSize: 15,
                            color: isDark ? Colors.white70 : Colors.black54,
                          ),
                        ),
                      ],
                    ),
                  ),
                );
              },
            );
          },
        ),
      ),
    );
  }
}
