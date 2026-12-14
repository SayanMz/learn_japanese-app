package com.sayan.learnjapanese.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

@Composable
fun LearnJapaneseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    neoTokyo: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        neoTokyo && darkTheme -> darkColorScheme(
            primary = Color(0xFFFF4081),
            secondary = Color(0xFF00E5FF),
            tertiary = Color(0xFFFFAB40),
            background = Color(0xFF120018),
            surface = Color(0xFF1E0B2B),
        )
        neoTokyo -> lightColorScheme(
            primary = Color(0xFFD81B60),
            secondary = Color(0xFF00838F),
            tertiary = Color(0xFFEF6C00),
            background = Color(0xFFFFF7FC),
            surface = Color(0xFFFFF7FC),
        )
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> darkColorScheme()
        else -> lightColorScheme()
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
