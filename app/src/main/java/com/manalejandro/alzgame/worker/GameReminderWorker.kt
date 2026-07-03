package com.manalejandro.alzgame.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.*
import com.manalejandro.alzgame.data.GameRepository
import java.util.concurrent.TimeUnit

class GameReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val repository = GameRepository(applicationContext)
        val (total, _, _) = repository.getOverallStats()

        val message = if (total == 0) {
            "Start training your memory! Play a quick game."
        } else {
            "Time for your daily memory exercise! Keep up the good work."
        }

        showNotification(message)

        return Result.success()
    }

    private fun showNotification(message: String) {
        val channelId = CHANNEL_ID
        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Game Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders to play memory games"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("AlzGame Memory Exercise")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        private const val CHANNEL_ID = "alzgame_reminders"
        private const val NOTIFICATION_ID = 1001
        private const val WORK_NAME = "alzgame_daily_reminder"

        fun scheduleDailyReminder(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .build()

            val dailyRequest = PeriodicWorkRequestBuilder<GameReminderWorker>(
                8, TimeUnit.HOURS
            )
                .setConstraints(constraints)
                .setInitialDelay(1, TimeUnit.HOURS)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                dailyRequest
            )
        }
    }
}
