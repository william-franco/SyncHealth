package br.com.williamfranco.synchealthapp.src.services

import br.com.williamfranco.synchealthapp.src.ble.BleSyncEngine
import br.com.williamfranco.synchealth.core.sync.AckListener
import br.com.williamfranco.synchealth.core.sync.SyncEvent
import br.com.williamfranco.synchealth.core.sync.SyncEventListener
import br.com.williamfranco.synchealthapp.src.features.heart_rate.repositories.HeartRateRepository
import br.com.williamfranco.synchealthapp.src.features.hydration.repositories.HydrationRepository
import br.com.williamfranco.synchealthapp.src.features.sleep.repositories.SleepRepository
import br.com.williamfranco.synchealthapp.src.services.sync.SleepSyncHandler
import br.com.williamfranco.synchealthapp.src.features.steps.repositories.StepsRepository
import br.com.williamfranco.synchealthapp.src.services.sync.WorkoutSyncHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SyncEventCoordinator(
    private val bleSyncEngine: BleSyncEngine,
    private val stepsRepository: StepsRepository,
    private val hydrationRepository: HydrationRepository,
    private val heartRateRepository: HeartRateRepository,
    private val sleepRepository: SleepRepository,
    private val sleepSyncHandler: SleepSyncHandler,
    private val workoutSyncHandler: WorkoutSyncHandler,
    private val gpsBridgeController: PhoneGpsBridgeController,
) : SyncEventListener, AckListener {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun start() {
        bleSyncEngine.addEventListener(this)
        bleSyncEngine.addAckListener(this)
    }

    override fun onSyncEvent(event: SyncEvent) {
        scope.launch {
            when (event) {
                is SyncEvent.StepsUpdated -> stepsRepository.applyRemoteEntry(event.entry)
                is SyncEvent.HydrationLogged -> hydrationRepository.applyRemoteEntry(event.entry)
                is SyncEvent.HeartRateRecorded -> heartRateRepository.applyRemoteEntry(event.entry)
                is SyncEvent.GoalsUpdated -> {
                    stepsRepository.applyRemoteGoals(event.goals)
                    hydrationRepository.applyRemoteGoals(event.goals)
                    heartRateRepository.applyRemoteGoals(event.goals)
                    sleepRepository.applyRemoteGoals(event.goals)
                }
                is SyncEvent.SleepSessionRecorded -> sleepSyncHandler.handle(event)
                is SyncEvent.WorkoutStarted -> {
                    workoutSyncHandler.handle(event)
                    gpsBridgeController.startForSession(event.session.id)
                }
                is SyncEvent.WorkoutUpdated -> workoutSyncHandler.handle(event)
                is SyncEvent.WorkoutCompleted -> {
                    workoutSyncHandler.handle(event)
                    gpsBridgeController.stop()
                }
                is SyncEvent.DailyProgressSnapshot -> Unit
            }
        }
    }

    override fun onAckReceived(eventId: String) = Unit
}
