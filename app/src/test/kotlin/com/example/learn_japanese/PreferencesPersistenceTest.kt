package com.example.learn_japanese

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@RunWith(RobolectricTestRunner::class)
class PreferencesPersistenceTest {
    @Test fun themeAndLearnedProgressPersistAndReset() {
        val prefs = ApplicationProvider.getApplicationContext<Context>().getSharedPreferences("test-prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().putBoolean("themeModeKey", true).putStringSet("learnedHiragana", setOf("あ", "い")).commit()
        assertTrue(prefs.getBoolean("themeModeKey", false))
        assertEquals(setOf("あ", "い"), prefs.getStringSet("learnedHiragana", emptySet()))
        prefs.edit().remove("learnedHiragana").commit()
        assertTrue(prefs.getStringSet("learnedHiragana", emptySet()).isNullOrEmpty())
        prefs.edit().clear().commit()
    }
}
