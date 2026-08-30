package br.com.williamfranco.synchealthapp.src.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import br.com.williamfranco.synchealthapp.src.ble.BleGattClient
import br.com.williamfranco.synchealth.core.ble.BleConnectionPhase
import br.com.williamfranco.synchealthapp.MainActivity
import br.com.williamfranco.synchealthapp.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class BleConnectionService : Service() {
    private val bleGattClient: BleGattClient by inject()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()
        createChannel()
        startForeground(NOTIFICATION_ID, buildNotification("Iniciando BLE..."))
        bleGattClient.startScanning()
        scope.launch {
            bleGattClient.connectionStatus.collect { status ->
                val text = when (status.phase) {
                    BleConnectionPhase.Connected -> "Relógio conectado"
                    BleConnectionPhase.Syncing -> "Sincronizando (${status.pendingCount} pendentes)"
                    BleConnectionPhase.Scanning -> "Buscando relógio..."
                    BleConnectionPhase.Connecting -> "Conectando..."
                    BleConnectionPhase.Failed -> "Falha — toque para tentar"
                    BleConnectionPhase.Disconnected -> "Desconectado"
                }
                val manager = getSystemService(NotificationManager::class.java)
                manager.notify(NOTIFICATION_ID, buildNotification(text, status.phase == BleConnectionPhase.Failed))
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_RETRY) {
            bleGattClient.retryNow()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        bleGattClient.stopScanning()
        bleGattClient.disconnect()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createChannel() {
        val manager = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(CHANNEL_ID, "SyncHealth BLE", NotificationManager.IMPORTANCE_LOW)
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(text: String, showRetry: Boolean = false): Notification {
        val retryIntent = PendingIntent.getService(
            this, 1,
            Intent(this, BleConnectionService::class.java).setAction(ACTION_RETRY),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val openIntent = PendingIntent.getActivity(
            this, 2,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(openIntent)
            .setOngoing(true)
        if (showRetry) {
            builder.addAction(0, "Tentar", retryIntent)
        }
        return builder.build()
    }

    companion object {
        const val ACTION_RETRY = "br.com.williamfranco.synchealthapp.BLE_RETRY"
        private const val CHANNEL_ID = "synchealth_ble"
        private const val NOTIFICATION_ID = 1001
    }
}
