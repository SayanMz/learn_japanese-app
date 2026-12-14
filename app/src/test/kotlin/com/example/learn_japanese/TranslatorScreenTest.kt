package com.example.learn_japanese

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.learn_japanese.ui.screens.TranslatorScreen
import com.example.learn_japanese.ui.theme.LearnJapaneseTheme
import com.example.learn_japanese.util.TextToSpeechHelper
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TranslatorScreenTest {
    @get:Rule val compose = createComposeRule()
    @Test fun successfulResultSupportsCopyClearAndSpeak() {
        val helper = TextToSpeechHelper(ApplicationProvider.getApplicationContext())
        compose.setContent {
            LearnJapaneseTheme(dynamicColor = false) {
                TranslatorScreen(helper, initialResult = "こんにちは")
            }
        }
        compose.onAllNodesWithText("こんにちは").assertCountEquals(1)

        compose.onNodeWithContentDescription("Copy translation").performClick()
        compose.onNodeWithContentDescription("Speak result").performClick()
        compose.onNodeWithContentDescription("Clear result").performClick()
        helper.shutdown()
    }
}
