package br.com.williamfranco.synchealthwear.src.services.sync

import br.com.williamfranco.synchealth.core.models.StepEntry
import br.com.williamfranco.synchealth.core.sync.SyncEvent
import br.com.williamfranco.synchealthwear.src.features.steps.repositories.StepsRepository

class StepsSyncHandler(
    private val repository: StepsRepository,
) {
    suspend fun handle(event: SyncEvent) {
        when (event) {
            is SyncEvent.StepsUpdated -> repository.applyRemoteEntry(event.entry)
            is SyncEvent.GoalsUpdated -> repository.applyRemoteGoals(event.goals)
            else -> Unit
        }
    }

    suspend fun createStepsEvent(count: Int): SyncEvent.StepsUpdated {
        val entry = StepEntry(
            id = "step-${System.currentTimeMillis()}",
            stepCount = count,
            timestamp = System.currentTimeMillis(),
        )
        return SyncEvent.StepsUpdated(entry)
    }
}
