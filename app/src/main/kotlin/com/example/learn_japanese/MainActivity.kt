package com.example.learn_japanese

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.learn_japanese.ui.screens.LearnJapaneseApp
import com.example.learn_japanese.util.TextToSpeechHelper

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
