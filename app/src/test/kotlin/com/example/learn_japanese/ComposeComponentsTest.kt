package com.example.learn_japanese

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.learn_japanese.data.Entry
import com.example.learn_japanese.ui.components.ActionButton
import com.example.learn_japanese.ui.components.LearningGrid
import com.example.learn_japanese.ui.components.PageTop
import com.example.learn_japanese.ui.components.SquareCard
import com.example.learn_japanese.ui.theme.LearnJapaneseTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ComposeComponentsTest {
    @get:Rule val compose = createComposeRule()

    @Test fun actionButtonRendersAndClicks() {
        var clicked = false
        compose.setContent { LearnJapaneseTheme(dynamicColor = false) { ActionButton("Test", "テスト", emptyList()) { clicked = true } } }
        compose.onNodeWithText("Test").assertIsDisplayed().performClick()
        assertTrue(clicked)
    }

    @Test fun pageTopBackAndResetCallbacksWork() {
        var back = false; var reset = false
        compose.setContent { LearnJapaneseTheme(dynamicColor = false) { PageTop("Title", { back = true }, { reset = true }) {} } }
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithContentDescription("Reset progress").performClick()
        assertTrue(back && reset)
    }

    @Test fun squareCardClickCallbackWorks() {
        var clicked = false
        compose.setContent { LearnJapaneseTheme(dynamicColor = false) { SquareCard("ka", "か", false) { clicked = true } } }
        compose.onNodeWithText("か").performClick()
        assertTrue(clicked)
    }

    @Test fun learningGridFiltersAndPersistsLearnedEntry() {
        val prefs = ApplicationProvider.getApplicationContext<android.content.Context>().getSharedPreferences("grid-test", 0).also { it.edit().clear().commit() }
        compose.setContent { LearnJapaneseTheme(dynamicColor = false) { LearningGrid("Learning", listOf(Entry("a", "あ", "a", "Vowels"), Entry("ka", "か", "ka", "K-Group")), "learned", {}, {}, prefs, true) } }
        compose.onNodeWithText("あ").assertIsDisplayed().performClick()
        assertTrue(prefs.getStringSet("learned", emptySet())!!.contains("あ"))
    }
}
