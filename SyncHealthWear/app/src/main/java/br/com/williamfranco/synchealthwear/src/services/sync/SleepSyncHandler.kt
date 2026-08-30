package br.com.williamfranco.synchealthwear.src.services.sync

import br.com.williamfranco.synchealth.core.sync.SyncEvent
import br.com.williamfranco.synchealthwear.src.features.sleep.repositories.SleepRepository

class SleepSyncHandler(
    private val sleepRepository: SleepRepository,
) {
    suspend fun handle(event: SyncEvent.SleepSessionRecorded) {
        sleepRepository.applyRemoteSession(event.session)
    }
}
