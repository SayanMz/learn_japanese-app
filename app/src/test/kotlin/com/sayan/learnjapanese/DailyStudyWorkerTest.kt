package com.sayan.learnjapanese

import android.app.NotificationManager
import androidx.test.core.app.ApplicationProvider
import androidx.work.Configuration
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import com.sayan.learnjapanese.worker.DailyStudyScheduler
import com.sayan.learnjapanese.worker.DailyStudyWorker
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DailyStudyWorkerTest {
    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    @Before fun setUp() {
        WorkManagerTestInitHelper.initializeTestWorkManager(
            context,
            Configuration.Builder().setMinimumLoggingLevel(android.util.Log.ERROR).build(),
        )
    }

    @After fun tearDown() {
        WorkManager.getInstance(context).cancelAllWork()
    }

    @Test fun workerPostsStudyNotificationAndCreatesChannel() {
        val worker = TestListenableWorkerBuilder<DailyStudyWorker>(context).build()
        assertEquals(androidx.work.ListenableWorker.Result.success(), worker.startWork().get())

        val manager = context.getSystemService(NotificationManager::class.java)
        assertNotNull(manager.getNotificationChannel(DailyStudyWorker.CHANNEL_ID))
        assertNotNull(manager.activeNotifications.firstOrNull { it.id == DailyStudyWorker.NOTIFICATION_ID })
    }

    @Test fun reminderIsScheduledAndCanBeCancelled() {
        DailyStudyScheduler.schedule(context)
        val workManager = WorkManager.getInstance(context)
        val scheduled = workManager.getWorkInfosForUniqueWork(DailyStudyWorker.WORK_NAME).get()
        assertEquals(1, scheduled.size)
        assertEquals(WorkInfo.State.ENQUEUED, scheduled.single().state)

        DailyStudyScheduler.cancel(context)
        val cancelled = workManager.getWorkInfosForUniqueWork(DailyStudyWorker.WORK_NAME).get()
        assertEquals(WorkInfo.State.CANCELLED, cancelled.single().state)
    }
}
