package br.com.williamfranco.synchealthwear.src.features.workout.repositories

import br.com.williamfranco.synchealth.core.models.ActiveWorkoutState
import br.com.williamfranco.synchealth.core.models.DayWorkout
import br.com.williamfranco.synchealth.core.models.WorkoutSession
import br.com.williamfranco.synchealth.core.models.WorkoutType
import kotlinx.coroutines.flow.StateFlow

interface WorkoutRepository {
    val activeWorkout: StateFlow<ActiveWorkoutState?>
    val lastCompleted: StateFlow<WorkoutSession?>
    suspend fun loadToday()
    suspend fun startWorkout(type: WorkoutType, fromRemote: Boolean = false)
    suspend fun updateWorkout(session: WorkoutSession, fromRemote: Boolean = false)
    suspend fun completeWorkout(session: WorkoutSession, fromRemote: Boolean = false)
    suspend fun getWeeklyHistory(): List<DayWorkout>
    suspend fun getAllSessions(): List<WorkoutSession>
    suspend fun applyRemoteStart(session: WorkoutSession)
    suspend fun applyRemoteUpdate(session: WorkoutSession)
    suspend fun applyRemoteComplete(session: WorkoutSession)
    suspend fun currentState(): ActiveWorkoutState?
}
