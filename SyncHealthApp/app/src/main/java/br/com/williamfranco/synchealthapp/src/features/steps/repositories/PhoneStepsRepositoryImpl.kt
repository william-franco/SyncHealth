package br.com.williamfranco.synchealthapp.src.features.steps.repositories

import br.com.williamfranco.synchealthapp.src.ble.BleSyncEngine
import br.com.williamfranco.synchealthapp.src.ble.ReconciliationPolicy
import br.com.williamfranco.synchealthapp.src.utils.DateUtils
import br.com.williamfranco.synchealthapp.src.utils.StepsGoalValidator
import br.com.williamfranco.synchealth.core.models.DailyGoals
import br.com.williamfranco.synchealth.core.models.DaySteps
import br.com.williamfranco.synchealth.core.models.StepEntry
import br.com.williamfranco.synchealth.core.models.StepsState
import br.com.williamfranco.synchealth.core.sync.SyncEvent
import br.com.williamfranco.synchealthapp.src.features.steps.repositories.StepsRepository
import br.com.williamfranco.synchealthapp.src.data.local.StepEntryEntity
import br.com.williamfranco.synchealthapp.src.data.local.SyncHealthDatabase
import br.com.williamfranco.synchealthapp.src.data.local.buildDaySteps
import br.com.williamfranco.synchealthapp.src.data.local.dayRange
import br.com.williamfranco.synchealthapp.src.data.local.toEntity
import br.com.williamfranco.synchealthapp.src.data.local.toModel
import br.com.williamfranco.synchealthapp.src.sensors.PhoneStepCounterManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PhoneStepsRepositoryImpl(
    private val database: SyncHealthDatabase,
    private val bleSyncEngine: BleSyncEngine,
    private val stepCounterManager: PhoneStepCounterManager,
) : StepsRepository {
    private val _todaySteps = MutableStateFlow(0)
    override val todaySteps: StateFlow<Int> = _todaySteps.asStateFlow()

    private val _stepsGoal = MutableStateFlow(10_000)
    override val stepsGoal: StateFlow<Int> = _stepsGoal.asStateFlow()

    init {
        stepCounterManager.onStepsDetected = { delta ->
            kotlinx.coroutines.runBlocking { addSteps(delta) }
        }
    }

    override suspend fun loadToday() {
        val goals = database.dailyGoalsDao().get()?.toModel() ?: DailyGoals()
        _stepsGoal.value = goals.stepsTarget
        refreshTodayTotal()
        if (!bleSyncEngine.isConnected.value) {
            stepCounterManager.start()
        }
    }

    override suspend fun addSteps(count: Int) {
        if (count <= 0) return
        val entry = StepEntry(
            id = "step-${System.currentTimeMillis()}",
            stepCount = count,
            timestamp = System.currentTimeMillis(),
        )
        database.stepEntryDao().insert(StepEntryEntity(entry.id, entry.stepCount, entry.timestamp, synced = false))
        refreshTodayTotal()
        val state = currentState()
        bleSyncEngine.publishStepsState(state)
        bleSyncEngine.publishEvent(SyncEvent.StepsUpdated(entry))
    }

    override suspend fun updateGoal(target: Int) {
        val validated = StepsGoalValidator.validate(target)
        val current = database.dailyGoalsDao().get()?.toModel() ?: DailyGoals()
        val updated = current.copy(stepsTarget = validated, updatedAt = System.currentTimeMillis())
        database.dailyGoalsDao().upsert(updated.toEntity())
        _stepsGoal.value = validated
        bleSyncEngine.publishGoals(updated)
    }

    override suspend fun getWeeklyHistory(): List<DaySteps> {
        val days = DateUtils.daysAgo(7)
        return buildDaySteps(database.stepEntryDao(), days)
    }

    override suspend fun getMonthlyHistory(): List<DaySteps> {
        val days = DateUtils.daysAgo(30)
        return buildDaySteps(database.stepEntryDao(), days)
    }

    override suspend fun applyRemoteEntry(entry: StepEntry) {
        database.stepEntryDao().insert(StepEntryEntity(entry.id, entry.stepCount, entry.timestamp, synced = true))
        refreshTodayTotal()
        bleSyncEngine.acknowledgeEvent(entry.id)
    }

    override suspend fun applyRemoteGoals(goals: DailyGoals) {
        val current = database.dailyGoalsDao().get()?.toModel()
        if (ReconciliationPolicy.shouldApplyGoals(goals, current)) {
            database.dailyGoalsDao().upsert(goals.toEntity())
            _stepsGoal.value = goals.stepsTarget
        }
    }

    override suspend fun currentState(): StepsState =
        StepsState(
            goal = _stepsGoal.value,
            totalSteps = _todaySteps.value,
            updatedAt = System.currentTimeMillis(),
        )

    private suspend fun refreshTodayTotal() {
        val today = DateUtils.todayKey()
        val (start, end) = dayRange(today)
        _todaySteps.value = database.stepEntryDao().totalBetween(start, end)
    }
}
