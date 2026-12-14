package com.sayan.learnjapanese.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sayan.learnjapanese.data.Entry
import com.sayan.learnjapanese.data.alphabet
import com.sayan.learnjapanese.data.katakana
import com.sayan.learnjapanese.ui.components.PageTop
import com.sayan.learnjapanese.ui.theme.japaneseFont
import com.sayan.learnjapanese.util.TextToSpeechHelper

@Composable
fun TracingScreen(ttsHelper: TextToSpeechHelper, back: () -> Unit) {
    val characters = remember { alphabet + katakana }
    var index by remember { mutableStateOf(0) }
    var strokes by remember { mutableStateOf<List<List<Offset>>>(emptyList()) }
    var activeStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
    val character: Entry = characters[index]
    val haptic = LocalHapticFeedback.current

    PageTop("Kana Tracing", back) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Text(character.jp, fontSize = 76.sp, color = Color.Gray.copy(alpha = 0.28f), fontFamily = japaneseFont, fontWeight = FontWeight.Bold)
                IconButton(onClick = { ttsHelper.speak(character.jp, "ja-JP") }) {
                    Icon(Icons.Default.VolumeUp, contentDescription = "Play kana audio")
                }
            }
            Box(
                Modifier.fillMaxWidth().height(330.dp).background(Color.White, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(character.jp, fontSize = 230.sp, color = Color.LightGray.copy(alpha = 0.25f), fontFamily = japaneseFont)
                Canvas(
                    Modifier.fillMaxSize().testTag("tracing-canvas").pointerInput(index) {
                        detectDragGestures(
                            onDragStart = { activeStroke = listOf(it) },
                            onDrag = { change, _ ->
                                change.consume()
                                activeStroke = activeStroke + change.position
                            },
                            onDragEnd = {
                                if (activeStroke.size > 1) strokes = strokes + listOf(activeStroke)
                                activeStroke = emptyList()
                            },
                            onDragCancel = { activeStroke = emptyList() },
                        )
                    },
                ) {
                    (strokes + listOf(activeStroke)).forEach { points -> drawSmoothStroke(points) }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { index = (index - 1 + characters.size) % characters.size; strokes = emptyList(); activeStroke = emptyList() }, modifier = Modifier.weight(1f)) { Text("Previous") }
                Button(onClick = { index = (index + 1) % characters.size; strokes = emptyList(); activeStroke = emptyList() }, modifier = Modifier.weight(1f)) { Text("Next") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    if (strokes.isNotEmpty()) strokes = strokes.dropLast(1)
                }, modifier = Modifier.weight(1f)) { Text("Undo last stroke") }
                Button(onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    strokes = emptyList()
                    activeStroke = emptyList()
                }, modifier = Modifier.weight(1f)) { Text("Clear canvas") }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSmoothStroke(points: List<Offset>) {
    if (points.size < 2) return
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) {
            val previous = points[i - 1]
            val current = points[i]
            quadraticBezierTo(previous.x, previous.y, (previous.x + current.x) / 2f, (previous.y + current.y) / 2f)
        }
        lineTo(points.last().x, points.last().y)
    }
    drawPath(path, Color(0xFF1565C0), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}
