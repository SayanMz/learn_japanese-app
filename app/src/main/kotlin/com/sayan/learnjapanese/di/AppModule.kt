package com.sayan.learnjapanese.di

import android.content.Context
import android.content.SharedPreferences
import com.sayan.learnjapanese.data.local.AppDatabase
import com.sayan.learnjapanese.data.local.LearningRepository
import com.sayan.learnjapanese.data.local.LessonProgressDao
import com.sayan.learnjapanese.data.local.SavedTranslationDao
import com.sayan.learnjapanese.data.local.QuizStatsDao
import com.sayan.learnjapanese.data.TranslateService
import com.sayan.learnjapanese.util.TextToSpeechHelper
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase = AppDatabase.get(context)

    @Provides fun provideLessonProgressDao(database: AppDatabase): LessonProgressDao = database.lessonProgressDao()
    @Provides fun provideSavedTranslationDao(database: AppDatabase): SavedTranslationDao = database.savedTranslationDao()
    @Provides fun provideQuizStatsDao(database: AppDatabase): QuizStatsDao = database.quizStatsDao()

    @Provides
    @Singleton
    fun provideLearningRepository(database: AppDatabase): LearningRepository = LearningRepository(database)

    @Provides
    @Singleton
    fun providePreferences(@ApplicationContext context: Context): SharedPreferences =
        context.getSharedPreferences("learn_japanese", Context.MODE_PRIVATE)

    @Provides
    @Singleton
    fun provideTextToSpeechHelper(@ApplicationContext context: Context): TextToSpeechHelper = TextToSpeechHelper(context)

    @Provides
    @Singleton
    fun provideTranslateService(): TranslateService = TranslateService()
}
