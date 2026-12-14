package com.example.learn_japanese.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.learn_japanese.ui.components.ActionButton
import com.example.learn_japanese.ui.components.PageTop

@Composable
fun WordsScreen(go: (String) -> Unit, back: () -> Unit) {
    val context = LocalContext.current
    PageTop("Learning Hiragana", back, null) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            listOf(
                "Colors" to "colors",
                "Animals" to "animals",
                "Birds" to "",
                "Foods" to "",
                "Places" to "",
                "Countries" to "",
                "Insects" to "",
                "Trees" to "",
                "Flowers" to "",
                "Shapes" to ""
            ).forEach { (a, p) ->
                ActionButton(a, "", listOf(Color(0xFF4776E6), Color(0xFFADD8E6))) {
                    if (p.isEmpty()) Toast.makeText(context, "$a coming soon", Toast.LENGTH_SHORT).show()
                    else go(p)
                }
            }
        }
    }
}
