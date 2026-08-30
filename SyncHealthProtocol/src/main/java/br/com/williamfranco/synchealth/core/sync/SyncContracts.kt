package br.com.williamfranco.synchealth.core.sync

import br.com.williamfranco.synchealth.core.models.DailyGoals
import br.com.williamfranco.synchealth.core.models.DailyProgress
import br.com.williamfranco.synchealth.core.models.HeartRateEntry
import br.com.williamfranco.synchealth.core.models.HydrationEntry
import br.com.williamfranco.synchealth.core.models.SleepSession
import br.com.williamfranco.synchealth.core.models.StepEntry
import br.com.williamfranco.synchealth.core.models.WorkoutSession
import kotlinx.serialization.Serializable

@Serializable
sealed class SyncEvent {
    @Serializable
    data class HydrationLogged(val entry: HydrationEntry) : SyncEvent()

    @Serializable
    data class HeartRateRecorded(val entry: HeartRateEntry) : SyncEvent()

    @Serializable
    data class StepsUpdated(val entry: StepEntry) : SyncEvent()

    @Serializable
    data class GoalsUpdated(val goals: DailyGoals) : SyncEvent()

    @Serializable
    data class DailyProgressSnapshot(val progress: DailyProgress) : SyncEvent()

    @Serializable
    data class SleepSessionRecorded(val session: SleepSession) : SyncEvent()

    @Serializable
    data class WorkoutStarted(val session: WorkoutSession) : SyncEvent()

    @Serializable
    data class WorkoutUpdated(val session: WorkoutSession) : SyncEvent()

    @Serializable
    data class WorkoutCompleted(val session: WorkoutSession) : SyncEvent()
}

enum class SyncMessageType {
    EVENT,
    GOALS,
    STEPS_STATE,
    HYDRATION_STATE,
    HEART_RATE_STATE,
    SLEEP_STATE,
    WORKOUT_STATE,
    ACK,
}

@Serializable
data class PendingSyncMessage(
    val id: String,
    val type: String,
    val payload: String,
    val createdAt: Long = System.currentTimeMillis(),
    val retryCount: Int = 0,
)

interface SyncEventListener {
    fun onSyncEvent(event: SyncEvent)
}

interface ConnectionStateListener {
    fun onConnectionStateChanged(connected: Boolean)
}

interface AckListener {
    fun onAckReceived(eventId: String)
}
