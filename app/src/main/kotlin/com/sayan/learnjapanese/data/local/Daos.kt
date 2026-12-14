package com.sayan.learnjapanese.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LessonProgressDao {
    @Query("SELECT * FROM lesson_progress WHERE lessonKey = :lessonKey LIMIT 1")
    suspend fun get(lessonKey: String): LessonProgress?

    @Query("SELECT * FROM lesson_progress WHERE lessonKey = :lessonKey")
    fun observe(lessonKey: String): Flow<LessonProgress?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: LessonProgress)

    @Query("DELETE FROM lesson_progress WHERE lessonKey = :lessonKey")
    suspend fun clear(lessonKey: String)
}

@Dao
interface SavedTranslationDao {
    @Query("SELECT * FROM saved_translations ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SavedTranslation>>

    @Insert
    suspend fun insert(translation: SavedTranslation)

    @Query("DELETE FROM saved_translations WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM saved_translations")
    suspend fun clear()
}

@Dao
interface QuizStatsDao {
    @Query("SELECT * FROM quiz_stats WHERE id = 1 LIMIT 1")
    suspend fun get(): QuizStats?

    @Query("SELECT * FROM quiz_stats WHERE id = 1 LIMIT 1")
    fun observe(): Flow<QuizStats?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(stats: QuizStats)
}
