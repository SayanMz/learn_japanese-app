package com.sayan.learnjapanese.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sayan.learnjapanese.data.translate
import com.sayan.learnjapanese.ui.components.ActionButton
import com.sayan.learnjapanese.ui.theme.englishFont
import com.sayan.learnjapanese.ui.theme.japaneseFont
import com.sayan.learnjapanese.util.TextToSpeechHelper
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job

@Composable
fun TranslatorScreen(
    ttsHelper: TextToSpeechHelper,
    translationEndpoint: String = "https://translate.googleapis.com/translate_a/single",
    translation: suspend (String) -> String = { text -> translate(text, translationEndpoint) },
    initialResult: String = ""
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    var input by remember { mutableStateOf("") }
    var result by remember { mutableStateOf(initialResult) }
    var loading by remember { mutableStateOf(false) }
    var translationJob by remember { mutableStateOf<Job?>(null) }
    val isDark = isSystemInDarkTheme()

    DisposableEffect(Unit) {
        onDispose { translationJob?.cancel() }
    }

    Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Translate, contentDescription = null, tint = Color(0xFF4285F4), modifier = Modifier.size(40.dp))
            Spacer(Modifier.width(8.dp))
            Text("Google Translator", fontSize = 26.sp, fontWeight = FontWeight.Bold, fontFamily = englishFont)
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
            colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF212121) else Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            shape = RoundedCornerShape(25.dp)
        ) {
            Row(Modifier.padding(20.dp)) {
                TextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f).height(120.dp),
                    placeholder = { Text("Type something here..", fontFamily = englishFont) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    textStyle = TextStyle(fontSize = 18.sp, fontFamily = englishFont)
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (input.isNotEmpty()) {
                        IconButton(onClick = { input = "" }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(20.dp))
                        }
                    }
                    IconButton(
                        onClick = { ttsHelper.speak(input, "en-US") },
                        modifier = Modifier.size(36.dp)
                    ) {
                        AnimatedContent(
                            targetState = ttsHelper.isSpeakingState.value && ttsHelper.speakingLangCode.value == "en-US",
                            transitionSpec = { scaleIn() + fadeIn() togetherWith scaleOut() + fadeOut() },
                            label = "audio icon en"
                        ) { isSpeaking ->
                            if (isSpeaking) {
                                Icon(Icons.Default.Stop, contentDescription = "Stop", tint = Color.Red, modifier = Modifier.size(24.dp))
                            } else {
                                Icon(
                                    Icons.Default.VolumeUp,
                                    contentDescription = "Speak",
                                    tint = if (isDark) Color.White.copy(alpha = 0.54f) else Color.Black.copy(alpha = 0.45f),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        ActionButton("Translate", "", listOf(Color(0xFF7C4DFF), Color(0xFF448AFF))) {
            if (input.trim().isEmpty() || !input.trim().matches(Regex("[A-Za-z ]+"))) {
                Toast.makeText(context, "Please type only english words", Toast.LENGTH_LONG).show()
            } else {
                loading = true
                translationJob?.cancel()
                translationJob = scope.launch {
                    try {
                        result = translation(input)
                    } finally {
                        loading = false
                    }
                }
            }
        }

        if (result.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(25.dp)
            ) {
                Box(Modifier.background(Brush.linearGradient(listOf(Color(0xFF00B09B), Color(0xFF96C93D))))) {
                    Row(Modifier.padding(25.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text("JAPANESE RESULT", color = Color.White.copy(.7f), fontFamily = englishFont, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(12.dp))
                            Text(result, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black, fontFamily = japaneseFont)
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton({ result = "" }, modifier = Modifier.background(Color.White.copy(0.18f), RoundedCornerShape(50))) { Icon(Icons.Default.Backspace, "Clear result", tint = Color.White) }
                            IconButton({ clipboard.setPrimaryClip(ClipData.newPlainText("translation", result)); Toast.makeText(context, "Text copied to clipboard!", Toast.LENGTH_SHORT).show() }, modifier = Modifier.background(Color.White.copy(0.18f), RoundedCornerShape(50))) { Icon(Icons.Default.ContentCopy, "Copy translation", tint = Color.White) }
                            IconButton({ ttsHelper.speak(result, "ja-JP") }, modifier = Modifier.background(Color.White.copy(0.18f), RoundedCornerShape(50))) {
                                AnimatedContent(
                                    targetState = ttsHelper.isSpeakingState.value && ttsHelper.speakingLangCode.value == "ja-JP",
                                    transitionSpec = { scaleIn() + fadeIn() togetherWith scaleOut() + fadeOut() },
                                    label = "audio icon ja"
                                ) { isSpeaking ->
                                    if (isSpeaking) {
                                        Icon(Icons.Default.Stop, contentDescription = "Stop result speech", tint = Color.Red)
                                    } else {
                                        Icon(Icons.Default.VolumeUp, "Speak result", tint = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
