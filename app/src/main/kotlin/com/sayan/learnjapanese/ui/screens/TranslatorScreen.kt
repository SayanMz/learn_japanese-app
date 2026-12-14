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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sayan.learnjapanese.data.local.AppDatabase
import com.sayan.learnjapanese.data.local.LearningRepository
import com.sayan.learnjapanese.data.translate
import com.sayan.learnjapanese.ui.components.ActionButton
import com.sayan.learnjapanese.ui.theme.englishFont
import com.sayan.learnjapanese.ui.theme.japaneseFont
import com.sayan.learnjapanese.util.TextToSpeechHelper

@Composable
fun TranslatorScreen(
    ttsHelper: TextToSpeechHelper,
    translationEndpoint: String = "https://translate.googleapis.com/translate_a/single",
    translation: suspend (String) -> String = { text -> translate(text, translationEndpoint) },
    initialResult: String = "",
    repository: LearningRepository? = null,
) {
    val context = LocalContext.current
    val appRepository = remember(repository, context) { repository ?: LearningRepository(AppDatabase.get(context)) }
    val translatorViewModel: TranslatorViewModel = viewModel(
        factory = TranslatorViewModel.Factory(appRepository, translation, initialResult),
    )
    val uiState by translatorViewModel.uiState.collectAsStateWithLifecycle()
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val isDark = isSystemInDarkTheme()
    LaunchedEffect(uiState.error) { uiState.error?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() } }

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
                    value = uiState.input,
                    onValueChange = translatorViewModel::setInput,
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
                    if (uiState.input.isNotEmpty()) {
                        IconButton(onClick = translatorViewModel::clearInput, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(20.dp))
                        }
                    }
                    IconButton(
                        onClick = { ttsHelper.speak(uiState.input, "en-US") },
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

        ActionButton("Translate", "", listOf(Color(0xFF7C4DFF), Color(0xFF448AFF)), translatorViewModel::translate)

        if (uiState.loading) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
            }
        }

        if (uiState.result.isNotEmpty()) {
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
                            Text(uiState.result, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black, fontFamily = japaneseFont)
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(translatorViewModel::clearResult, modifier = Modifier.background(Color.White.copy(0.18f), RoundedCornerShape(50))) { Icon(Icons.Default.Backspace, "Clear result", tint = Color.White) }
                            IconButton({ clipboard.setPrimaryClip(ClipData.newPlainText("translation", uiState.result)); translatorViewModel.saveCurrentResult(); Toast.makeText(context, "Text copied to clipboard!", Toast.LENGTH_SHORT).show() }, modifier = Modifier.background(Color.White.copy(0.18f), RoundedCornerShape(50))) { Icon(Icons.Default.ContentCopy, "Copy translation", tint = Color.White) }
                            IconButton({ ttsHelper.speak(uiState.result, "ja-JP") }, modifier = Modifier.background(Color.White.copy(0.18f), RoundedCornerShape(50))) {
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

        if (uiState.savedHistory.isNotEmpty()) {
            Text("SAVED TRANSLATIONS", fontFamily = englishFont, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            uiState.savedHistory.take(5).forEach { saved ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF212121) else Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(saved.sourceText, fontFamily = englishFont, color = if (isDark) Color.White else Color.Black)
                        Text(saved.japaneseText, fontFamily = japaneseFont, fontSize = 20.sp, color = if (isDark) Color.White else Color.Black)
                    }
                }
            }
        }
    }
}
