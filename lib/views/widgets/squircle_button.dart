import 'package:flutter/material.dart';
import 'package:learn_japanese/theme/app_typography.dart';
import 'package:learn_japanese/views/widgets/ttsService.dart';

class SquircleButton extends StatefulWidget {
  final String englishAlphabet, japaneseAlphabet;
  final bool isLearned;
  final VoidCallback onPressed;

  const SquircleButton(
      {super.key,
      required this.englishAlphabet,
      required this.japaneseAlphabet,
      required this.isLearned,
      required this.onPressed});

  @override
  State<SquircleButton> createState() => _SquircleButtonState();
}

class _SquircleButtonState extends State<SquircleButton> {

  @override
  void initState() {
    super.initState();
  }

  @override
  Widget build(BuildContext context) {
        final isDark = Theme.of(context).brightness == Brightness.dark;
    return ElevatedButton(
      onPressed: () {
        TtsService.speak(widget.japaneseAlphabet);
        widget.onPressed();
      },
      style: ElevatedButton.styleFrom(
        elevation: 10,
        shape: const RoundedSuperellipseBorder(
          borderRadius: BorderRadius.all(Radius.circular(50)),
        ),
        padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 10),
        // Progress tracking is done here
        side: widget.isLearned
            ? const BorderSide(color: Colors.green, width: 5)
            : BorderSide(color: Colors.blue, width: 3),
      ),
      child: LayoutBuilder(
        builder: (context, constraints) {
          final isCompact = constraints.maxWidth < 95 || constraints.maxHeight < 95;

          return Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Flexible(
                child: FittedBox(
                  fit: BoxFit.scaleDown,
                  child: Text(
                    widget.englishAlphabet,
                    maxLines: 1,
                    textAlign: TextAlign.center,
                    style: AppTypography.english(
                      fontWeight: FontWeight.w900,
                      fontSize: isCompact ? 18 : 24,
                      color: isDark ? Colors.brown :
                       Colors.black26,
                      letterSpacing: 1.2,
                    ),
                  ),
                ),
              ),
              SizedBox(height: isCompact ? 4 : 8),
              Flexible(
                flex: 2,
                child: FittedBox(
                  fit: BoxFit.scaleDown,
                  child: Text(
                    widget.japaneseAlphabet,
                    maxLines: 1,
                    textAlign: TextAlign.center,
                    style: AppTypography.japanese(
                      fontSize: isCompact ? 34 : 42,
                      fontWeight: FontWeight.bold,
                      color: isDark ? Colors.yellow :
                       Colors.black87.withValues(alpha: 0.7),
                    ),
                  ),
                ),
              ),
            ],
          );
        },
      ),
    );
  }
}
