package com.sayan.learnjapanese.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_translations")
data class SavedTranslation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceText: String,
    val japaneseText: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "lesson_progress")
data class LessonProgress(
    @PrimaryKey val lessonKey: String,
    val learnedItems: Set<String> = emptySet(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "quiz_stats")
data class QuizStats(
    @PrimaryKey val id: Int = 1,
    val bestScore: Int = 0,
)
