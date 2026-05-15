package com.nammapustaka.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.work.*
import com.nammapustaka.data.SAMPLE_TRANSACTIONS
import java.time.LocalDate
import java.util.concurrent.TimeUnit

class OverdueNotificationWorker(
    private val context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val today = LocalDate.now().toString()
        val overdueCount = SAMPLE_TRANSACTIONS.count { t ->
            t.returnedDate == null && t.dueDate < today
        }
        if (overdueCount > 0) {
            showNotification(overdueCount)
        }
        return Result.success()
    }

    private fun showNotification(count: Int) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager
        val channelId = "overdue_channel"

        val channel = NotificationChannel(
            channelId, "Overdue Books",
            NotificationManager.IMPORTANCE_HIGH
        )
        manager.createNotificationChannel(channel)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("⚠️ Overdue Books Alert — ನಮ್ಮ ಪುಸ್ತಕ")
            .setContentText("$count book(s) are overdue! Check your library dashboard.")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("$count book(s) have not been returned on time. Please follow up with the students immediately."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        manager.notify(1001, notification)
    }

    companion object {
        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<OverdueNotificationWorker>(
                1, TimeUnit.DAYS
            ).setInitialDelay(
                calculateDelayUntil8AM(), TimeUnit.MILLISECONDS
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "overdue_check",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        private fun calculateDelayUntil8AM(): Long {
            val now = java.util.Calendar.getInstance()
            val target = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.HOUR_OF_DAY, 8)
                set(java.util.Calendar.MINUTE, 0)
                set(java.util.Calendar.SECOND, 0)
                if (before(now)) add(java.util.Calendar.DAY_OF_MONTH, 1)
            }
            return target.timeInMillis - now.timeInMillis
        }
    }
}