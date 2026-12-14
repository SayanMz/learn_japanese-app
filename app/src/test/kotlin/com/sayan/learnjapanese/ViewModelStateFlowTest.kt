package com.sayan.learnjapanese

import androidx.test.core.app.ApplicationProvider
import com.sayan.learnjapanese.data.local.AppDatabase
import com.sayan.learnjapanese.data.local.LearningRepository
import com.sayan.learnjapanese.ui.screens.LessonViewModel
import com.sayan.learnjapanese.ui.screens.TranslatorViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class ViewModelStateFlowTest {
    private lateinit var database: AppDatabase
    private lateinit var repository: LearningRepository

    @Before fun setUp() {
        database = AppDatabase.inMemory(ApplicationProvider.getApplicationContext())
        repository = LearningRepository(database)
    }

    @After fun tearDown() {
        Dispatchers.resetMain()
        database.close()
    }

    @Test fun lessonViewModelEmitsLearnedAndResetState() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val viewModel = LessonViewModel(repository, "hiragana")
        assertEquals(true, viewModel.uiState.value.loading)
        advanceUntilIdle()
        assertEquals(emptySet<String>(), viewModel.uiState.value.learnedItems)
        viewModel.markLearned("あ")
        advanceUntilIdle()
        assertEquals(setOf("あ"), viewModel.uiState.value.learnedItems)
        viewModel.reset()
        advanceUntilIdle()
        assertEquals(emptySet<String>(), viewModel.uiState.value.learnedItems)
    }

    @Test fun translatorViewModelEmitsSuccessAndHistory() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val viewModel = TranslatorViewModel(repository, { "こんにちは" })
        viewModel.setInput("hello")
        viewModel.translate()
        advanceUntilIdle()
        assertEquals("こんにちは", viewModel.uiState.value.result)
        assertEquals("hello", viewModel.uiState.value.savedHistory.first().sourceText)
    }

    @Test fun translatorViewModelEmitsLoadingThenSuccess() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val gate = CompletableDeferred<Unit>()
        val viewModel = TranslatorViewModel(repository, translator = {
            gate.await()
            "こんにちは"
        })
        viewModel.setInput("hello")
        viewModel.translate()
        runCurrent()
        assertEquals(true, viewModel.uiState.value.loading)
        gate.complete(Unit)
        advanceUntilIdle()
        assertEquals(false, viewModel.uiState.value.loading)
        assertEquals("こんにちは", viewModel.uiState.value.result)
    }

    @Test fun translatorViewModelEmitsValidationError() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val viewModel = TranslatorViewModel(repository, translator = { "never called" })
        viewModel.setInput("こんにちは")
        viewModel.translate()
        assertEquals("Please type only english words", viewModel.uiState.value.error)
        assertEquals(false, viewModel.uiState.value.loading)
    }
}
