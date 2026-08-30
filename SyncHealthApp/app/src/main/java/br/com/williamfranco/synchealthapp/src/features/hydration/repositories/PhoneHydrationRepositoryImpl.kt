package br.com.williamfranco.synchealthapp.src.features.hydration.repositories

import br.com.williamfranco.synchealthapp.src.ble.BleSyncEngine
import br.com.williamfranco.synchealthapp.src.ble.ReconciliationPolicy
import br.com.williamfranco.synchealthapp.src.utils.DateUtils
import br.com.williamfranco.synchealthapp.src.utils.HydrationGoalValidator
import br.com.williamfranco.synchealth.core.models.DailyGoals
import br.com.williamfranco.synchealth.core.models.DayHydration
import br.com.williamfranco.synchealth.core.models.HydrationEntry
import br.com.williamfranco.synchealth.core.models.HydrationState
import br.com.williamfranco.synchealth.core.sync.SyncEvent
import br.com.williamfranco.synchealthapp.src.features.hydration.repositories.HydrationRepository
import br.com.williamfranco.synchealthapp.src.data.local.HydrationEntryEntity
import br.com.williamfranco.synchealthapp.src.data.local.SyncHealthDatabase
import br.com.williamfranco.synchealthapp.src.data.local.buildDayHydration
import br.com.williamfranco.synchealthapp.src.data.local.dayRange
import br.com.williamfranco.synchealthapp.src.data.local.toEntity
import br.com.williamfranco.synchealthapp.src.data.local.toModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PhoneHydrationRepositoryImpl(
    private val database: SyncHealthDatabase,
    private val bleSyncEngine: BleSyncEngine,
) : HydrationRepository {
    private val _todayTotalMl = MutableStateFlow(0)
    override val todayTotalMl: StateFlow<Int> = _todayTotalMl.asStateFlow()

    private val _hydrationGoal = MutableStateFlow(2_000)
    override val hydrationGoal: StateFlow<Int> = _hydrationGoal.asStateFlow()

    private val _todayEntries = MutableStateFlow<List<HydrationEntry>>(emptyList())
    override val todayEntries: StateFlow<List<HydrationEntry>> = _todayEntries.asStateFlow()

    override suspend fun loadToday() {
        val goals = database.dailyGoalsDao().get()?.toModel() ?: DailyGoals()
        _hydrationGoal.value = goals.hydrationTargetMl
        refreshToday()
    }

    override suspend fun logWater(amountMl: Int) {
        val entry = HydrationEntry(
            id = "hyd-${System.currentTimeMillis()}",
            amountMl = amountMl,
            timestamp = System.currentTimeMillis(),
        )
        database.hydrationEntryDao().insert(HydrationEntryEntity(entry.id, entry.amountMl, entry.timestamp))
        refreshToday()
        bleSyncEngine.publishHydrationState(currentState())
        bleSyncEngine.publishEvent(SyncEvent.HydrationLogged(entry))
    }

    override suspend fun updateGoal(targetMl: Int) {
        val validated = HydrationGoalValidator.validate(targetMl)
        val current = database.dailyGoalsDao().get()?.toModel() ?: DailyGoals()
        val updated = current.copy(hydrationTargetMl = validated, updatedAt = System.currentTimeMillis())
        database.dailyGoalsDao().upsert(updated.toEntity())
        _hydrationGoal.value = validated
        bleSyncEngine.publishGoals(updated)
    }

    override suspend fun deleteEntry(id: String) {
        database.hydrationEntryDao().deleteById(id)
        refreshToday()
    }

    override suspend fun getWeeklyHistory(): List<DayHydration> {
        val days = DateUtils.daysAgo(7)
        return buildDayHydration(database.hydrationEntryDao(), days)
    }

    override suspend fun applyRemoteEntry(entry: HydrationEntry) {
        database.hydrationEntryDao().insert(HydrationEntryEntity(entry.id, entry.amountMl, entry.timestamp, synced = true))
        refreshToday()
        bleSyncEngine.acknowledgeEvent(entry.id)
    }

    override suspend fun applyRemoteGoals(goals: DailyGoals) {
        val current = database.dailyGoalsDao().get()?.toModel()
        if (ReconciliationPolicy.shouldApplyGoals(goals, current)) {
            database.dailyGoalsDao().upsert(goals.toEntity())
            _hydrationGoal.value = goals.hydrationTargetMl
        }
    }

    override suspend fun currentState(): HydrationState =
        HydrationState(
            goalMl = _hydrationGoal.value,
            totalMl = _todayTotalMl.value,
            updatedAt = System.currentTimeMillis(),
        )

    private suspend fun refreshToday() {
        val today = DateUtils.todayKey()
        val (start, end) = dayRange(today)
        _todayTotalMl.value = database.hydrationEntryDao().totalBetween(start, end)
        _todayEntries.value = database.hydrationEntryDao()
            .entriesBetween(start, end)
            .map { it.toModel() }
    }
}
