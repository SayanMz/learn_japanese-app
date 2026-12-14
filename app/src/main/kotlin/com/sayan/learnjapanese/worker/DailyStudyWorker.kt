package com.sayan.learnjapanese.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.sayan.learnjapanese.MainActivity
import com.sayan.learnjapanese.data.Entry
import com.sayan.learnjapanese.data.alphabet
import com.sayan.learnjapanese.data.animals
import com.sayan.learnjapanese.data.colors
import com.sayan.learnjapanese.data.katakana
import com.sayan.learnjapanese.data.numbers
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import androidx.hilt.work.HiltWorker
import java.util.concurrent.TimeUnit

@HiltWorker
class DailyStudyWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        val entry = vocabulary.random()
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createChannel(manager)

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            NOTIFICATION_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = android.app.Notification.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(com.sayan.learnjapanese.R.drawable.icon)
            .setContentTitle("Japanese study reminder")
            .setContentText("${entry.jp} (${entry.romaji}) — ${entry.en}")
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setCategory(android.app.Notification.CATEGORY_REMINDER)
            .build()
        manager.notify(NOTIFICATION_ID, notification)
        return Result.success()
    }

    private fun createChannel(manager: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Study reminders", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = "Daily Japanese vocabulary study reminders"
                },
            )
        }
    }

    companion object {
        const val WORK_NAME = "daily_study_reminder"
        const val CHANNEL_ID = "study_reminders"
        const val NOTIFICATION_ID = 4701
        val vocabulary: List<Entry> by lazy { (alphabet + katakana + numbers + animals + colors).distinctBy { it.jp } }
    }
}

object DailyStudyScheduler {
    fun schedule(context: Context) {
        val request = PeriodicWorkRequestBuilder<DailyStudyWorker>(24, TimeUnit.HOURS).build()
        WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
            DailyStudyWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(DailyStudyWorker.WORK_NAME)
    }
}
