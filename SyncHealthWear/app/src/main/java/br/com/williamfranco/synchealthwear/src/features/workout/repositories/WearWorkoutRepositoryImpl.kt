package br.com.williamfranco.synchealthwear.src.features.workout.repositories

import br.com.williamfranco.synchealthwear.src.ble.BleSyncEngine
import br.com.williamfranco.synchealthwear.src.utils.DateUtils
import br.com.williamfranco.synchealth.core.models.ActiveWorkoutState
import br.com.williamfranco.synchealth.core.models.DayWorkout
import br.com.williamfranco.synchealth.core.models.GpsSource
import br.com.williamfranco.synchealth.core.models.WorkoutSession
import br.com.williamfranco.synchealth.core.models.WorkoutType
import br.com.williamfranco.synchealth.core.sync.SyncEvent
import br.com.williamfranco.synchealthwear.src.features.workout.helpers.WorkoutMetricsCalculator
import br.com.williamfranco.synchealthwear.src.features.workout.repositories.WorkoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class WearWorkoutRepositoryImpl(
    private val bleSyncEngine: BleSyncEngine,
) : WorkoutRepository {
    private val _activeWorkout = MutableStateFlow<ActiveWorkoutState?>(null)
    override val activeWorkout: StateFlow<ActiveWorkoutState?> = _activeWorkout.asStateFlow()

    private val _lastCompleted = MutableStateFlow<WorkoutSession?>(null)
    override val lastCompleted: StateFlow<WorkoutSession?> = _lastCompleted.asStateFlow()

    private var currentSession: WorkoutSession? = null
    private val completedSessions = mutableListOf<WorkoutSession>()

    override suspend fun loadToday() = Unit

    override suspend fun startWorkout(type: WorkoutType, fromRemote: Boolean) {
        val session = WorkoutSession(
            id = "workout-${System.currentTimeMillis()}",
            type = type,
            startTime = System.currentTimeMillis(),
            endTime = null,
            durationMinutes = 0,
            gpsSource = GpsSource.WATCH,
        )
        currentSession = session
        _activeWorkout.value = ActiveWorkoutState(
            sessionId = session.id,
            type = type,
            elapsedSeconds = 0,
        )
        if (!fromRemote) {
            bleSyncEngine.publishWorkoutState(_activeWorkout.value!!)
            bleSyncEngine.publishEvent(SyncEvent.WorkoutStarted(session))
        }
    }

    override suspend fun updateWorkout(session: WorkoutSession, fromRemote: Boolean) {
        val merged = currentSession?.let { WorkoutMetricsCalculator.mergeSession(it, session) } ?: session
        currentSession = merged
        _activeWorkout.value = ActiveWorkoutState(
            sessionId = merged.id,
            type = merged.type,
            elapsedSeconds = merged.durationMinutes * 60,
            currentBpm = merged.avgHeartRateBpm,
            distanceMeters = merged.distanceMeters,
        )
        if (!fromRemote) {
            bleSyncEngine.publishWorkoutState(_activeWorkout.value!!)
            bleSyncEngine.publishEvent(SyncEvent.WorkoutUpdated(merged))
        }
    }

    override suspend fun completeWorkout(session: WorkoutSession, fromRemote: Boolean) {
        val final = session.copy(
            endTime = session.endTime ?: System.currentTimeMillis(),
            calories = session.calories ?: WorkoutMetricsCalculator.estimateCalories(
                session.durationMinutes,
                session.avgHeartRateBpm,
                session.type,
            ),
        )
        completedSessions.add(final)
        _lastCompleted.value = final
        currentSession = null
        _activeWorkout.value = null
        if (!fromRemote) {
            bleSyncEngine.publishEvent(SyncEvent.WorkoutCompleted(final))
        }
    }

    override suspend fun getWeeklyHistory(): List<DayWorkout> {
        val today = DateUtils.todayKey()
        return listOf(
            DayWorkout(
                date = today,
                sessionCount = completedSessions.size,
                totalMinutes = completedSessions.sumOf { it.durationMinutes },
            ),
        )
    }

    override suspend fun getAllSessions(): List<WorkoutSession> = completedSessions.toList()

    override suspend fun applyRemoteStart(session: WorkoutSession) {
        startWorkout(session.type, fromRemote = true)
    }

    override suspend fun applyRemoteUpdate(session: WorkoutSession) {
        updateWorkout(session, fromRemote = true)
    }

    override suspend fun applyRemoteComplete(session: WorkoutSession) {
        completeWorkout(session, fromRemote = true)
    }

    override suspend fun currentState(): ActiveWorkoutState? = _activeWorkout.value
}
