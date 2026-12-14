package com.sayan.learnjapanese.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.material3.ColorProviders
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.sayan.learnjapanese.MainActivity
import com.sayan.learnjapanese.data.animals
import androidx.compose.material3.lightColorScheme

private val WORD_KEY = stringPreferencesKey("word")
private val ROMAJI_KEY = stringPreferencesKey("romaji")
private val MEANING_KEY = stringPreferencesKey("meaning")

class WordOfDayWidget : GlanceAppWidget() {
    override val stateDefinition: GlanceStateDefinition<Preferences> = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val state = currentState<Preferences>()
            val word = state[WORD_KEY] ?: animals.first().jp
            val romaji = state[ROMAJI_KEY] ?: animals.first().romaji
            val meaning = state[MEANING_KEY] ?: animals.first().en
            GlanceTheme(ColorProviders(lightColorScheme())) {
                Column(
                    GlanceModifier.fillMaxSize().clickable(actionStartActivity<MainActivity>()).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Japanese word of the day", style = TextStyle(fontSize = 13.sp))
                    Text(word, style = TextStyle(fontSize = 28.sp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("$romaji — $meaning", style = TextStyle(fontSize = 13.sp))
                        Spacer(GlanceModifier.width(8.dp))
                        Button("Refresh", actionRunCallback<RefreshWordCallback>())
                    }
                }
            }
        }
    }
}

class RefreshWordCallback : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val entry = animals.random()
        updateAppWidgetState(context, glanceId) { state ->
            state[WORD_KEY] = entry.jp
            state[ROMAJI_KEY] = entry.romaji
            state[MEANING_KEY] = entry.en
        }
        WordOfDayWidget().update(context, glanceId)
    }
}

class WordOfDayWidgetReceiver : androidx.glance.appwidget.GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WordOfDayWidget()
}
