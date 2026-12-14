package com.sayan.learnjapanese.ui.screens

import android.content.SharedPreferences
import android.widget.Toast
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sayan.learnjapanese.data.numbers
import com.sayan.learnjapanese.data.local.AppDatabase
import com.sayan.learnjapanese.data.local.LearningRepository
import com.sayan.learnjapanese.ui.components.PageTop
import com.sayan.learnjapanese.ui.components.SquareCard
import com.sayan.learnjapanese.ui.theme.englishFont
import com.sayan.learnjapanese.util.NumbersGenerator
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun NumbersScreen(back: () -> Unit, speak: (String) -> Unit, prefs: SharedPreferences, repository: LearningRepository? = null) {
    val context = LocalContext.current
    var value by remember { mutableStateOf("") }
    var result by remember { mutableStateOf(" ") }
    val lessonRepository = remember(repository, context) { repository ?: LearningRepository(AppDatabase.get(context)) }
    val lessonViewModel: LessonViewModel = viewModel(factory = LessonViewModel.Factory(lessonRepository, "learnedNumbers"))
    val lessonState by lessonViewModel.uiState.collectAsStateWithLifecycle()
    val learned = lessonState.learnedItems
    LaunchedEffect(Unit) { lessonRepository.migrateLegacyProgress(prefs, "learnedNumbers") }
    val isDark = isSystemInDarkTheme()

    PageTop("Learning Hiragana", back, reset = {
        lessonViewModel.reset()
        prefs.edit().remove("learnedNumbers").apply()
        Toast.makeText(context, "Progress reset", Toast.LENGTH_SHORT).show()
    }) {
        Column(Modifier.fillMaxSize().imePadding()) {
            LazyVerticalGrid(
                GridCells.Fixed(4),
                Modifier.weight(1f).padding(horizontal = 15.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(numbers) { e ->
                    SquareCard("${e.en}=${e.romaji}", e.jp, learned.contains(e.jp)) {
                        speak(e.jp)
                        lessonViewModel.markLearned(e.jp)
                        prefs.edit().putStringSet("learnedNumbers", learned + e.jp).apply()
                    }
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 12.dp, top = 4.dp)
                    .height(165.dp),
                shape = RoundedCornerShape(25.dp),
                colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF212121) else Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    TextField(
                        value = value,
                        onValueChange = { inputStr ->
                            val filtered = inputStr.filter { c -> c.isDigit() || c == '.' }
                            value = filtered
                            result = if (filtered.isEmpty()) " " else NumbersGenerator.getFormattedJapanese(filtered.toDoubleOrNull() ?: 0.0)
                        },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        placeholder = { Text("Type numbers here..", fontFamily = englishFont) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        maxLines = 5,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        textStyle = TextStyle(fontSize = 18.sp, fontFamily = englishFont)
                    )

                    Row(
                        modifier = Modifier.padding(bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { if (result.isNotBlank()) value = result }) {
                            Icon(Icons.Default.Translate, contentDescription = "Translate", tint = Color(0xFF2196F3), modifier = Modifier.size(30.dp))
                        }
                        IconButton(onClick = { if (result.isNotBlank()) speak(result) }) {
                            Icon(Icons.Default.VolumeUp, contentDescription = "Speak", modifier = Modifier.size(30.dp))
                        }
                    }
                }
            }
        }
    }
}
