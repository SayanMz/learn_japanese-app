import 'package:flutter/material.dart';
import 'package:learn_japanese/data/alphabets.dart';
import 'package:learn_japanese/data/constants.dart';
import 'package:learn_japanese/theme/app_typography.dart';
import 'package:learn_japanese/views/widgets/squircle_button.dart';
import 'package:shared_preferences/shared_preferences.dart';

class AlphabetsPage extends StatefulWidget {
  const AlphabetsPage({super.key});

  @override
  State<AlphabetsPage> createState() => _AlphabetsPageState();
}

class _AlphabetsPageState extends State<AlphabetsPage> {
  @override
  void initState() {
    initLearnedCharacter();
    super.initState();
  }

  Future<void> initLearnedCharacter() async {
    final SharedPreferences prefs = await SharedPreferences.getInstance();
    // Get the list of characters
    final List<String>? savedList =
        prefs.getStringList(KConstants.learnedHiragana);

    if (savedList != null) {
      setState(() {
        _learnedCharacters.addAll(savedList); // Put them back into Set
      });
    }
  }

  // Tracking the selected category state
  String selectedCategory = 'All';
  final List<String> categories = [
    'All',
    'Vowels',
    'K-Group',
    'S-Group',
    'T-Group',
    'N-Group',
    'H-Group',
    'M-Group',
    'Y-Group',
    'R-Group',
    'W-Group'
  ];

  // Set for fast lookup of learned characters
  final Set<String> _learnedCharacters = {};

  @override
  Widget build(BuildContext context) {
    // Filter Logic: Only show characters matching the selected group
    final filteredList = selectedCategory == 'All'
        ? Alphabets.hiraganaAlphabets
        : Alphabets.hiraganaAlphabets
            .where((characterItem) => characterItem.group == selectedCategory)
            .toList();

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
                await prefs.remove(KConstants.learnedHiragana);
                setState(() {
                  _learnedCharacters.clear();
                });
              },
              icon: const Icon(Icons.refresh),
            ),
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
            // Horizontal Scrollable Category Bar
            SingleChildScrollView(
              scrollDirection: Axis.horizontal,
              padding:
                  const EdgeInsets.symmetric(vertical: 10, horizontal: 15),
              child: Row(
                children: categories.map((category) {
                  return Padding(
                    padding: const EdgeInsets.only(right: 8),
                    child: ChoiceChip(
                      label: Text(
                        category,
                        style: AppTypography.english(
                          color: selectedCategory == category
                              ? Colors.white
                              : Colors.black87,
                          fontWeight: FontWeight.bold,
                        ),
                      ),
                      selected: selectedCategory == category,
                      shape: RoundedRectangleBorder(
                        borderRadius: BorderRadius.circular(30.0),
                        side:
                            const BorderSide(color: Colors.blue, width: 2.0),
                      ),
                      selectedColor: const Color(0xFF4CAF50), // Hiragana Pink
                      backgroundColor: Colors.grey[200],
                      showCheckmark:
                          false, // Cleaner look without the default check
        
                      onSelected: (bool selected) {
                        setState(() {
                          selectedCategory = category;
                        });
                      },
                    ),
                  );
                }).toList(),
              ),
            ),
        
            // The GridView (Wrapped in Expanded for proper scrolling)
            Expanded(
              child: GridView.builder(
                padding: const EdgeInsets.all(15),
                gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                  crossAxisCount: 4, // 4 Squircles per row
                  crossAxisSpacing: 10,
                  mainAxisSpacing: 10,
                  childAspectRatio: 1.0,
                ),
                itemCount: filteredList.length,
                itemBuilder: (context, index) {
                  final char = filteredList[index];
                  final isLearned = _learnedCharacters.contains(char.jp);
                  return SquircleButton(
                    englishAlphabet: char.en,
                    japaneseAlphabet: char.jp,
                    isLearned: isLearned,
                    onPressed: () async {
                      setState(() {
                        _learnedCharacters.add(char.jp);
                      });
                      final SharedPreferences prefs =
                          await SharedPreferences.getInstance();
                      await prefs.setStringList(
                        KConstants.learnedHiragana,
                        _learnedCharacters.toList(),
                      );
                    },
                  );
                },
              ),
            ),
          ],
        ),
      ),
    );
  }
}
