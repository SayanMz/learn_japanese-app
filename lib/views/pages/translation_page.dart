import 'dart:io';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_tts/flutter_tts.dart';
import 'package:learn_japanese/theme/app_typography.dart';
import 'package:learn_japanese/views/widgets/neumorphic_button.dart';
import 'package:share_plus/share_plus.dart';
import 'package:translator/translator.dart';

class TranslatorPage extends StatefulWidget {
  const TranslatorPage({super.key});

  @override
  State<TranslatorPage> createState() => _TranslatorPageState();
}

class _TranslatorPageState extends State<TranslatorPage>
    with AutomaticKeepAliveClientMixin {
  @override
  bool get wantKeepAlive => true;

  final TextEditingController _controller = TextEditingController();
  final GoogleTranslator _googleTranslator = GoogleTranslator();
  final FlutterTts _flutterTts = FlutterTts();

  String _translatedText = "";
  bool _isLoading = false;
  bool _isTtsReady = false;
  bool _isSpeaking = false;
  String? _speakingLangCode;

  @override
  void initState() {
    super.initState();
    _initTts();
  }

  Future<void> _initTts() async {
    await _flutterTts.setLanguage("ja-JP");
    await _flutterTts.setSpeechRate(0.5);
    await _flutterTts.setPitch(1.2);
    await _flutterTts.awaitSpeakCompletion(true);

    _flutterTts.setStartHandler(() {
      if (!mounted) return;
      setState(() => _isSpeaking = true);
    });

    _flutterTts.setCompletionHandler(() {
      if (!mounted) return;
      setState(() {
        _isSpeaking = false;
        _speakingLangCode = null;
      });
    });

    _flutterTts.setCancelHandler(() {
      if (!mounted) return;
      setState(() {
        _isSpeaking = false;
        _speakingLangCode = null;
      });
    });

    _flutterTts.setErrorHandler((message) {
      if (!mounted) return;
      setState(() {
        _isSpeaking = false;
        _speakingLangCode = null;
      });
    });

    Future.delayed(const Duration(seconds: 1), () => _checkJapaneseVoice());

    setState(() => _isTtsReady = true);
  }

  Future<void> _checkJapaneseVoice() async {
    List<dynamic> languages = await _flutterTts.getLanguages;

    if (!languages.contains("ja-JP")) {
      _showLanguageDialog();
    }
  }

  void _showLanguageDialog() {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text("Language Pack Missing"),
        content: const Text("Please install the Japanese Speech Pack."),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text("OK"),
          ),
        ],
      ),
    );
  }

  bool isEnglishWord(String text) {
    if (text.trim().isEmpty || _controller.text != "en-US") {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          duration: Duration(seconds: 5),
          behavior: SnackBarBehavior.floating,
          content: Text('Please type only english words'),
        ),
      );
      return false;
    }
    return true;
  }

  Future<void> _handleTranslation(String text) async {
    if (isEnglishWord(text) == false) return;

    setState(() => _isLoading = true);

    try {
      var translation = await _googleTranslator.translate(
        _controller.text,
        from: 'en',
        to: 'ja',
      );
      setState(() => _translatedText = translation.text);
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text(
            "Please check your internet connection",
          ),
          duration: Duration(seconds: 5),
          behavior: SnackBarBehavior.fixed,
        ),
      );
    } finally {
      setState(() => _isLoading = false);
    }
  }

  Future<void> _speak(String text, String langCode) async {
    if (text.trim().isEmpty || !_isTtsReady) return;

    if (_isSpeaking) {
      await _flutterTts.stop();
    }

    if (langCode == "ja-JP") {
      await _flutterTts.setLanguage("ja-JP");
      await _flutterTts.setPitch(1.2);
      await _flutterTts.setSpeechRate(0.4);
    } else {
      await _flutterTts.setLanguage("en-US");
      await _flutterTts.setPitch(1.0);
      await _flutterTts.setSpeechRate(0.5);
    }

    if (mounted) {
      setState(() {
        _isSpeaking = true;
        _speakingLangCode = langCode;
      });
    }

    await _flutterTts.speak(text);
  }

  Future<void> _stopSpeaking() async {
    await _flutterTts.stop();
    if (!mounted) return;
    setState(() {
      _isSpeaking = false;
      _speakingLangCode = null;
    });
  }

  Widget _buildActionIcon({
    Key? key,
    required VoidCallback onPressed,
    required IconData icon,
    required Color iconColor,
    required bool isDark,
    double size = 36,
    bool onGradient = false,
  }) {
    final Color backgroundColor = onGradient
        ? Colors.white.withOpacity(isDark ? 0.16 : 0.18)
        : (isDark ? Colors.white12 : Colors.black12);
    final Color borderColor = onGradient
        ? Colors.white.withOpacity(0.28)
        : (isDark ? Colors.white24 : Colors.black12);
    final List<BoxShadow> shadows = [
      BoxShadow(
        color: onGradient
            ? Colors.black.withOpacity(isDark ? 0.28 : 0.18)
            : Colors.black.withOpacity(isDark ? 0.18 : 0.1),
        blurRadius: onGradient ? 14 : 10,
        offset: const Offset(0, 4),
      ),
    ];

    return Container(
      key: key,
      margin: const EdgeInsets.symmetric(vertical: 4),
      decoration: BoxDecoration(
        color: backgroundColor,
        shape: BoxShape.circle,
        border: Border.all(color: borderColor),
        boxShadow: shadows,
      ),
      child: IconButton(
        splashRadius: 24,
        onPressed: onPressed,
        icon: Icon(
          icon,
          color: iconColor,
          size: size,
        ),
      ),
    );
  }

  Widget _buildSpeakToggleButton({
    required Key key,
    required bool isActive,
    required VoidCallback onSpeak,
    required bool isDark,
    double size = 36,
    bool onGradient = false,
  }) {
    return AnimatedSwitcher(
      duration: const Duration(milliseconds: 180),
      transitionBuilder: (child, animation) {
        return FadeTransition(
          opacity: animation,
          child: ScaleTransition(scale: animation, child: child),
        );
      },
      child: _buildActionIcon(
        key: key,
        onPressed: isActive ? _stopSpeaking : onSpeak,
        icon: isActive ? Icons.stop : Icons.volume_up,
        iconColor: isActive
            ? Colors.redAccent
            : onGradient
                ? Colors.white
                : isDark
                    ? Colors.white54
                    : Colors.black45,
        size: size,
        isDark: isDark,
        onGradient: onGradient,
      ),
    );
  }

  Widget _buildTranslatedResultCard({required bool isDark}) {
    return Container(
      width: double.infinity,
      margin: const EdgeInsets.symmetric(horizontal: 20),
      padding: const EdgeInsets.all(25),
      decoration: BoxDecoration(
        gradient: const LinearGradient(
          colors: [Color(0xFF00B09B), Color(0xFF96C93D)],
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
        ),
        borderRadius: BorderRadius.circular(25),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            'JAPANESE RESULT',
            style: AppTypography.japanese(
              fontSize: 15,
              fontWeight: FontWeight.bold,
              color: Colors.white.withValues(alpha: 0.7),
            ),
          ),
          const SizedBox(height: 12),
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              Expanded(
                child: Text(
                  _translatedText,
                  style: AppTypography.japanese(
                    color: Colors.white,
                    fontSize: 24,
                    fontWeight: FontWeight.w900,
                  ),
                ),
              ),
              Column(
                mainAxisSize: MainAxisSize.max,
                children: [
                  _buildActionIcon(
                    onPressed: () => setState(() {
                      _translatedText = " ";
                    }),
                    icon: Icons.backspace_rounded,
                    iconColor: Colors.white,
                    size: 35,
                    isDark: isDark,
                    onGradient: true,
                  ),
                  const SizedBox(height: 8),
                  _buildActionIcon(
                    onPressed: () async {
                      if (Platform.isWindows) {
                        await Clipboard.setData(
                            ClipboardData(text: _translatedText));
                        ScaffoldMessenger.of(context).showSnackBar(
                          const SnackBar(
                            content: Text("Text copied to clipboard!"),
                            behavior: SnackBarBehavior.floating,
                            duration: Duration(seconds: 5),
                          ),
                        );
                      } else {
                        Share.share(_translatedText);
                        ScaffoldMessenger.of(context)
                            .showSnackBar(const SnackBar(
                          content: Text("Text copied to clipboard!"),
                          duration: Duration(seconds: 2),
                          behavior: SnackBarBehavior.floating,
                        ));
                      }
                    },
                    icon: Icons.content_paste,
                    iconColor: Colors.white,
                    size: 36,
                    isDark: isDark,
                    onGradient: true,
                  ),
                  const SizedBox(height: 8),
                  _buildSpeakToggleButton(
                    key: ValueKey(_isSpeaking && _speakingLangCode == "ja-JP"),
                    isActive: _isSpeaking && _speakingLangCode == "ja-JP",
                    onSpeak: () => _speak(_translatedText, "ja-JP"),
                    isDark: isDark,
                    size: 36,
                    onGradient: true,
                  ),
                ],
              ),
            ],
          ),
        ],
      ),
    );
  }

  Widget _buildEnglishInputCard({required bool isDark}) {
    return Container(
      margin: const EdgeInsets.only(left: 20, right: 20, bottom: 20),
      padding: const EdgeInsets.all(20),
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
        children: [
          Expanded(
            child: TextField(
              controller: _controller,
              maxLines: 4,
              style: AppTypography.english(fontSize: 18),
              decoration: InputDecoration(
                hintText: 'Type something here..',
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
          Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              _buildSpeakToggleButton(
                key: ValueKey(_isSpeaking && _speakingLangCode == "en-US"),
                isActive: _isSpeaking && _speakingLangCode == "en-US",
                onSpeak: () {
                  if (isEnglishWord(_controller.text)) {
                    _speak(_controller.text, "en-US");
                  }
                },
                isDark: isDark,
                size: 35,
              ),
            ],
          ),
        ],
      ),
    );
  }

  @override
  void dispose() {
    _controller.dispose();
    _flutterTts.stop();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    super.build(context);

    final isDark = Theme.of(context).brightness == Brightness.dark;
    return Scaffold(
      body: SingleChildScrollView(
        child: Column(
          children: [
            Container(
              margin: const EdgeInsets.only(left: 25, bottom: 5, top: 35),
              child: Row(children: [
                const Icon(
                  Icons.g_translate_rounded,
                  size: 40.0,
                  color: Color(0xFF4285F4),
                ),
                Text(
                  'Google Translator',
                  style: AppTypography.english(
                    fontSize: 20.0,
                    fontWeight: FontWeight.bold,
                  ),
                )
              ]),
            ),
            _buildEnglishInputCard(isDark: isDark),
            _isLoading
                ? const CircularProgressIndicator()
                : Padding(
                    padding: const EdgeInsets.symmetric(horizontal: 20),
                    child: ConstrainedBox(
                      constraints: const BoxConstraints(maxWidth: 420),
                      child: NeumorphicButton(
                        text: 'Translate',
                        fontSize: 28.0,
                        width: double.infinity,
                        height: 88.0,
                        margin: EdgeInsets.zero,
                        isUpperCase: true,
                        alignment: MainAxisAlignment.center,
                        trailingLetter: '',
                        gradientColors: const [
                          Color(0xFF7C4DFF),
                          Color(0xFF448AFF)
                        ],
                        onTap: () => _handleTranslation(_controller.text),
                      ),
                    ),
                  ),
            const SizedBox(height: 30),
            if (_translatedText.isNotEmpty)
              _buildTranslatedResultCard(isDark: isDark),
          ],
        ),
      ),
    );
  }
}
