package br.com.williamfranco.synchealthwear.src.sensors

import br.com.williamfranco.synchealth.core.models.GpsSource
import br.com.williamfranco.synchealth.core.models.WorkoutSession
import br.com.williamfranco.synchealth.core.models.WorkoutType
import br.com.williamfranco.synchealthwear.src.features.heart_rate.repositories.HeartRateRepository
import br.com.williamfranco.synchealthwear.src.features.workout.repositories.WorkoutRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class WorkoutSessionManager(
    private val workoutRepository: WorkoutRepository,
    private val heartRateRepository: HeartRateRepository,
    private val exerciseClient: HealthServicesExerciseClient,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tickJob: Job? = null
    private var startTime: Long = 0L
    private var stepsAtStart: Int = 0

    suspend fun start(type: WorkoutType) {
        startTime = System.currentTimeMillis()
        stepsAtStart = 0
        workoutRepository.startWorkout(type)
        tickJob?.cancel()
        tickJob = scope.launch {
            while (isActive) {
                delay(10_000L)
                publishUpdate()
            }
        }
        if (exerciseClient.isAvailable()) {
            // ExerciseClient real pode ser iniciado aqui quando OEM suportar.
        }
    }

    suspend fun stop() {
        tickJob?.cancel()
        tickJob = null
        val elapsed = ((System.currentTimeMillis() - startTime) / 60_000L).toInt().coerceAtLeast(1)
        val active = workoutRepository.activeWorkout.value ?: return
        val session = WorkoutSession(
            id = active.sessionId,
            type = active.type,
            startTime = startTime,
            endTime = System.currentTimeMillis(),
            durationMinutes = elapsed,
            distanceMeters = estimateDistance(active.type, elapsed),
            avgHeartRateBpm = heartRateRepository.lastRecordedBpm.value,
            gpsSource = GpsSource.WATCH,
        )
        workoutRepository.completeWorkout(session)
    }

    private suspend fun publishUpdate() {
        val active = workoutRepository.activeWorkout.value ?: return
        val elapsed = ((System.currentTimeMillis() - startTime) / 1000L).toInt()
        val minutes = (elapsed / 60).coerceAtLeast(0)
        workoutRepository.updateWorkout(
            WorkoutSession(
                id = active.sessionId,
                type = active.type,
                startTime = startTime,
                endTime = null,
                durationMinutes = minutes,
                distanceMeters = estimateDistance(active.type, minutes),
                avgHeartRateBpm = heartRateRepository.lastRecordedBpm.value,
                gpsSource = GpsSource.WATCH,
            ),
        )
    }

    private fun estimateDistance(type: WorkoutType, minutes: Int): Int {
        val metersPerMinute = when (type) {
            WorkoutType.RUN -> 150
            WorkoutType.WALK -> 80
            WorkoutType.CYCLING -> 200
        }
        return minutes * metersPerMinute
    }
}
