package com.sayan.learnjapanese

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.sayan.learnjapanese.ui.screens.TracingScreen
import com.sayan.learnjapanese.ui.theme.LearnJapaneseTheme
import com.sayan.learnjapanese.util.TextToSpeechHelper
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TracingScreenTest {
    @get:Rule val compose = createComposeRule()
    private lateinit var ttsHelper: TextToSpeechHelper

    @Before fun setUp() { ttsHelper = TextToSpeechHelper(ApplicationProvider.getApplicationContext()) }
    @After fun tearDown() { ttsHelper.shutdown() }

    @Test fun tracingRendersGuideAndMovesToNextCharacter() {
        compose.setContent { LearnJapaneseTheme(dynamicColor = false) { TracingScreen(ttsHelper, {}) } }
        compose.onAllNodesWithText("あ").assertCountEquals(2)
        compose.onNodeWithText("Next").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onAllNodesWithText("い").assertCountEquals(2)
    }

    @Test fun tracingClearCanvasButtonIsAvailable() {
        compose.setContent { LearnJapaneseTheme(dynamicColor = false) { TracingScreen(ttsHelper, {}) } }
        compose.onNodeWithText("Clear canvas").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithText("Undo last stroke").performClick()
    }
}
