package com.sayan.learnjapanese

import androidx.test.core.app.ApplicationProvider
import com.sayan.learnjapanese.data.local.AppDatabase
import com.sayan.learnjapanese.data.local.LessonProgress
import com.sayan.learnjapanese.data.local.SavedTranslation
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RoomDaoTest {
    private lateinit var database: AppDatabase

    @Before fun setUp() { database = AppDatabase.inMemory(ApplicationProvider.getApplicationContext()) }
    @After fun tearDown() { database.close() }

    @Test fun lessonProgressUpsertObserveAndClear() = runBlocking {
        database.lessonProgressDao().upsert(LessonProgress("numbers", setOf("いち", "に")))
        assertEquals(setOf("いち", "に"), database.lessonProgressDao().observe("numbers").first()?.learnedItems)
        database.lessonProgressDao().clear("numbers")
        assertEquals(null, database.lessonProgressDao().observe("numbers").first())
    }

    @Test fun savedTranslationsAreNewestFirst() = runBlocking {
        database.savedTranslationDao().insert(SavedTranslation(sourceText = "one", japaneseText = "いち", createdAt = 1))
        database.savedTranslationDao().insert(SavedTranslation(sourceText = "two", japaneseText = "に", createdAt = 2))
        val saved = database.savedTranslationDao().observeAll().first()
        assertEquals(listOf("two", "one"), saved.map { it.sourceText })
        database.savedTranslationDao().delete(saved.first().id)
        assertEquals(listOf("one"), database.savedTranslationDao().observeAll().first().map { it.sourceText })
    }
}
