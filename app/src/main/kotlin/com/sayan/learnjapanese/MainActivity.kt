package com.sayan.learnjapanese

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.sayan.learnjapanese.ui.screens.LearnJapaneseApp
import com.sayan.learnjapanese.util.TextToSpeechHelper

class MainActivity : ComponentActivity() {
    private lateinit var ttsHelper: TextToSpeechHelper
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ttsHelper = TextToSpeechHelper(this)
        setContent {
            LearnJapaneseApp(ttsHelper)
        }
    }

    override fun onDestroy() {
        ttsHelper.shutdown()
        super.onDestroy()
    }
}
