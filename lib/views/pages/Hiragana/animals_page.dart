import 'package:flutter/material.dart';
import 'package:learn_japanese/data/animals.dart';
import 'package:learn_japanese/data/constants.dart';
import 'package:learn_japanese/theme/app_typography.dart';
import 'package:learn_japanese/views/widgets/ttsService.dart';
import 'package:shared_preferences/shared_preferences.dart';

class AnimalsPage extends StatefulWidget {
  const AnimalsPage({super.key});

  @override
  State<AnimalsPage> createState() => _AnimalsPageState();
}

class _AnimalsPageState extends State<AnimalsPage> {
  final Set<String> _learnedCharacters = {};

  @override
  void initState() {
    initLearnedCharacter();
    super.initState();
  }

  Future<void> initLearnedCharacter() async {
    final SharedPreferences prefs = await SharedPreferences.getInstance();
    final List<String>? savedList =
        prefs.getStringList(KConstants.learnedAnimals);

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
          "Animal Names",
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
                  await prefs.remove(KConstants.learnedAnimals);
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
              itemCount: Animals.animals.length,
              gridDelegate: SliverGridDelegateWithFixedCrossAxisCount(
                crossAxisCount: crossAxisCount,
                mainAxisSpacing: 16,
                crossAxisSpacing: 16,
                childAspectRatio: constraints.maxWidth < 520 ? 0.95 : 0.85,
              ),
              itemBuilder: (context, index) {
                final animal = Animals.animals[index];
                final isLearned = _learnedCharacters.contains(animal.engWord);
                return GestureDetector(
                  onTap: () async {
                    TtsService.speak(animal.japWord);
                    setState(() {
                      _learnedCharacters.add(animal.engWord);
                    });
                    final SharedPreferences prefs =
                        await SharedPreferences.getInstance();
                    await prefs.setStringList(
                      KConstants.learnedAnimals,
                      _learnedCharacters.toList(),
                    );
                  },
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
                          color: Colors.black.withOpacity(0.1),
                          blurRadius: 15,
                          offset: const Offset(0, 8),
                        ),
                      ],
                    ),
                    child: Column(
                      mainAxisAlignment: MainAxisAlignment.spaceEvenly,
                      children: [
                        CircleAvatar(
                          radius: 25,
                          child: Container(
                            decoration: BoxDecoration(
                              shape: BoxShape.circle,
                              border: Border.all(color: Colors.white24, width: 2),
                            ),
                            child: animal.animalIcon,
                          ),
                        ),
                        FittedBox(
                          fit: BoxFit.scaleDown,
                          child: Text(
                            animal.japWord,
                            style: AppTypography.japanese(
                              fontSize: 30,
                              fontWeight: FontWeight.bold,
                              color: isDark ? Colors.white : Colors.black87,
                            ),
                          ),
                        ),
                        Text(
                          "${animal.engWord}\n(${animal.romaji})",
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
