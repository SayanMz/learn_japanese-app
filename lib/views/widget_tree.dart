import 'package:flutter/material.dart';
import 'package:learn_japanese/data/constants.dart';
import 'package:learn_japanese/data/notifiers.dart';
import 'package:learn_japanese/theme/app_typography.dart';
import 'package:learn_japanese/views/pages/home_page.dart';
import 'package:learn_japanese/views/pages/translation_page.dart';
import 'package:learn_japanese/views/widgets/navbar_widget.dart';
import 'package:shared_preferences/shared_preferences.dart';

class WidgetTree extends StatefulWidget {
  const WidgetTree({super.key, required this.title});
  
  final String title;

  @override
  State<WidgetTree> createState() => _WidgetTreeState();
}

class _WidgetTreeState extends State<WidgetTree> {
  late final PageController _pageController;
  static const List<Widget> _pages = [
    HomePage(),
    TranslatorPage(),
  ];

  @override
  void initState() {
    super.initState();
    _pageController = PageController(initialPage: selectedPageNotifier.value);
    selectedPageNotifier.addListener(_handlePageChange);
  }

  void _handlePageChange() {
    if (!_pageController.hasClients) return;

    _pageController.animateToPage(
      selectedPageNotifier.value,
      duration: const Duration(milliseconds: 400),
      curve: Curves.easeInOutQuart,
    );
  }

  @override
  void dispose() {
    selectedPageNotifier.removeListener(_handlePageChange);
    _pageController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text(
          widget.title,
          style: AppTypography.english(
            textStyle: Theme.of(context).appBarTheme.titleTextStyle,
            fontWeight: FontWeight.bold,
            fontSize: 30.0,
          ),
        ),
        actions: [
          IconButton(onPressed: () async {
            isDarkModeNotifier.value = !isDarkModeNotifier.value;
            final SharedPreferences prefs = await SharedPreferences.getInstance();
            await prefs.setBool(KConstants.themeModeKey, isDarkModeNotifier.value);
          }, icon: ValueListenableBuilder(valueListenable: isDarkModeNotifier, builder: (context, isDarkMode, child) {
            return Icon(isDarkMode ? Icons.dark_mode : Icons.light_mode);
          },))
        ],      
      ),
      body: ValueListenableBuilder<int>(
        valueListenable: selectedPageNotifier,
        builder: (context, selectedPage, child) {
          return PageView(
            controller: _pageController,
            physics: const BouncingScrollPhysics(),
            onPageChanged: (page) {
              if (selectedPageNotifier.value != page) {
                selectedPageNotifier.value = page;
              }
            },
            children: _pages,
          );
        },
      ),
      bottomNavigationBar: const NavbarWidget(),
    );

  }
}
