package br.com.williamfranco.synchealthwear.src.features.steps.repositories

import br.com.williamfranco.synchealthwear.src.ble.BleSyncEngine
import br.com.williamfranco.synchealthwear.src.ble.ReconciliationPolicy
import br.com.williamfranco.synchealthwear.src.utils.DateUtils
import br.com.williamfranco.synchealthwear.src.utils.StepsGoalValidator
import br.com.williamfranco.synchealth.core.models.DailyGoals
import br.com.williamfranco.synchealth.core.models.DaySteps
import br.com.williamfranco.synchealth.core.models.StepEntry
import br.com.williamfranco.synchealth.core.models.StepsState
import br.com.williamfranco.synchealth.core.sync.SyncEvent
import br.com.williamfranco.synchealthwear.src.features.steps.repositories.StepsRepository
import br.com.williamfranco.synchealthwear.src.data.local.TodayStepsEntity
import br.com.williamfranco.synchealthwear.src.data.local.WearDatabase
import br.com.williamfranco.synchealthwear.src.data.local.toCachedEntity
import br.com.williamfranco.synchealthwear.src.data.local.toModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class WearStepsRepositoryImpl(
    private val database: WearDatabase,
    private val bleSyncEngine: BleSyncEngine,
) : StepsRepository {
    private val _todaySteps = MutableStateFlow(0)
    override val todaySteps: StateFlow<Int> = _todaySteps.asStateFlow()

    private val _stepsGoal = MutableStateFlow(10_000)
    override val stepsGoal: StateFlow<Int> = _stepsGoal.asStateFlow()

    override suspend fun loadToday() {
        val date = DateUtils.todayKey()
        val cached = database.todayStepsDao().get(date)
        val goals = database.cachedGoalsDao().get()?.toModel() ?: DailyGoals()
        _stepsGoal.value = cached?.goal ?: goals.stepsTarget
        _todaySteps.value = cached?.totalSteps ?: 0
    }

    override suspend fun addSteps(count: Int) {
        if (count <= 0) return
        val date = DateUtils.todayKey()
        val newTotal = _todaySteps.value + count
        _todaySteps.value = newTotal
        database.todayStepsDao().upsert(
            TodayStepsEntity(date, newTotal, _stepsGoal.value, System.currentTimeMillis()),
        )
        val entry = StepEntry("step-${System.currentTimeMillis()}", count, System.currentTimeMillis())
        val state = currentState()
        bleSyncEngine.publishStepsState(state)
        bleSyncEngine.publishEvent(SyncEvent.StepsUpdated(entry))
    }

    override suspend fun updateGoal(target: Int) {
        val validated = StepsGoalValidator.validate(target)
        _stepsGoal.value = validated
        val date = DateUtils.todayKey()
        database.todayStepsDao().upsert(
            TodayStepsEntity(date, _todaySteps.value, validated, System.currentTimeMillis()),
        )
    }

    override suspend fun getWeeklyHistory(): List<DaySteps> =
        listOf(DaySteps(DateUtils.todayKey(), _todaySteps.value))

    override suspend fun getMonthlyHistory(): List<DaySteps> = getWeeklyHistory()

    override suspend fun applyRemoteEntry(entry: StepEntry) {
        addSteps(entry.stepCount)
    }

    override suspend fun applyRemoteGoals(goals: DailyGoals) {
        val current = database.cachedGoalsDao().get()?.toModel()
        if (ReconciliationPolicy.shouldApplyGoals(goals, current)) {
            database.cachedGoalsDao().upsert(goals.toCachedEntity())
            _stepsGoal.value = goals.stepsTarget
        }
    }

    override suspend fun currentState(): StepsState =
        StepsState(_stepsGoal.value, _todaySteps.value, System.currentTimeMillis())
}
