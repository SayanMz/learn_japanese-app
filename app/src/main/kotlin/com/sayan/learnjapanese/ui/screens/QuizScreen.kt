package com.sayan.learnjapanese.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sayan.learnjapanese.data.local.AppDatabase
import com.sayan.learnjapanese.data.local.LearningRepository
import com.sayan.learnjapanese.ui.components.PageTop
import com.sayan.learnjapanese.ui.theme.englishFont
import com.sayan.learnjapanese.ui.theme.japaneseFont
import com.sayan.learnjapanese.util.TextToSpeechHelper

@Composable
fun QuizScreen(ttsHelper: TextToSpeechHelper, back: () -> Unit, repository: LearningRepository? = null) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val appRepository = androidx.compose.runtime.remember(repository, context) { repository ?: LearningRepository(AppDatabase.get(context)) }
    val viewModel: QuizViewModel = viewModel(factory = QuizViewModelFactory(appRepository, ttsHelper))
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    val haptic = LocalHapticFeedback.current
    PageTop("Japanese Quiz", back, reset = viewModel::restart) {
        Column(
            Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Score: ${state.score}   Streak: ${state.streak}   Best: ${state.bestScore}", fontFamily = englishFont, fontWeight = FontWeight.Bold)
            state.question?.let { question ->
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFF00B09B))) {
                    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("What does this mean?", color = Color.White, fontFamily = englishFont)
                        Text(question.prompt.jp, color = Color.White, fontSize = 42.sp, fontFamily = japaneseFont, fontWeight = FontWeight.Bold)
                        IconButton(onClick = viewModel::speakQuestion) { Icon(Icons.Default.VolumeUp, "Play Japanese audio", tint = Color.White) }
                    }
                }
                question.choices.forEach { choice ->
                    Button(onClick = {
                        val correct = choice.jp == question.prompt.jp
                        val milestone = correct && (state.streak + 1) % 5 == 0
                        val feedback = when {
                            milestone -> HapticFeedbackType.LongPress
                            correct -> HapticFeedbackType.TextHandleMove
                            else -> HapticFeedbackType.LongPress
                        }
                        haptic.performHapticFeedback(feedback)
                        viewModel.answer(choice)
                    }, enabled = !state.answered, modifier = Modifier.fillMaxWidth()) {
                        Text(choice.en.ifBlank { choice.romaji }, fontFamily = englishFont)
                    }
                }
                state.lastAnswerCorrect?.let { correct ->
                    Text(if (correct) "Correct!" else "Try the next one", color = if (correct) Color(0xFF2E7D32) else Color(0xFFC62828), fontWeight = FontWeight.Bold)
                    Button(onClick = viewModel::nextQuestion) { Text("Next question") }
                }
            }
        }
    }
}

private class QuizViewModelFactory(private val repository: LearningRepository, private val ttsHelper: TextToSpeechHelper) : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T =
        QuizViewModel(repository, ttsHelper) as T
}
