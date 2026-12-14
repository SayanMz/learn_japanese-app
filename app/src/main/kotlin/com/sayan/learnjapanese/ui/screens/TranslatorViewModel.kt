package com.sayan.learnjapanese.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sayan.learnjapanese.data.local.LearningRepository
import com.sayan.learnjapanese.data.local.SavedTranslation
import com.sayan.learnjapanese.data.TranslateService
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TranslatorUiState(
    val input: String = "",
    val result: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val savedHistory: List<SavedTranslation> = emptyList(),
)

@HiltViewModel
class TranslatorViewModel @Inject constructor(
    private val repository: LearningRepository,
    private val translateService: TranslateService,
) : ViewModel() {
    private val translator: suspend (String) -> String = translateService::translate
    private val _uiState = MutableStateFlow(TranslatorUiState())
    val uiState: StateFlow<TranslatorUiState> = _uiState.asStateFlow()

    constructor(repository: LearningRepository, translator: suspend (String) -> String, initialResult: String = "") :
        this(repository, TranslateService(translator)) {
        _uiState.value = TranslatorUiState(result = initialResult)
    }

    init {
        viewModelScope.launch {
            repository.observeSavedTranslations().collect { history -> _uiState.update { it.copy(savedHistory = history) } }
        }
    }

    fun setInput(value: String) = _uiState.update { it.copy(input = value, error = null) }

    fun clearInput() = setInput("")

    fun clearResult() = _uiState.update { it.copy(result = "") }

    fun translate() {
        val source = uiState.value.input.trim()
        if (source.isEmpty() || !source.matches(Regex("[A-Za-z ]+"))) {
            _uiState.update { it.copy(error = "Please type only english words") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            runCatching { translator(source) }
                .onSuccess { japanese ->
                    if (japanese.startsWith("Please check")) {
                        _uiState.update { it.copy(result = "", loading = false, error = japanese) }
                    } else {
                        _uiState.update { it.copy(result = japanese, loading = false) }
                        val saved = SavedTranslation(sourceText = source, japaneseText = japanese)
                        _uiState.update { it.copy(savedHistory = listOf(saved) + it.savedHistory) }
                        repository.saveTranslation(source, japanese)
                    }
                }
                .onFailure { error -> _uiState.update { it.copy(loading = false, error = error.message ?: "Translation failed") } }
        }
    }

    fun saveCurrentResult() {
        val state = uiState.value
        if (state.input.isNotBlank() && state.result.isNotBlank()) viewModelScope.launch { repository.saveTranslation(state.input, state.result) }
    }

    class Factory(
        private val repository: LearningRepository,
        private val translator: suspend (String) -> String,
        private val initialResult: String = "",
    ) : androidx.lifecycle.ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            TranslatorViewModel(repository, translator, initialResult) as T
    }

}
