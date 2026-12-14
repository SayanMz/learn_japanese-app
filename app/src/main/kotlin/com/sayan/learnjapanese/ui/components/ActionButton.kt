package com.sayan.learnjapanese.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.sayan.learnjapanese.ui.theme.englishFont
import com.sayan.learnjapanese.ui.theme.japaneseFont

@Composable
fun ActionButton(text: String, trailing: String, colors: List<Color>, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.95f else 1f, label = "press", animationSpec = tween(100))
    val shadowBlur by animateDpAsState(if (pressed) 4.dp else 12.dp, label = "shadowBlur", animationSpec = tween(200))
    val shadowOffsetY by animateDpAsState(if (pressed) 2.dp else 6.dp, label = "shadowOffset", animationSpec = tween(200))

    val currentColors = if (pressed) colors.map { it.copy(alpha = 0.8f) } else colors
    val dark = isSystemInDarkTheme()
    val haptic = LocalHapticFeedback.current
    val shadowColor = if (dark) Color.Black.copy(alpha = 0.45f) else Color.Black.copy(alpha = 0.2f)
    val borderColor = if (dark) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.12f)

    Row(Modifier
        .padding(horizontal = 20.dp, vertical = 15.dp)
        .fillMaxWidth()
        .height(135.dp)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            this.shadowElevation = shadowBlur.toPx()
            this.shape = RoundedCornerShape(30.dp)
            this.clip = true
            this.ambientShadowColor = shadowColor
            this.spotShadowColor = shadowColor
        }
        .border(1.5.dp, borderColor, RoundedCornerShape(30.dp))
        .background(Brush.linearGradient(currentColors))
        .clickable(interactionSource = interactionSource, indication = null) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        }
        .padding(horizontal = 25.dp),
        Arrangement.SpaceBetween,
        Alignment.CenterVertically
    ) {
        Text(text, color = Color.White, fontSize = 35.sp, fontWeight = FontWeight.Black, fontFamily = englishFont)
        if (trailing.isNotEmpty()) Text(trailing, color = Color.White.copy(.7f), fontSize = 30.sp, fontFamily = japaneseFont)
    }
}
