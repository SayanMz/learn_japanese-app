package com.sayan.learnjapanese

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.sayan.learnjapanese.data.local.AppDatabase
import com.sayan.learnjapanese.data.local.LearningRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LearningRepositoryTest {
    private lateinit var database: AppDatabase
    private lateinit var repository: LearningRepository
    private lateinit var preferences: android.content.SharedPreferences

    @Before fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = AppDatabase.inMemory(context)
        repository = LearningRepository(database)
        preferences = context.getSharedPreferences("migration-test", Context.MODE_PRIVATE).also { it.edit().clear().commit() }
    }

    @After fun tearDown() { database.close(); preferences.edit().clear().commit() }

    @Test fun migratesLegacyProgressOnlyWhenRoomHasNoRecord() = runBlocking {
        preferences.edit().putStringSet("learnedNumbers", setOf("いち", "に")).commit()
        assertEquals(setOf("いち", "に"), repository.migrateLegacyProgress(preferences, "numbers", "learnedNumbers"))
        repository.replaceLearned("numbers", setOf("さん"))
        assertEquals(setOf("さん"), repository.migrateLegacyProgress(preferences, "numbers", "learnedNumbers"))
    }
}
