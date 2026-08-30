package br.com.williamfranco.synchealthwear.src.features.hydration.repositories

import br.com.williamfranco.synchealthwear.src.ble.BleSyncEngine
import br.com.williamfranco.synchealthwear.src.ble.ReconciliationPolicy
import br.com.williamfranco.synchealthwear.src.utils.DateUtils
import br.com.williamfranco.synchealth.core.models.DailyGoals
import br.com.williamfranco.synchealth.core.models.DayHydration
import br.com.williamfranco.synchealth.core.models.HydrationEntry
import br.com.williamfranco.synchealth.core.models.HydrationState
import br.com.williamfranco.synchealth.core.sync.SyncEvent
import br.com.williamfranco.synchealthwear.src.features.hydration.repositories.HydrationRepository
import br.com.williamfranco.synchealthwear.src.data.local.TodayHydrationEntity
import br.com.williamfranco.synchealthwear.src.data.local.WearDatabase
import br.com.williamfranco.synchealthwear.src.data.local.toCachedEntity
import br.com.williamfranco.synchealthwear.src.data.local.toModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class WearHydrationRepositoryImpl(
    private val database: WearDatabase,
    private val bleSyncEngine: BleSyncEngine,
) : HydrationRepository {
    private val _todayTotalMl = MutableStateFlow(0)
    override val todayTotalMl: StateFlow<Int> = _todayTotalMl.asStateFlow()

    private val _hydrationGoal = MutableStateFlow(2_000)
    override val hydrationGoal: StateFlow<Int> = _hydrationGoal.asStateFlow()

    private val _todayEntries = MutableStateFlow<List<HydrationEntry>>(emptyList())
    override val todayEntries: StateFlow<List<HydrationEntry>> = _todayEntries.asStateFlow()

    override suspend fun loadToday() {
        val date = DateUtils.todayKey()
        val goals = database.cachedGoalsDao().get()?.toModel() ?: DailyGoals()
        _hydrationGoal.value = goals.hydrationTargetMl
        refreshToday(date)
    }

    override suspend fun logWater(amountMl: Int) {
        val date = DateUtils.todayKey()
        val entry = HydrationEntry(
            id = "hyd-${System.currentTimeMillis()}",
            amountMl = amountMl,
            timestamp = System.currentTimeMillis(),
        )
        database.todayHydrationDao().insert(
            TodayHydrationEntity(entry.id, date, entry.amountMl, entry.timestamp),
        )
        refreshToday(date)
        bleSyncEngine.publishHydrationState(currentState())
        bleSyncEngine.publishEvent(SyncEvent.HydrationLogged(entry))
    }

    override suspend fun updateGoal(targetMl: Int) = Unit

    override suspend fun deleteEntry(id: String) = Unit

    override suspend fun getWeeklyHistory(): List<DayHydration> =
        listOf(DayHydration(DateUtils.todayKey(), _todayTotalMl.value))

    override suspend fun applyRemoteEntry(entry: HydrationEntry) {
        val date = DateUtils.todayKey()
        database.todayHydrationDao().insert(
            TodayHydrationEntity(entry.id, date, entry.amountMl, entry.timestamp),
        )
        refreshToday(date)
    }

    override suspend fun applyRemoteGoals(goals: DailyGoals) {
        val current = database.cachedGoalsDao().get()?.toModel()
        if (ReconciliationPolicy.shouldApplyGoals(goals, current)) {
            database.cachedGoalsDao().upsert(goals.toCachedEntity())
            _hydrationGoal.value = goals.hydrationTargetMl
        }
    }

    override suspend fun currentState(): HydrationState =
        HydrationState(_hydrationGoal.value, _todayTotalMl.value, System.currentTimeMillis())

    private suspend fun refreshToday(date: String) {
        _todayTotalMl.value = database.todayHydrationDao().totalForDate(date)
        _todayEntries.value = database.todayHydrationDao().entriesForDate(date).map { it.toModel() }
    }
}
