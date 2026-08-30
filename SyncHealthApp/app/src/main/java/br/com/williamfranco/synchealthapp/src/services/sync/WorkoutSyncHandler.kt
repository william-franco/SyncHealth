package br.com.williamfranco.synchealthapp.src.services.sync

import br.com.williamfranco.synchealth.core.sync.SyncEvent
import br.com.williamfranco.synchealthapp.src.features.workout.repositories.WorkoutRepository

class WorkoutSyncHandler(
    private val workoutRepository: WorkoutRepository,
) {
    suspend fun handle(event: SyncEvent) {
        when (event) {
            is SyncEvent.WorkoutStarted -> workoutRepository.applyRemoteStart(event.session)
            is SyncEvent.WorkoutUpdated -> workoutRepository.applyRemoteUpdate(event.session)
            is SyncEvent.WorkoutCompleted -> workoutRepository.applyRemoteComplete(event.session)
            else -> Unit
        }
    }
}
