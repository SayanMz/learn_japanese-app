package com.sayan.learnjapanese.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sayan.learnjapanese.data.local.LearningRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LessonUiState(
    val learnedItems: Set<String> = emptySet(),
    val loading: Boolean = true,
)

class LessonViewModel(
    private val repository: LearningRepository,
    private val lessonKey: String,
) : ViewModel() {
    private val _uiState = MutableStateFlow(LessonUiState())
    val uiState: StateFlow<LessonUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeLearnedItems(lessonKey).collect { learned ->
                _uiState.update { it.copy(learnedItems = learned, loading = false) }
            }
        }
    }

    fun markLearned(item: String) {
        _uiState.update { it.copy(learnedItems = it.learnedItems + item, loading = false) }
        viewModelScope.launch { repository.markLearned(lessonKey, item) }
    }

    fun reset() {
        _uiState.update { it.copy(learnedItems = emptySet(), loading = false) }
        viewModelScope.launch { repository.clearLesson(lessonKey) }
    }

    fun seedIfEmpty(items: Set<String>) {
        if (items.isNotEmpty() && uiState.value.learnedItems.isEmpty()) viewModelScope.launch { repository.replaceLearned(lessonKey, items) }
    }

    class Factory(private val repository: LearningRepository, private val lessonKey: String) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = LessonViewModel(repository, lessonKey) as T
    }
}
