package com.sayan.learnjapanese

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.sayan.learnjapanese.ui.screens.LearnJapaneseApp
import com.sayan.learnjapanese.data.local.LearningRepository
import com.sayan.learnjapanese.util.TextToSpeechHelper
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var ttsHelper: TextToSpeechHelper
    @Inject lateinit var learningRepository: LearningRepository
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LearnJapaneseApp(ttsHelper, learningRepository)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}
