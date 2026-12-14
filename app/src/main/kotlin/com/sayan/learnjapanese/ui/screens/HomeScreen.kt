package com.sayan.learnjapanese.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.sayan.learnjapanese.ui.components.ActionButton

@Composable
fun HomeScreen(go: (String) -> Unit) {
    val context = LocalContext.current
    LazyColumn(Modifier.fillMaxSize().padding(vertical = 20.dp)) {
        item { ActionButton("Hiragana", "がな", listOf(Color(0xFFFF80E5), Color(0xFFE040FB))) { go("hiragana") } }
        item { ActionButton("Katakana", "カナ", listOf(Color(0xFF7C4DFF), Color(0xFF448AFF))) { go("katakana") } }
        item { ActionButton("Quiz", "クイズ", listOf(Color(0xFF00B09B), Color(0xFF96C93D))) { go("quiz") } }
        item { ActionButton("Kanji", "漢字", listOf(Color(0xFF00B09B), Color(0xFF96C93D))) { Toast.makeText(context, "Kanji coming soon", Toast.LENGTH_SHORT).show() } }
        item { ActionButton("Furigana", "ふが", listOf(Color(0xFFF09819), Color(0xFFEDDE5D))) { Toast.makeText(context, "Furigana coming soon", Toast.LENGTH_SHORT).show() } }
    }
}
