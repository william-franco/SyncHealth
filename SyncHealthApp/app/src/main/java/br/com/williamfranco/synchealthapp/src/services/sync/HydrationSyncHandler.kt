package br.com.williamfranco.synchealthapp.src.services.sync

import br.com.williamfranco.synchealth.core.models.HydrationEntry
import br.com.williamfranco.synchealth.core.sync.SyncEvent
import br.com.williamfranco.synchealthapp.src.features.hydration.repositories.HydrationRepository

class HydrationSyncHandler(
    private val repository: HydrationRepository,
) {
    suspend fun handle(event: SyncEvent) {
        when (event) {
            is SyncEvent.HydrationLogged -> repository.applyRemoteEntry(event.entry)
            is SyncEvent.GoalsUpdated -> repository.applyRemoteGoals(event.goals)
            else -> Unit
        }
    }

    fun createHydrationEvent(amountMl: Int): SyncEvent.HydrationLogged {
        val entry = HydrationEntry(
            id = "hyd-${System.currentTimeMillis()}",
            amountMl = amountMl,
            timestamp = System.currentTimeMillis(),
        )
        return SyncEvent.HydrationLogged(entry)
    }
}
