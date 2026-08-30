package br.com.williamfranco.synchealthapp.src.features.workout.repositories

import br.com.williamfranco.synchealthapp.src.ble.BleSyncEngine
import br.com.williamfranco.synchealthapp.src.utils.DateUtils
import br.com.williamfranco.synchealth.core.models.ActiveWorkoutState
import br.com.williamfranco.synchealth.core.models.DayWorkout
import br.com.williamfranco.synchealth.core.models.GpsSource
import br.com.williamfranco.synchealth.core.models.WorkoutSession
import br.com.williamfranco.synchealth.core.models.WorkoutType
import br.com.williamfranco.synchealth.core.sync.SyncEvent
import br.com.williamfranco.synchealthapp.src.features.workout.helpers.WorkoutMetricsCalculator
import br.com.williamfranco.synchealthapp.src.features.workout.repositories.WorkoutRepository
import br.com.williamfranco.synchealthapp.src.data.local.SyncHealthDatabase
import br.com.williamfranco.synchealthapp.src.data.local.WorkoutSessionEntity
import br.com.williamfranco.synchealthapp.src.data.local.dayRange
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PhoneWorkoutRepositoryImpl(
    private val database: SyncHealthDatabase,
    private val bleSyncEngine: BleSyncEngine,
) : WorkoutRepository {
    private val _activeWorkout = MutableStateFlow<ActiveWorkoutState?>(null)
    override val activeWorkout: StateFlow<ActiveWorkoutState?> = _activeWorkout.asStateFlow()

    private val _lastCompleted = MutableStateFlow<WorkoutSession?>(null)
    override val lastCompleted: StateFlow<WorkoutSession?> = _lastCompleted.asStateFlow()

    override suspend fun loadToday() {
        _lastCompleted.value = database.workoutSessionDao().getAll().firstOrNull()?.toModel()
        refreshActiveFromLast()
    }

    override suspend fun startWorkout(type: WorkoutType, fromRemote: Boolean) = Unit

    override suspend fun updateWorkout(session: WorkoutSession, fromRemote: Boolean) {
        val merged = _lastCompleted.value?.let { WorkoutMetricsCalculator.mergeSession(it, session) } ?: session
        if (session.endTime == null) {
            _activeWorkout.value = ActiveWorkoutState(
                sessionId = session.id,
                type = session.type,
                elapsedSeconds = session.durationMinutes * 60,
                currentBpm = session.avgHeartRateBpm,
                distanceMeters = session.distanceMeters,
            )
        }
        if (!fromRemote) {
            bleSyncEngine.publishWorkoutState(_activeWorkout.value ?: return)
            bleSyncEngine.publishEvent(SyncEvent.WorkoutUpdated(merged))
        }
    }

    override suspend fun completeWorkout(session: WorkoutSession, fromRemote: Boolean) {
        database.workoutSessionDao().insert(session.toEntity())
        _lastCompleted.value = session
        _activeWorkout.value = null
        if (!fromRemote) {
            bleSyncEngine.publishEvent(SyncEvent.WorkoutCompleted(session))
        }
    }

    override suspend fun getWeeklyHistory(): List<DayWorkout> {
        val days = DateUtils.daysAgo(7)
        return days.map { date ->
            val (start, end) = dayRange(date)
            val sessions = database.workoutSessionDao().getAll()
                .filter { it.timestamp in start until end }
            DayWorkout(
                date = date,
                sessionCount = sessions.size,
                totalMinutes = sessions.sumOf { it.durationMinutes },
            )
        }
    }

    override suspend fun getAllSessions(): List<WorkoutSession> =
        database.workoutSessionDao().getAll().map { it.toModel() }

    override suspend fun applyRemoteStart(session: WorkoutSession) {
        _activeWorkout.value = ActiveWorkoutState(
            sessionId = session.id,
            type = session.type,
            elapsedSeconds = 0,
            currentBpm = session.avgHeartRateBpm,
            distanceMeters = session.distanceMeters,
        )
        bleSyncEngine.acknowledgeEvent(session.id)
    }

    override suspend fun applyRemoteUpdate(session: WorkoutSession) {
        updateWorkout(session, fromRemote = true)
        bleSyncEngine.acknowledgeEvent(session.id)
    }

    override suspend fun applyRemoteComplete(session: WorkoutSession) {
        completeWorkout(session, fromRemote = true)
        bleSyncEngine.acknowledgeEvent(session.id)
    }

    override suspend fun currentState(): ActiveWorkoutState? = _activeWorkout.value

    private fun refreshActiveFromLast() {
        _activeWorkout.value?.let { return }
    }
}

private fun WorkoutSession.toEntity() = WorkoutSessionEntity(
    id = id,
    type = type.name,
    startTime = startTime,
    endTime = endTime,
    durationMinutes = durationMinutes,
    distanceMeters = distanceMeters,
    avgHeartRateBpm = avgHeartRateBpm,
    calories = calories,
    gpsSource = gpsSource.name,
    timestamp = timestamp,
    synced = false,
)

private fun WorkoutSessionEntity.toModel() = WorkoutSession(
    id = id,
    type = WorkoutType.valueOf(type),
    startTime = startTime,
    endTime = endTime,
    durationMinutes = durationMinutes,
    distanceMeters = distanceMeters,
    avgHeartRateBpm = avgHeartRateBpm,
    calories = calories,
    gpsSource = GpsSource.valueOf(gpsSource),
    timestamp = timestamp,
)
