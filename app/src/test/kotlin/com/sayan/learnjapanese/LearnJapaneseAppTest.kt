package com.sayan.learnjapanese

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.sayan.learnjapanese.ui.screens.LearnJapaneseApp
import com.sayan.learnjapanese.ui.theme.LearnJapaneseTheme
import com.sayan.learnjapanese.util.TextToSpeechHelper
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LearnJapaneseAppTest {
    @get:Rule val compose = createComposeRule()
    private lateinit var helper: TextToSpeechHelper

    @Before fun setUp() {
        ApplicationProvider.getApplicationContext<android.content.Context>()
            .getSharedPreferences("learn_japanese", 0).edit().clear().commit()
        helper = TextToSpeechHelper(ApplicationProvider.getApplicationContext())
    }

    @After fun tearDown() { helper.shutdown() }

    @Test fun homeNavigatesToHiraganaAndBack() {
        compose.setContent { LearnJapaneseTheme(dynamicColor = false) { LearnJapaneseApp(helper) } }
        compose.onNodeWithText("Hiragana").performClick()
        compose.onNodeWithText("Learning Hiragana ひ").assertIsDisplayed()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText("Hiragana").assertIsDisplayed()
    }

    @Test fun hiraganaRoutesToNumbersWordsAndColorsAndBack() {
        compose.setContent { LearnJapaneseTheme(dynamicColor = false) { LearnJapaneseApp(helper) } }
        compose.onNodeWithText("Hiragana").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Numbers").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Words").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Colors").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Color Vocabulary").assertIsDisplayed()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText("Colors").assertIsDisplayed()
    }

    @Test fun bottomBarNavigatesToTranslator() {
        compose.setContent { LearnJapaneseTheme(dynamicColor = false) { LearnJapaneseApp(helper) } }
        compose.onNodeWithText("Google Translate").performClick()
        compose.onNodeWithText("Google Translator").assertIsDisplayed()
    }

    @Test fun darkModeTogglePersistsPreference() {
        val prefs = ApplicationProvider.getApplicationContext<android.content.Context>()
            .getSharedPreferences("learn_japanese", 0)
        compose.setContent { LearnJapaneseTheme(dynamicColor = false) { LearnJapaneseApp(helper) } }
        val initial = prefs.getBoolean("themeModeKey", true)
        compose.onNodeWithContentDescription("Toggle dark mode").performClick()
        assertTrue(prefs.contains("themeModeKey"))
        assertFalse(prefs.getBoolean("themeModeKey", initial) == initial)
    }

    @Test fun fiveTitleTapsPersistNeoTokyoTheme() {
        val prefs = ApplicationProvider.getApplicationContext<android.content.Context>()
            .getSharedPreferences("learn_japanese", 0)
        compose.setContent { LearnJapaneseTheme(dynamicColor = false) { LearnJapaneseApp(helper) } }
        repeat(5) { compose.onNodeWithText("Learn Japanese").performClick() }
        assertTrue(prefs.getBoolean("neoTokyoThemeKey", false))
    }
}
