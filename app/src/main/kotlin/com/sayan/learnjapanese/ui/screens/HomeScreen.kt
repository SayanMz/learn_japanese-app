package com.sayan.learnjapanese.ui.screens

import android.widget.Toast
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.sayan.learnjapanese.ui.components.ActionButton
import com.sayan.learnjapanese.worker.DailyStudyScheduler

@Composable
fun HomeScreen(go: (String) -> Unit) {
    val context = LocalContext.current
    val preferences = remember { context.getSharedPreferences("learn_japanese", 0) }
    var reminderEnabled by remember { mutableStateOf(preferences.getBoolean(REMINDER_ENABLED_KEY, false)) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            reminderEnabled = false
            preferences.edit().putBoolean(REMINDER_ENABLED_KEY, false).apply()
            DailyStudyScheduler.cancel(context)
        }
    }
    LazyColumn(Modifier.fillMaxSize().padding(vertical = 20.dp)) {
        item {
            Card(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
                        Text("Daily study reminder", style = MaterialTheme.typography.titleMedium)
                        Text("Get one Japanese word every day", style = MaterialTheme.typography.bodyMedium)
                    }
                    Switch(
                        modifier = Modifier.testTag("daily-reminder-toggle"),
                        checked = reminderEnabled,
                        onCheckedChange = { enabled ->
                            reminderEnabled = enabled
                            preferences.edit().putBoolean(REMINDER_ENABLED_KEY, enabled).apply()
                            if (enabled) {
                                DailyStudyScheduler.schedule(context)
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                ) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else DailyStudyScheduler.cancel(context)
                        },
                    )
                }
            }
        }
        item { ActionButton("Hiragana", "がな", listOf(Color(0xFFFF80E5), Color(0xFFE040FB))) { go("hiragana") } }
        item { ActionButton("Katakana", "カナ", listOf(Color(0xFF7C4DFF), Color(0xFF448AFF))) { go("katakana") } }
        item { ActionButton("Quiz", "クイズ", listOf(Color(0xFF00B09B), Color(0xFF96C93D))) { go("quiz") } }
        item { ActionButton("Kana Tracing", "書く", listOf(Color(0xFFFF4081), Color(0xFFFFAB40))) { go("tracing") } }
        item { ActionButton("Kanji", "漢字", listOf(Color(0xFF00B09B), Color(0xFF96C93D))) { Toast.makeText(context, "Kanji coming soon", Toast.LENGTH_SHORT).show() } }
        item { ActionButton("Furigana", "ふが", listOf(Color(0xFFF09819), Color(0xFFEDDE5D))) { Toast.makeText(context, "Furigana coming soon", Toast.LENGTH_SHORT).show() } }
    }
}

private const val REMINDER_ENABLED_KEY = "dailyStudyReminderEnabled"
