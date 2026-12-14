package com.sayan.learnjapanese.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sayan.learnjapanese.data.Entry
import com.sayan.learnjapanese.data.alphabet
import com.sayan.learnjapanese.data.animals
import com.sayan.learnjapanese.data.colors
import com.sayan.learnjapanese.data.katakana
import com.sayan.learnjapanese.data.local.LearningRepository
import com.sayan.learnjapanese.data.numbers
import com.sayan.learnjapanese.util.TextToSpeechHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizQuestion(val prompt: Entry, val choices: List<Entry>)

data class QuizUiState(
    val question: QuizQuestion? = null,
    val score: Int = 0,
    val streak: Int = 0,
    val bestScore: Int = 0,
    val answered: Boolean = false,
    val lastAnswerCorrect: Boolean? = null,
)

@HiltViewModel
class QuizViewModel @Inject constructor(
    repository: LearningRepository,
    ttsHelper: TextToSpeechHelper,
) : QuizViewModelBase(repository, { ttsHelper.speak(it, "ja-JP") }, Random.Default)

open class QuizViewModelBase(
    private val repository: LearningRepository,
    private val speakJapanese: (String) -> Unit,
    private val random: Random,
) : ViewModel() {
    private val pool = (alphabet + katakana + animals + colors + numbers).distinctBy { it.jp }
    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    init {
        nextQuestion()
        viewModelScope.launch {
            repository.observeQuizStats().collect { stats -> _uiState.update { it.copy(bestScore = stats.bestScore) } }
        }
    }

    fun nextQuestion() {
        val prompt = pool.random(random)
        val distractors = pool.filter { it.jp != prompt.jp }.shuffled(random).take(3)
        _uiState.update { it.copy(question = QuizQuestion(prompt, (distractors + prompt).shuffled(random)), answered = false, lastAnswerCorrect = null) }
    }

    fun answer(choice: Entry) {
        val state = _uiState.value
        if (state.answered || state.question == null) return
        val correct = choice.jp == state.question.prompt.jp
        val score = if (correct) state.score + 1 else state.score
        val streak = if (correct) state.streak + 1 else 0
        _uiState.update { it.copy(score = score, streak = streak, bestScore = maxOf(it.bestScore, score), answered = true, lastAnswerCorrect = correct) }
        if (score > state.bestScore) viewModelScope.launch { repository.saveBestQuizScore(score) }
    }

    fun speakQuestion() { _uiState.value.question?.prompt?.jp?.let(speakJapanese) }
    fun restart() { _uiState.value = QuizUiState(bestScore = _uiState.value.bestScore); nextQuestion() }
}
