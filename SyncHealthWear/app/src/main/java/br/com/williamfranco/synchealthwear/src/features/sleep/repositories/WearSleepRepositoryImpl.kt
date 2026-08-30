package br.com.williamfranco.synchealthwear.src.features.sleep.repositories

import br.com.williamfranco.synchealthwear.src.ble.BleSyncEngine
import br.com.williamfranco.synchealthwear.src.ble.ReconciliationPolicy
import br.com.williamfranco.synchealthwear.src.utils.DateUtils
import br.com.williamfranco.synchealth.core.models.DailyGoals
import br.com.williamfranco.synchealth.core.models.DaySleep
import br.com.williamfranco.synchealth.core.models.SleepSession
import br.com.williamfranco.synchealth.core.models.SleepState
import br.com.williamfranco.synchealth.core.sync.SyncEvent
import br.com.williamfranco.synchealthwear.src.features.sleep.helpers.SleepSessionMerger
import br.com.williamfranco.synchealthwear.src.features.sleep.repositories.SleepRepository
import br.com.williamfranco.synchealthwear.src.data.local.TodaySleepEntity
import br.com.williamfranco.synchealthwear.src.data.local.WearDatabase
import br.com.williamfranco.synchealthwear.src.data.local.toCachedEntity
import br.com.williamfranco.synchealthwear.src.data.local.toModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class WearSleepRepositoryImpl(
    private val database: WearDatabase,
    private val bleSyncEngine: BleSyncEngine,
) : SleepRepository {
    private val _todayMinutes = MutableStateFlow(0)
    override val todayMinutes: StateFlow<Int> = _todayMinutes.asStateFlow()

    private val _sleepGoal = MutableStateFlow(480)
    override val sleepGoal: StateFlow<Int> = _sleepGoal.asStateFlow()

    private val _lastSession = MutableStateFlow<SleepSession?>(null)
    override val lastSession: StateFlow<SleepSession?> = _lastSession.asStateFlow()

    private var manualStartTime: Long? = null
    private val daySessions = mutableListOf<SleepSession>()

    override suspend fun loadToday() {
        val date = DateUtils.todayKey()
        val cached = database.todaySleepDao().get(date)
        val goals = database.cachedGoalsDao().get()?.toModel() ?: DailyGoals()
        _sleepGoal.value = goals.sleepTargetMinutes
        _todayMinutes.value = cached?.totalMinutes ?: 0
    }

    override suspend fun startManualSleep() {
        manualStartTime = System.currentTimeMillis()
    }

    override suspend fun endManualSleep() {
        val start = manualStartTime ?: return
        val end = System.currentTimeMillis()
        manualStartTime = null
        val session = SleepSessionMerger.buildManualSession(start, end)
        recordSession(session, fromRemote = false)
    }

    override suspend fun recordSession(session: SleepSession, fromRemote: Boolean) {
        daySessions.add(session)
        _lastSession.value = session
        _todayMinutes.value = SleepSessionMerger.totalMinutes(daySessions)
        val date = DateUtils.todayKey()
        database.todaySleepDao().upsert(
            TodaySleepEntity(
                date = date,
                totalMinutes = _todayMinutes.value,
                lastSessionId = session.id,
                deepMinutes = session.deepMinutes,
                lightMinutes = session.lightMinutes,
                remMinutes = session.remMinutes,
                updatedAt = System.currentTimeMillis(),
            ),
        )
        if (!fromRemote) {
            bleSyncEngine.publishSleepState(currentState())
            bleSyncEngine.publishEvent(SyncEvent.SleepSessionRecorded(session))
        }
    }

    override suspend fun getWeeklyHistory(): List<DaySleep> =
        listOf(DaySleep(DateUtils.todayKey(), _todayMinutes.value))

    override suspend fun applyRemoteSession(session: SleepSession) {
        recordSession(session, fromRemote = true)
    }

    override suspend fun applyRemoteGoals(goals: DailyGoals) {
        val current = database.cachedGoalsDao().get()?.toModel()
        if (ReconciliationPolicy.shouldApplyGoals(goals, current)) {
            database.cachedGoalsDao().upsert(goals.toCachedEntity())
            _sleepGoal.value = goals.sleepTargetMinutes
        }
    }

    override suspend fun currentState(): SleepState =
        SleepState(
            goalMinutes = _sleepGoal.value,
            totalMinutesToday = _todayMinutes.value,
            lastSession = _lastSession.value,
            updatedAt = System.currentTimeMillis(),
        )
}
