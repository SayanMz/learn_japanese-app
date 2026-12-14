package com.example.learn_japanese.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import java.util.Locale

class TextToSpeechHelper(private val context: Context) {
    private val _isSpeakingState = mutableStateOf(false)
    val isSpeakingState: State<Boolean> = _isSpeakingState

    private val _speakingLangCode = mutableStateOf<String?>(null)
    val speakingLangCode: State<String?> = _speakingLangCode

    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                if ((tts?.isLanguageAvailable(Locale.JAPAN) ?: -1) >= TextToSpeech.LANG_AVAILABLE) {
                    tts?.language = Locale.JAPAN
                }

                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeakingState.value = true
                    }
                    override fun onDone(utteranceId: String?) {
                        _isSpeakingState.value = false
                        _speakingLangCode.value = null
                    }
                    override fun onError(utteranceId: String?) {
                        _isSpeakingState.value = false
                        _speakingLangCode.value = null
                    }
                })
            }
        }
    }

    fun speak(text: String, langCode: String = "ja-JP") {
        if (text.isBlank()) return

        if (_isSpeakingState.value) {
            tts?.stop()
        }

        if (langCode == "ja-JP") {
            if ((tts?.isLanguageAvailable(Locale.JAPAN) ?: -1) < TextToSpeech.LANG_AVAILABLE) {
                Toast.makeText(context, "Please install the Japanese Speech Pack.", Toast.LENGTH_LONG).show()
                return
            }
            tts?.language = Locale.JAPAN
            tts?.setPitch(1.2f)
            tts?.setSpeechRate(0.8f)
        } else {
            tts?.language = Locale.US
            tts?.setPitch(1.0f)
            tts?.setSpeechRate(1.0f)
        }

        _speakingLangCode.value = langCode
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "utterance_$langCode")
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }

    internal fun onUtteranceStartForTesting() { _isSpeakingState.value = true }
    internal fun onUtteranceDoneForTesting() {
        _isSpeakingState.value = false
        _speakingLangCode.value = null
    }
    internal fun onUtteranceErrorForTesting() {
        _isSpeakingState.value = false
        _speakingLangCode.value = null
    }
}
