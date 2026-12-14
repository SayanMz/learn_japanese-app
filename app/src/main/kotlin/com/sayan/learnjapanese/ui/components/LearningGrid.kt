package com.sayan.learnjapanese.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import com.sayan.learnjapanese.data.Entry
import com.sayan.learnjapanese.data.local.AppDatabase
import com.sayan.learnjapanese.data.local.LearningRepository
import com.sayan.learnjapanese.ui.screens.LessonViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sayan.learnjapanese.ui.theme.englishFont
import com.sayan.learnjapanese.ui.theme.japaneseFont

@Composable
fun LearningGrid(
    title: String,
    entries: List<Entry>,
    key: String,
    back: () -> Unit,
    speak: (String) -> Unit,
    prefs: android.content.SharedPreferences,
    categories: Boolean = false,
    animalIcon: @Composable ((String) -> Unit)? = null,
    repository: LearningRepository? = null,
) {
    var selected by remember { mutableStateOf("All") }
    val context = LocalContext.current
    val lessonRepository = remember(repository, context) { repository ?: LearningRepository(AppDatabase.get(context)) }
    val lessonViewModel: LessonViewModel = viewModel(factory = LessonViewModel.Factory(lessonRepository, key))
    val lessonState by lessonViewModel.uiState.collectAsStateWithLifecycle()
    val learned = lessonState.learnedItems
    LaunchedEffect(Unit) { lessonRepository.migrateLegacyProgress(prefs, key) }
    val isDark = isSystemInDarkTheme()

    PageTop(title, back, reset = { lessonViewModel.reset(); prefs.edit().remove(key).apply() }) {
        Column {
            if (categories) {
                Row(Modifier.horizontalScroll(rememberScrollState()).padding(10.dp)) {
                    listOf("All","Vowels","K-Group","S-Group","T-Group","N-Group","H-Group","M-Group","Y-Group","R-Group","W-Group").forEach {
                        FilterChip(
                            selected = selected == it,
                            onClick = { selected = it },
                            label = {
                                Text(
                                    it,
                                    color = if (selected == it) Color.White else Color.Black.copy(alpha = 0.87f),
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = englishFont
                                )
                            },
                            modifier = Modifier.padding(end = 8.dp),
                            shape = RoundedCornerShape(30.dp),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected == it,
                                borderColor = Color(0xFF2196F3),
                                selectedBorderColor = Color(0xFF2196F3),
                                borderWidth = 2.dp,
                                selectedBorderWidth = 2.dp
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color(0xFFEEEEEE),
                                selectedContainerColor = Color(0xFF4CAF50),
                            ),
                            leadingIcon = null
                        )
                    }
                }
            }

            BoxWithConstraints {
                val cols = if (maxWidth < 520.dp && animalIcon != null) 2 else if (animalIcon != null) 3 else 4
                LazyVerticalGrid(GridCells.Fixed(cols), Modifier.padding(15.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(entries.filter { selected == "All" || it.group == selected }) { e ->
                        if (animalIcon != null) {
                            val isLearned = learned.contains(e.en)
                            Box(Modifier.aspectRatio(if (cols == 2) 0.95f else 0.85f).clip(RoundedCornerShape(25.dp)).background(if (isDark) Color(0xFF212121) else Color.White).border(5.dp, if (isLearned) Color.Green else Color.Blue, RoundedCornerShape(25.dp)).clickable { speak(e.jp); lessonViewModel.markLearned(e.en); prefs.edit().putStringSet(key, learned + e.en).apply() }, contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxSize().padding(12.dp)) {
                                    Box(Modifier.size(50.dp).clip(RoundedCornerShape(50)).border(2.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(50)), contentAlignment = Alignment.Center) {
                                        animalIcon(e.en)
                                    }
                                    Text(e.jp, fontSize = 30.sp, fontWeight = FontWeight.Bold, fontFamily = japaneseFont, color = if (isDark) Color.White else Color.Black.copy(0.87f))
                                    Text("${e.en}\n(${e.romaji})", textAlign = TextAlign.Center, fontFamily = englishFont, fontSize = 15.sp, color = if (isDark) Color.White.copy(0.7f) else Color.Black.copy(0.54f))
                                }
                            }
                        } else {
                            SquareCard(e.en, e.jp, learned.contains(e.jp)) {
                                speak(e.jp)
                                lessonViewModel.markLearned(e.jp)
                                prefs.edit().putStringSet(key, learned + e.jp).apply()
                            }
                        }
                    }
                }
            }
        }
    }
}
