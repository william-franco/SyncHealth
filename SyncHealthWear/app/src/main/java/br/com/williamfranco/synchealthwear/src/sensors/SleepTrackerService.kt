package br.com.williamfranco.synchealthwear.src.sensors

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import br.com.williamfranco.synchealthwear.R
import br.com.williamfranco.synchealth.core.models.SleepSource
import br.com.williamfranco.synchealthwear.src.features.sleep.helpers.SleepSessionMerger
import br.com.williamfranco.synchealthwear.src.features.sleep.repositories.SleepRepository
import org.koin.android.ext.android.inject

class SleepTrackerService : Service() {
    private val sleepRepository: SleepRepository by inject()
    private var sleepMonitor: HealthServicesSleepMonitor? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        sleepMonitor = HealthServicesSleepMonitor(this) { start, end ->
            val session = SleepSessionMerger.buildManualSession(start, end)
                .copy(source = SleepSource.AUTO)
            sleepRepository.recordSession(session)
        }
        sleepMonitor?.start()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_MANUAL -> kotlinx.coroutines.runBlocking { sleepRepository.startManualSleep() }
            ACTION_END_MANUAL -> kotlinx.coroutines.runBlocking { sleepRepository.endManualSleep() }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        sleepMonitor?.stop()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createChannel() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Sono", NotificationManager.IMPORTANCE_LOW),
        )
    }

    private fun buildNotification(): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("SyncHealth")
            .setContentText("Monitorando sono")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .build()

    companion object {
        const val ACTION_START_MANUAL = "br.com.williamfranco.synchealthwear.START_SLEEP"
        const val ACTION_END_MANUAL = "br.com.williamfranco.synchealthwear.END_SLEEP"
        private const val CHANNEL_ID = "synchealth_sleep"
        private const val NOTIFICATION_ID = 2001
    }
}
