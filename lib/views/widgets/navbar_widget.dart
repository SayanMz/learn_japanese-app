import 'package:flutter/material.dart';
import 'package:learn_japanese/data/notifiers.dart';
import 'package:learn_japanese/theme/app_typography.dart';

class NavbarWidget extends StatefulWidget {
  const NavbarWidget({super.key});

  @override
  State<NavbarWidget> createState() => _NavbarWidgetState();
}

class _NavbarWidgetState extends State<NavbarWidget> {
  @override
  Widget build(BuildContext context) {
    return ValueListenableBuilder<int>(
      valueListenable: selectedPageNotifier,
      builder: (context, selectedPage, child) {
        return NavigationBarTheme(
          data: NavigationBarThemeData(
            indicatorColor: Color(0xFF448AFF),
            labelTextStyle: WidgetStateProperty.all(
              AppTypography.english(
                fontWeight: FontWeight.bold,
                fontSize: 13,
              ),
            ),
            iconTheme: WidgetStateProperty.all(
              const IconThemeData(size: 35),
            ),
          ),
          child: NavigationBar(
            destinations: const [
              NavigationDestination(
                icon: Icon(Icons.home),
                label: 'Homepage',
              ),
              NavigationDestination(
                icon: Icon(Icons.g_translate),
                label: 'Google Translate',
              ),
            ],
            onDestinationSelected: (int value) {
              selectedPageNotifier.value = value;
              if (Navigator.canPop(context)) {
                Navigator.popUntil(context, (route) => route.isFirst);
              }
            },
            selectedIndex: selectedPage,
          ),
        );
      },
    );
  }
}
