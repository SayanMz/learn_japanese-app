import 'package:flutter/material.dart';
import 'package:learn_japanese/theme/app_typography.dart';

class NeumorphicButton extends StatefulWidget {
  final String text, trailingLetter;
  final double fontSize;
  final double width, height;
  final EdgeInsets margin;
  final bool isUpperCase;
  final MainAxisAlignment alignment;
  final List<Color> gradientColors;
  final VoidCallback onTap;

  const NeumorphicButton({
    super.key,
    required this.text,
    this.fontSize = 35.0,
    this.width = double.infinity,
    this.height = 135,
    this.margin = const EdgeInsets.symmetric(horizontal: 20.0, vertical: 15.0),
    this.alignment = MainAxisAlignment.spaceBetween,
    this.isUpperCase = false,
    required this.trailingLetter,
    required this.gradientColors,
    required this.onTap,
  });

  @override
  State<NeumorphicButton> createState() => _NeumorphicButtonState();
}

class _NeumorphicButtonState extends State<NeumorphicButton> {
  bool _isPressed = false;

  @override
  Widget build(BuildContext context) {
    final isDark = Theme.of(context).brightness == Brightness.dark;

    return GestureDetector(
      onTapDown: (_) => setState(() => _isPressed = true),
      onTapUp: (_) => setState(() => _isPressed = false),
      onTapCancel: () => setState(() => _isPressed = false),
      onTap: widget.onTap,
      child: AnimatedScale(
        scale: _isPressed ? 0.95 : 1.0,
        duration: const Duration(milliseconds: 100),
        child: AnimatedContainer(
          duration: const Duration(milliseconds: 200),
          height: widget.height,
          width: widget.width,
          margin: widget.margin,
          decoration: BoxDecoration(
            gradient: LinearGradient(
              colors: _isPressed
                  ? [
                      widget.gradientColors[0].withValues(alpha: 0.8),
                      widget.gradientColors[1].withValues(alpha: 0.8),
                    ]
                  : widget.gradientColors,
              begin: Alignment.topLeft,
              end: Alignment.bottomRight,
            ),
            borderRadius: BorderRadius.circular(30),
            boxShadow: [
              BoxShadow(
                color: isDark ? Colors.black45 : Colors.black.withValues(alpha: 0.2),
                offset: Offset(0, _isPressed ? 2 : 6),
                blurRadius: _isPressed ? 4 : 12,
              )
            ],
            border: Border.all(
              color: isDark ? Colors.white10 : Colors.black12,
              width: 1.5,
            ),
          ),
          child: LayoutBuilder(
            builder: (context, constraints) {
              final hasTrailingLetter = widget.trailingLetter.trim().isNotEmpty;
              final horizontalPadding = constraints.maxWidth < 240 ? 16.0 : 25.0;

              return Padding(
                padding: EdgeInsets.symmetric(horizontal: horizontalPadding),
                child: Row(
                  mainAxisAlignment: widget.alignment,
                  children: [
                    Expanded(
                      child: FittedBox(
                        fit: BoxFit.scaleDown,
                        alignment: hasTrailingLetter
                            ? Alignment.centerLeft
                            : Alignment.center,
                        child: Text(
                          widget.isUpperCase
                              ? widget.text.toUpperCase()
                              : widget.text,
                          maxLines: 1,
                          textAlign: hasTrailingLetter
                              ? TextAlign.left
                              : TextAlign.center,
                          style: AppTypography.english(
                            fontWeight: FontWeight.w900,
                            fontSize: widget.fontSize,
                            color: Colors.white,
                            letterSpacing: 1.5,
                          ),
                        ),
                      ),
                    ),
                    if (hasTrailingLetter) const SizedBox(width: 12),
                    if (hasTrailingLetter)
                      Flexible(
                        child: FittedBox(
                          fit: BoxFit.scaleDown,
                          alignment: Alignment.centerRight,
                          child: Text(
                            widget.trailingLetter,
                            maxLines: 1,
                            textAlign: TextAlign.right,
                            style: AppTypography.japanese(
                              fontSize: 30,
                              fontWeight: FontWeight.w500,
                              color: Colors.white.withValues(alpha: 0.7),
                            ),
                          ),
                        ),
                      ),
                  ],
                ),
              );
            },
          ),
        ),
      ),
    );
  }
}
