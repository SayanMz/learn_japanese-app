package com.example.learn_japanese.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.learn_japanese.R
import com.example.learn_japanese.ui.components.ActionButton
import com.example.learn_japanese.ui.components.PageTop

@Composable
fun HiraganaScreen(go: (String) -> Unit, back: () -> Unit) {
    val context = LocalContext.current
    PageTop("Learning Hiragana ひ", back, null) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Image(
                painterResource(R.drawable.bg),
                null,
                Modifier.padding(20.dp).fillMaxWidth().height(190.dp).clip(RoundedCornerShape(30.dp)),
                contentScale = ContentScale.Crop
            )
            listOf("Alphabets" to "alphabets", "Numbers" to "numbers", "Words" to "words", "Sentences" to "").forEach { (a, p) ->
                ActionButton(a, "", listOf(Color(0xFF4776E6), Color(0xFF8E54E9))) {
                    if (p.isEmpty()) Toast.makeText(context, "$a coming soon", Toast.LENGTH_SHORT).show()
                    else go(p)
                }
            }
        }
    }
}
