package com.sayan.learnjapanese

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.work.Configuration
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import com.sayan.learnjapanese.ui.screens.HomeScreen
import com.sayan.learnjapanese.ui.theme.LearnJapaneseTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HomeScreenReminderTest {
    @get:Rule val compose = createComposeRule()
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val preferences by lazy { context.getSharedPreferences("learn_japanese", Context.MODE_PRIVATE) }

    @Before fun setUp() {
        preferences.edit().clear().commit()
        WorkManagerTestInitHelper.initializeTestWorkManager(
            context,
            Configuration.Builder().setMinimumLoggingLevel(android.util.Log.ERROR).build(),
        )
    }

    @After fun tearDown() {
        WorkManager.getInstance(context).cancelAllWork()
        preferences.edit().clear().commit()
    }

    @Test fun reminderToggleIsVisibleAndPersistsEnabledState() {
        compose.setContent { LearnJapaneseTheme(dynamicColor = false) { HomeScreen {} } }
        compose.onNodeWithText("Daily study reminder").assertIsDisplayed()
        compose.onNodeWithTag("daily-reminder-toggle").performClick()
        assertTrue(preferences.getBoolean("dailyStudyReminderEnabled", false))
    }
}
