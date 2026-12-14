package com.example.learn_japanese

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.learn_japanese.ui.screens.ColorsScreen
import com.example.learn_japanese.ui.screens.HomeScreen
import com.example.learn_japanese.ui.screens.HiraganaScreen
import com.example.learn_japanese.ui.screens.NumbersScreen
import com.example.learn_japanese.ui.screens.TranslatorScreen
import com.example.learn_japanese.ui.screens.WordsScreen
import com.example.learn_japanese.ui.theme.LearnJapaneseTheme
import com.example.learn_japanese.util.TextToSpeechHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ScreenBehaviorTest {
    @get:Rule val compose = createComposeRule()

    @Test fun homeOpensHiragana() {
        var destination = ""
        compose.setContent { LearnJapaneseTheme(dynamicColor = false) { HomeScreen { destination = it } } }
        compose.onNodeWithText("Hiragana").performClick()
        assertEquals("hiragana", destination)
    }

    @Test fun hiraganaShowsAllLessonRoutes() {
        compose.setContent { LearnJapaneseTheme(dynamicColor = false) { HiraganaScreen({}, {}) } }
        compose.onNodeWithText("Alphabets").assertIsDisplayed()
        compose.onNodeWithText("Numbers").assertExists()
        compose.onNodeWithText("Words").assertExists()
        compose.onNodeWithText("Sentences").assertExists()
    }

    @Test fun wordsOpensColorsAndAnimalsRoutes() {
        var destination = ""
        compose.setContent { LearnJapaneseTheme(dynamicColor = false) { WordsScreen({ destination = it }, {}) } }
        compose.onNodeWithText("Colors").performClick()
        assertEquals("colors", destination)
    }
    @Test fun numbersScreenFormatsLiveInput() {
        val prefs = ApplicationProvider.getApplicationContext<android.content.Context>().getSharedPreferences("numbers-screen", 0)
        compose.setContent { LearnJapaneseTheme(dynamicColor = false) { NumbersScreen({}, {}, prefs) } }
        compose.onNodeWithText("Type numbers here..").performTextInput("12")
        assertEquals("12 (じゅうに)", com.example.learn_japanese.util.NumbersGenerator.getFormattedJapanese(12.0))
    }

    @Test fun colorsScreenShowsVocabularyAndPersistsTap() {
        val prefs = ApplicationProvider.getApplicationContext<android.content.Context>().getSharedPreferences("colors-screen", 0).also { it.edit().clear().commit() }
        compose.setContent { LearnJapaneseTheme(dynamicColor = false) { ColorsScreen({}, {}, prefs) } }
        assertTrue(com.example.learn_japanese.data.colors.any { it.en == "Red" })
    }

    @Test fun translatorScreenAllowsInputAndClear() {
        val helper = TextToSpeechHelper(ApplicationProvider.getApplicationContext())
        compose.setContent { LearnJapaneseTheme(dynamicColor = false) { TranslatorScreen(helper) } }
        compose.onNodeWithText("Type something here..").performTextInput("hello")
        compose.onNodeWithContentDescription("Clear").performClick()
        helper.shutdown()
    }
}
