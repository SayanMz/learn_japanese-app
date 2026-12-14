package com.example.learn_japanese.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.learn_japanese.ui.theme.englishFont

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PageTop(title: String, back: () -> Unit, reset: (() -> Unit)? = null, content: @Composable () -> Unit) {
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(title, fontSize = 26.sp, fontWeight = FontWeight.Bold, fontFamily = englishFont, color = Color.White) },
                navigationIcon = { IconButton(back) { Icon(Icons.Default.ArrowBack, "Back", tint = Color.White) } },
                actions = {
                    if (reset != null) {
                        IconButton(reset) { Icon(Icons.Default.Refresh, "Reset progress", tint = Color.White) }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF4CAF50))
            )
        }
    ) { pad ->
        Box(Modifier.padding(pad)) { content() }
    }
}
