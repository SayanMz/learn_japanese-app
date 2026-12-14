package com.sayan.learnjapanese.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sayan.learnjapanese.data.local.LearningRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LessonUiState(
    val learnedItems: Set<String> = emptySet(),
    val loading: Boolean = true,
)

@HiltViewModel
class LessonViewModel @Inject constructor(
    private val repository: LearningRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(LessonUiState())
    val uiState: StateFlow<LessonUiState> = _uiState.asStateFlow()
    private var lessonKey: String? = null

    constructor(repository: LearningRepository, lessonKey: String) : this(repository) {
        configure(lessonKey)
    }

    fun configure(key: String) {
        if (lessonKey == key) return
        lessonKey = key
        viewModelScope.launch {
            repository.observeLearnedItems(key).collect { learned ->
                _uiState.update { it.copy(learnedItems = learned, loading = false) }
            }
        }
    }

    fun markLearned(item: String) {
        _uiState.update { it.copy(learnedItems = it.learnedItems + item, loading = false) }
        lessonKey?.let { key -> viewModelScope.launch { repository.markLearned(key, item) } }
    }

    fun reset() {
        _uiState.update { it.copy(learnedItems = emptySet(), loading = false) }
        lessonKey?.let { key -> viewModelScope.launch { repository.clearLesson(key) } }
    }

    fun seedIfEmpty(items: Set<String>) {
        lessonKey?.let { key -> if (items.isNotEmpty() && uiState.value.learnedItems.isEmpty()) viewModelScope.launch { repository.replaceLearned(key, items) } }
    }

    class Factory(private val repository: LearningRepository, private val lessonKey: String) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = LessonViewModel(repository, lessonKey) as T
    }
}
