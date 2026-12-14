package com.sayan.learnjapanese

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.sayan.learnjapanese.data.local.AppDatabase
import com.sayan.learnjapanese.data.local.LearningRepository
import com.sayan.learnjapanese.data.local.SavedTranslation
import com.sayan.learnjapanese.ui.screens.TranslatorScreen
import com.sayan.learnjapanese.ui.theme.LearnJapaneseTheme
import com.sayan.learnjapanese.util.TextToSpeechHelper
import org.junit.Rule
import org.junit.Test
import kotlinx.coroutines.runBlocking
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

    @Test fun rendersSavedTranslationHistoryFromRoom() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val database = AppDatabase.inMemory(context)
        database.savedTranslationDao().insert(SavedTranslation(sourceText = "hello", japaneseText = "こんにちは"))
        val helper = TextToSpeechHelper(context)
        compose.setContent {
            LearnJapaneseTheme(dynamicColor = false) {
                TranslatorScreen(helper, repository = LearningRepository(database))
            }
        }
        compose.waitForIdle()
        compose.onNodeWithText("SAVED TRANSLATIONS").assertIsDisplayed()
        compose.onNodeWithText("hello").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("こんにちは").performScrollTo().assertIsDisplayed()
        helper.shutdown()
        database.close()
    }
}
