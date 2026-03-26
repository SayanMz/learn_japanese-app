import 'package:font_awesome_flutter/font_awesome_flutter.dart';

class JapaneseAnimal {
  final String engWord, japWord, romaji;
  final FaIcon animalIcon;

  const JapaneseAnimal({
    required this.engWord,
    required this.japWord,
    required this.romaji,
    required this.animalIcon,
  });
}

class Animals {
  static final List<JapaneseAnimal> animals = [
    JapaneseAnimal(
      engWord: "Dog",
      japWord: 'いぬ',
      romaji: 'inu',
      animalIcon: FaIcon(FontAwesomeIcons.dog),
      // Exact dog icon
    ),
    JapaneseAnimal(
      engWord: "Cat",
      japWord: 'ねこ',
      romaji: 'neko',
      animalIcon: FaIcon(FontAwesomeIcons.cat), // Exact cat icon
    ),
    JapaneseAnimal(
      engWord: "Bird",
      japWord: 'とり',
      romaji: 'tori',
      animalIcon: FaIcon(FontAwesomeIcons.crow), // Great for general bird/crow
    ),
    JapaneseAnimal(
      engWord: "Fish",
      japWord: 'さかな',
      romaji: 'sakana',
      animalIcon: FaIcon(FontAwesomeIcons.fish), // Specific fish icon
    ),
    JapaneseAnimal(
      engWord: "Bug",
      japWord: 'むし',
      romaji: 'mushi',
      animalIcon: FaIcon(FontAwesomeIcons.bug), // Real bug icon
    ),
    JapaneseAnimal(
      engWord: "Horse",
      japWord: 'うま',
      romaji: 'uma',
      animalIcon: FaIcon(FontAwesomeIcons.horse), // Specific horse icon
    ),
    JapaneseAnimal(
      engWord: "Snake",
      japWord: 'へび',
      romaji: 'hebi',
      animalIcon: FaIcon(FontAwesomeIcons.worm), // Closest slither icon
    ),
    JapaneseAnimal(
      engWord: "Pig",
      japWord: 'ぶた',
      romaji: 'buta',
      animalIcon:
          FaIcon(FontAwesomeIcons.piggyBank), // Classic pig representation
    ),
    JapaneseAnimal(
      engWord: "Spider",
      japWord: 'くも',
      romaji: 'kumo',
      animalIcon: FaIcon(FontAwesomeIcons.spider), // Real spider ico
    ),
    JapaneseAnimal(
      engWord: "Cow",
      japWord: 'うし',
      romaji: 'ushi',
      animalIcon: FaIcon(FontAwesomeIcons.cow),
    ),
    JapaneseAnimal(
      engWord: "Frog",
      japWord: 'かえる',
      romaji: 'kaeru',
      animalIcon: FaIcon(FontAwesomeIcons.frog),
    ),
    JapaneseAnimal(
      engWord: "Rabbit",
      japWord: 'うさぎ',
      romaji: 'usagi',
      animalIcon: FaIcon(FontAwesomeIcons.paw),
    ),
    JapaneseAnimal(
      engWord: "Monkey",
      japWord: 'さる',
      romaji: 'saru',
      animalIcon: FaIcon(FontAwesomeIcons.paw),
    ),
    JapaneseAnimal(
      engWord: "Duck",
      japWord: 'あひる',
      romaji: 'ahiru',
      animalIcon: FaIcon(FontAwesomeIcons.dove),
    ),
    JapaneseAnimal(
      engWord: "Shrimp",
      japWord: 'えび',
      romaji: 'ebi',
      animalIcon: FaIcon(FontAwesomeIcons.shrimp),
    ),
    JapaneseAnimal(
      engWord: "Elephant",
      japWord: 'ぞう',
      romaji: 'zou',
      animalIcon: FaIcon(FontAwesomeIcons.paw),
    ),
    JapaneseAnimal(
      engWord: "Lion",
      japWord: 'しし',
      romaji: 'shishi',
      animalIcon: FaIcon(FontAwesomeIcons.paw),
    ),
    JapaneseAnimal(
      engWord: "Tiger",
      japWord: 'とら',
      romaji: 'tora',
      animalIcon: FaIcon(FontAwesomeIcons.paw),
    ),
    JapaneseAnimal(
      engWord: "Sheep",
      japWord: 'ひつじ',
      romaji: 'hitsuji',
      animalIcon: FaIcon(FontAwesomeIcons.paw),
    ),
    JapaneseAnimal(
      engWord: "Turtle",
      japWord: 'かめ',
      romaji: 'kame',
      animalIcon: FaIcon(FontAwesomeIcons.fish),
    ),
  ];
}
