package com.sayan.learnjapanese.ui.screens

import android.content.SharedPreferences
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sayan.learnjapanese.data.colors
import com.sayan.learnjapanese.data.local.AppDatabase
import com.sayan.learnjapanese.data.local.LearningRepository
import com.sayan.learnjapanese.ui.components.PageTop
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sayan.learnjapanese.ui.theme.englishFont
import com.sayan.learnjapanese.ui.theme.japaneseFont

@Composable
fun ColorsScreen(back: () -> Unit, speak: (String) -> Unit, prefs: SharedPreferences, repository: LearningRepository? = null) {
    val context = LocalContext.current
    val lessonRepository = remember(repository, context) { repository ?: LearningRepository(AppDatabase.get(context)) }
    val lessonViewModel: LessonViewModel = viewModel(factory = LessonViewModel.Factory(lessonRepository, "learnedColors"))
    val lessonState by lessonViewModel.uiState.collectAsStateWithLifecycle()
    val learned = lessonState.learnedItems
    LaunchedEffect(Unit) { lessonRepository.migrateLegacyProgress(prefs, "learnedColors") }
    val isDark = isSystemInDarkTheme()

    PageTop("Color Vocabulary", back, reset = { lessonViewModel.reset(); prefs.edit().remove("learnedColors").apply(); Toast.makeText(context, "Progress reset", Toast.LENGTH_SHORT).show() }) {
        BoxWithConstraints {
            val cols = if (maxWidth < 520.dp) 2 else 3
            LazyVerticalGrid(GridCells.Fixed(cols), Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(colors) { e ->
                    val isLearned = learned.contains(e.en)
                    Box(Modifier.aspectRatio(if (cols == 2) 0.95f else 0.85f).clip(RoundedCornerShape(25.dp)).background(if (isDark) Color(0xFF212121) else Color.White).border(5.dp, if (isLearned) Color.Green else Color.Blue, RoundedCornerShape(25.dp)).clickable { speak(e.jp); lessonViewModel.markLearned(e.en); prefs.edit().putStringSet("learnedColors", learned + e.en).apply() }, contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxSize().padding(12.dp)) {
                            Box(Modifier.size(50.dp).clip(RoundedCornerShape(50)).background(colorFor(e.en)).border(2.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(50)))
                            Text(e.jp, fontSize = 30.sp, fontWeight = FontWeight.Bold, fontFamily = japaneseFont, color = if (isDark) Color.White else Color.Black.copy(0.87f))
                            Text("${e.en}\n(${e.romaji})", textAlign = TextAlign.Center, fontFamily = englishFont, fontSize = 15.sp, color = if (isDark) Color.White.copy(0.7f) else Color.Black.copy(0.54f))
                        }
                    }
                }
            }
        }
    }
}

private fun colorFor(name: String) = when (name) {
    "Red" -> Color(0xFFFF5252)
    "Blue" -> Color(0xFF448AFF)
    "White" -> Color.White
    "Black" -> Color.Black
    "Yellow" -> Color.Yellow
    "Green" -> Color(0xFF69F0AE)
    "Purple" -> Color(0xFFE040FB)
    "Pink" -> Color(0xFFFF4081)
    "Orange" -> Color(0xFFFFAB40)
    "Brown" -> Color(0xFF795548)
    "Gray" -> Color.Gray
    "Sky Blue" -> Color(0xFF40C4FF)
    "Gold" -> Color(0xFFFFD700)
    "Silver" -> Color(0xFFC0C0C0)
    "Beige" -> Color(0xFFF5F5DC)
    "Navy" -> Color(0xFF000080)
    "Olive" -> Color(0xFF808000)
    "Maroon" -> Color(0xFF800000)
    "Turquoise" -> Color(0xFF40E0D0)
    else -> Color(0xFFFFFDD0)
}
