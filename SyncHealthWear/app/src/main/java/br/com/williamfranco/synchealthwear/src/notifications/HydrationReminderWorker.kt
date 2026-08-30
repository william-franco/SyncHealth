package br.com.williamfranco.synchealthwear.src.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import br.com.williamfranco.synchealthwear.src.features.hydration.repositories.HydrationReminderScheduler
import br.com.williamfranco.synchealthwear.R
import br.com.williamfranco.synchealthwear.MainActivity
import java.util.concurrent.TimeUnit

class HydrationReminderSchedulerImpl(
    private val context: Context,
) : HydrationReminderScheduler {
    override fun schedule(intervalMinutes: Int) {
        val request = PeriodicWorkRequestBuilder<HydrationReminderWorker>(
            intervalMinutes.toLong().coerceAtLeast(15),
            TimeUnit.MINUTES,
        ).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }

    override fun cancel() {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    companion object {
        const val WORK_NAME = "hydration_reminder"
        const val CHANNEL_ID = "hydration_reminder"
        const val NOTIFICATION_ID = 2001
        const val ACTION_LOG_200 = "br.com.williamfranco.synchealthwear.LOG_200"
    }
}

class HydrationReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        showNotification()
        return Result.success()
    }

    private fun showNotification() {
        val context = applicationContext
        createChannel(context)
        val openIntent = Intent(context, MainActivity::class.java)
        val openPending = PendingIntent.getActivity(
            context, 0, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, HydrationReminderSchedulerImpl.CHANNEL_ID)
            .setContentTitle("Hora de beber água")
            .setContentText("Registre 200ml agora")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(openPending)
            .setVibrate(longArrayOf(0, 300, 200, 300))
            .addAction(R.drawable.ic_launcher_foreground, "+200ml", openPending)
            .build()
        NotificationManagerCompat.from(context).notify(HydrationReminderSchedulerImpl.NOTIFICATION_ID, notification)
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                HydrationReminderSchedulerImpl.CHANNEL_ID,
                "Lembretes de hidratação",
                NotificationManager.IMPORTANCE_HIGH,
            )
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
}
