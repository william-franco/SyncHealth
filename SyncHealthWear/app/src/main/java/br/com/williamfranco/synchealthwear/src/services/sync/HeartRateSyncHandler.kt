package br.com.williamfranco.synchealthwear.src.services.sync

import br.com.williamfranco.synchealthwear.src.utils.HeartRateAlertEvaluator
import br.com.williamfranco.synchealth.core.models.HeartRateEntry
import br.com.williamfranco.synchealth.core.sync.SyncEvent
import br.com.williamfranco.synchealthwear.src.features.heart_rate.repositories.HeartRateRepository

class HeartRateSyncHandler(
    private val repository: HeartRateRepository,
) {
    suspend fun handle(event: SyncEvent) {
        when (event) {
            is SyncEvent.HeartRateRecorded -> repository.applyRemoteEntry(event.entry)
            is SyncEvent.GoalsUpdated -> repository.applyRemoteGoals(event.goals)
            else -> Unit
        }
    }

    fun createHeartRateEvent(bpm: Int, minBpm: Int, maxBpm: Int): SyncEvent.HeartRateRecorded {
        val entry = HeartRateEntry(
            id = "hr-${System.currentTimeMillis()}",
            bpm = bpm,
            timestamp = System.currentTimeMillis(),
            isAlert = HeartRateAlertEvaluator.isOutOfRange(bpm, minBpm, maxBpm),
        )
        return SyncEvent.HeartRateRecorded(entry)
    }
}
