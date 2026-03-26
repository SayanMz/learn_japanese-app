import 'package:flutter/material.dart';
import 'package:learn_japanese/data/constants.dart';
import 'package:learn_japanese/data/notifiers.dart';
import 'package:learn_japanese/theme/app_typography.dart';
import 'package:learn_japanese/views/widget_tree.dart';
import 'package:learn_japanese/views/widgets/ttsService.dart';
import 'package:shared_preferences/shared_preferences.dart';

void main() async {
  WidgetsFlutterBinding.ensureInitialized();
  await TtsService.init(); // Initialize here once
  runApp(const MyApp());
}

class MyApp extends StatefulWidget {
  const MyApp({super.key});

  @override
  State<MyApp> createState() => _MyAppState();
}

class _MyAppState extends State<MyApp> {
  @override
  void initState() {
    super.initState();
    initThemeMode();
  }

  Future<void> initThemeMode() async {
    final SharedPreferences prefs = await SharedPreferences.getInstance();
    final bool? savedThemeMode = prefs.getBool(KConstants.themeModeKey);
    isDarkModeNotifier.value = savedThemeMode ?? false;
  }

  @override
  Widget build(BuildContext context) {
    return ValueListenableBuilder<bool>(
      valueListenable: isDarkModeNotifier,
      builder: (context, isDarkMode, child) {
        final colorScheme = ColorScheme.fromSeed(
          seedColor: Colors.deepPurple,
          brightness: isDarkMode ? Brightness.dark : Brightness.light,
        );
        final baseTheme = ThemeData(
          useMaterial3: true,
          colorScheme: colorScheme,
        );

        return MaterialApp(
          debugShowCheckedModeBanner: false,
          theme: baseTheme.copyWith(
            textTheme: AppTypography.textTheme(baseTheme.textTheme),
            appBarTheme: baseTheme.appBarTheme.copyWith(
              centerTitle: true,
              titleTextStyle: AppTypography.english(
                textStyle: baseTheme.textTheme.titleLarge,
                fontSize: 26,
                fontWeight: FontWeight.w800,
              ),
            ),
          ),
          home: const WidgetTree(title: 'Learn Japanese'),
        );
      },
    );
  }
}
