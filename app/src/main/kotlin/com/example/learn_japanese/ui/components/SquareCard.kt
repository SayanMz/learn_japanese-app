package com.example.learn_japanese.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.learn_japanese.ui.theme.englishFont
import com.example.learn_japanese.ui.theme.japaneseFont
import kotlin.math.abs
import kotlin.math.pow

class SquircleShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = Path()
        val width = size.width
        val height = size.height
        val steps = 360
        val centerX = width / 2f
        val centerY = height / 2f
        val a = width / 2f
        val b = height / 2f
        val n = 3.0 // The exponent for the superellipse curve

        for (i in 0 until steps) {
            val theta = Math.toRadians(i.toDouble())
            val cosTheta = Math.cos(theta)
            val sinTheta = Math.sin(theta)

            val x = centerX + a * abs(cosTheta).pow(2.0 / n).toFloat() * Math.signum(cosTheta).toFloat()
            val y = centerY + b * abs(sinTheta).pow(2.0 / n).toFloat() * Math.signum(sinTheta).toFloat()

            if (i == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }
        path.close()
        return Outline.Generic(path)
    }
}

@Composable
fun SquareCard(en: String, jp: String, learned: Boolean, onClick: () -> Unit) {
    val dark = isSystemInDarkTheme()
    val borderColor = if (learned) Color.Green else Color.Blue
    val borderWidth = if (learned) 5.dp else 3.dp
    val englishColor = if (dark) Color(0xFF795548) else Color.Black.copy(alpha = 0.26f)
    val japaneseColor = if (dark) Color(0xFFFFEB3B) else Color.Black.copy(alpha = 0.87f)

    Box(Modifier
        .fillMaxWidth()
        .aspectRatio(1f)
        .graphicsLayer {
            shadowElevation = 10f
            shape = SquircleShape()
            clip = true
        }
        .background(MaterialTheme.colorScheme.surface)
        .border(borderWidth, borderColor, SquircleShape())
        .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(en, fontSize = 18.sp, fontWeight = FontWeight.Black, color = englishColor, fontFamily = englishFont)
            Spacer(Modifier.height(4.dp))
            Text(jp, fontSize = 34.sp, fontWeight = FontWeight.Bold, color = japaneseColor, fontFamily = japaneseFont)
        }
    }
}
