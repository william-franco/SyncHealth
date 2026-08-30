package br.com.williamfranco.synchealthapp.src.services

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.IBinder
import android.os.Looper
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import br.com.williamfranco.synchealthapp.src.ble.BleSyncEngine
import br.com.williamfranco.synchealth.core.models.GpsSource
import br.com.williamfranco.synchealth.core.models.WorkoutSession
import br.com.williamfranco.synchealth.core.sync.SyncEvent
import br.com.williamfranco.synchealthapp.src.features.workout.repositories.WorkoutRepository
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import org.koin.android.ext.android.inject

class PhoneGpsBridge : Service() {
    private val bleSyncEngine: BleSyncEngine by inject()
    private val workoutRepository: WorkoutRepository by inject()
    private val fusedClient by lazy { LocationServices.getFusedLocationProviderClient(this) }
    private var lastLocation: Location? = null
    private var totalMeters: Int = 0
    private var activeSessionId: String? = null

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val location = result.lastLocation ?: return
            lastLocation?.let { prev ->
                totalMeters += prev.distanceTo(location).toInt()
            }
            lastLocation = location
            publishGpsUpdate()
        }
    }

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopLocationUpdates()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
            else -> {
                activeSessionId = intent?.getStringExtra(EXTRA_SESSION_ID)
                startForeground(NOTIFICATION_ID, buildNotification())
                startLocationUpdates()
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        stopLocationUpdates()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            stopSelf()
            return
        }
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5_000L)
            .setMinUpdateIntervalMillis(3_000L)
            .build()
        fusedClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper())
    }

    private fun stopLocationUpdates() {
        fusedClient.removeLocationUpdates(locationCallback)
    }

    private fun publishGpsUpdate() {
        if (!bleSyncEngine.isConnected.value) return
        val active = workoutRepository.activeWorkout.value ?: return
        val sessionId = activeSessionId ?: active.sessionId
        val session = WorkoutSession(
            id = sessionId,
            type = active.type,
            startTime = System.currentTimeMillis() - active.elapsedSeconds * 1000L,
            endTime = null,
            durationMinutes = active.elapsedSeconds / 60,
            distanceMeters = totalMeters,
            gpsSource = GpsSource.PHONE,
        )
        kotlinx.coroutines.runBlocking {
            workoutRepository.updateWorkout(session, fromRemote = false)
            bleSyncEngine.publishEvent(SyncEvent.WorkoutUpdated(session))
        }
    }

    fun shouldActivate(): Boolean =
        bleSyncEngine.isConnected.value && workoutRepository.activeWorkout.value != null

    private fun createChannel() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "GPS treino", NotificationManager.IMPORTANCE_LOW),
        )
    }

    private fun buildNotification(): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("SyncHealth GPS")
            .setContentText("GPS ativo durante treino")
            .setSmallIcon(br.com.williamfranco.synchealthapp.R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .build()

    companion object {
        const val ACTION_STOP = "br.com.williamfranco.synchealthapp.STOP_GPS"
        const val EXTRA_SESSION_ID = "session_id"
        private const val CHANNEL_ID = "synchealth_gps"
        private const val NOTIFICATION_ID = 1002
    }
}
