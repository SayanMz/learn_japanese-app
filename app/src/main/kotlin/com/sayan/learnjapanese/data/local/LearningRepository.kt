package com.sayan.learnjapanese.data.local

import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LearningRepository(private val database: AppDatabase) {
    fun observeLearnedItems(lessonKey: String): Flow<Set<String>> =
        database.lessonProgressDao().observe(lessonKey).map { it?.learnedItems.orEmpty() }

    suspend fun markLearned(lessonKey: String, item: String) {
        val learned = database.lessonProgressDao().get(lessonKey)?.learnedItems.orEmpty()
        database.lessonProgressDao().upsert(LessonProgress(lessonKey, learned + item))
    }

    suspend fun replaceLearned(lessonKey: String, learned: Set<String>) {
        database.lessonProgressDao().upsert(LessonProgress(lessonKey, learned))
    }

    suspend fun migrateLegacyProgress(
        preferences: SharedPreferences,
        lessonKey: String,
        legacyKey: String = lessonKey,
    ): Set<String> {
        val current = database.lessonProgressDao().get(lessonKey)
        if (current != null) return current.learnedItems
        val legacy = preferences.getStringSet(legacyKey, emptySet()).orEmpty()
        if (legacy.isNotEmpty()) database.lessonProgressDao().upsert(LessonProgress(lessonKey, legacy))
        return legacy
    }

    suspend fun clearLesson(lessonKey: String) = database.lessonProgressDao().clear(lessonKey)

    fun observeSavedTranslations(): Flow<List<SavedTranslation>> = database.savedTranslationDao().observeAll()

    suspend fun saveTranslation(source: String, japanese: String) =
        database.savedTranslationDao().insert(SavedTranslation(sourceText = source, japaneseText = japanese))

    suspend fun deleteTranslation(id: Long) = database.savedTranslationDao().delete(id)

    fun observeQuizStats(): Flow<QuizStats> =
        database.quizStatsDao().observe().map { it ?: QuizStats() }

    suspend fun saveBestQuizScore(score: Int) {
        val current = database.quizStatsDao().get()?.bestScore ?: 0
        if (score > current) database.quizStatsDao().upsert(QuizStats(bestScore = score))
    }
}
