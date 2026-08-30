package br.com.williamfranco.synchealthwear.src.services

import br.com.williamfranco.synchealthwear.src.ble.BleSyncEngine
import br.com.williamfranco.synchealth.core.sync.SyncEvent
import br.com.williamfranco.synchealth.core.sync.SyncEventListener
import br.com.williamfranco.synchealthwear.src.features.heart_rate.repositories.HeartRateRepository
import br.com.williamfranco.synchealthwear.src.features.hydration.repositories.HydrationRepository
import br.com.williamfranco.synchealthwear.src.features.hydration.repositories.HydrationReminderScheduler
import br.com.williamfranco.synchealthwear.src.features.sleep.repositories.SleepRepository
import br.com.williamfranco.synchealthwear.src.features.steps.repositories.StepsRepository
import br.com.williamfranco.synchealthwear.src.features.workout.repositories.WorkoutRepository
import br.com.williamfranco.synchealthwear.src.workers.HeartRatePeriodicWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class WearSyncEventCoordinator(
    private val bleSyncEngine: BleSyncEngine,
    private val stepsRepository: StepsRepository,
    private val hydrationRepository: HydrationRepository,
    private val heartRateRepository: HeartRateRepository,
    private val sleepRepository: SleepRepository,
    private val workoutRepository: WorkoutRepository,
    private val hydrationReminderScheduler: HydrationReminderScheduler,
    private val appContext: android.content.Context,
) : SyncEventListener {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun start() {
        bleSyncEngine.addEventListener(this)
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
                    hydrationReminderScheduler.schedule(event.goals.hydrationReminderIntervalMinutes)
                    HeartRatePeriodicWorker.schedule(appContext, event.goals.heartRateRecordIntervalMinutes)
                }
                is SyncEvent.SleepSessionRecorded -> sleepRepository.applyRemoteSession(event.session)
                is SyncEvent.WorkoutStarted -> workoutRepository.applyRemoteStart(event.session)
                is SyncEvent.WorkoutUpdated -> workoutRepository.applyRemoteUpdate(event.session)
                is SyncEvent.WorkoutCompleted -> workoutRepository.applyRemoteComplete(event.session)
                is SyncEvent.DailyProgressSnapshot -> Unit
            }
        }
    }
}
