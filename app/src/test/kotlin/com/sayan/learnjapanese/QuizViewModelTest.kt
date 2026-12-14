package com.sayan.learnjapanese

import androidx.test.core.app.ApplicationProvider
import com.sayan.learnjapanese.data.local.AppDatabase
import com.sayan.learnjapanese.data.local.LearningRepository
import com.sayan.learnjapanese.util.TextToSpeechHelper
import com.sayan.learnjapanese.ui.screens.QuizViewModel
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class QuizViewModelTest {
    private lateinit var database: AppDatabase
    private lateinit var tts: TextToSpeechHelper

    @Before fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        database = AppDatabase.inMemory(context)
        tts = TextToSpeechHelper(context)
    }

    @After fun tearDown() { tts.shutdown(); database.close() }

    @Test fun questionHasFourChoicesAndCorrectAnswerUpdatesScoreAndStreak() = runTest {
        val viewModel = QuizViewModel(LearningRepository(database), tts)
        advanceUntilIdle()
        val question = viewModel.uiState.value.question
        assertNotNull(question)
        viewModel.answer(question!!.choices.first { it.jp == question.prompt.jp })
        assertEquals(1, viewModel.uiState.value.score)
        assertEquals(1, viewModel.uiState.value.streak)
        assertEquals(true, viewModel.uiState.value.lastAnswerCorrect)
        assertEquals(4, question.choices.size)
    }

    @Test fun wrongAnswerResetsStreakWithoutIncreasingScore() = runTest {
        val viewModel = QuizViewModel(LearningRepository(database), tts)
        advanceUntilIdle()
        val question = viewModel.uiState.value.question!!
        viewModel.answer(question.choices.first { it.jp != question.prompt.jp })
        assertEquals(0, viewModel.uiState.value.score)
        assertEquals(0, viewModel.uiState.value.streak)
        assertEquals(false, viewModel.uiState.value.lastAnswerCorrect)
    }
}
