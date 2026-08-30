package br.com.williamfranco.synchealthapp.src.features.sleep.repositories

import br.com.williamfranco.synchealthapp.src.ble.BleSyncEngine
import br.com.williamfranco.synchealthapp.src.ble.ReconciliationPolicy
import br.com.williamfranco.synchealthapp.src.utils.DateUtils
import br.com.williamfranco.synchealth.core.models.DailyGoals
import br.com.williamfranco.synchealth.core.models.DaySleep
import br.com.williamfranco.synchealth.core.models.SleepSession
import br.com.williamfranco.synchealth.core.models.SleepState
import br.com.williamfranco.synchealth.core.sync.SyncEvent
import br.com.williamfranco.synchealthapp.src.features.sleep.repositories.SleepRepository
import br.com.williamfranco.synchealthapp.src.data.local.SleepSessionEntity
import br.com.williamfranco.synchealthapp.src.data.local.SyncHealthDatabase
import br.com.williamfranco.synchealthapp.src.data.local.dayRange
import br.com.williamfranco.synchealthapp.src.data.local.toEntity
import br.com.williamfranco.synchealthapp.src.data.local.toModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PhoneSleepRepositoryImpl(
    private val database: SyncHealthDatabase,
    private val bleSyncEngine: BleSyncEngine,
) : SleepRepository {
    private val _todayMinutes = MutableStateFlow(0)
    override val todayMinutes: StateFlow<Int> = _todayMinutes.asStateFlow()

    private val _sleepGoal = MutableStateFlow(480)
    override val sleepGoal: StateFlow<Int> = _sleepGoal.asStateFlow()

    private val _lastSession = MutableStateFlow<SleepSession?>(null)
    override val lastSession: StateFlow<SleepSession?> = _lastSession.asStateFlow()

    override suspend fun loadToday() {
        val goals = database.dailyGoalsDao().get()?.toModel() ?: DailyGoals()
        _sleepGoal.value = goals.sleepTargetMinutes
        refreshToday()
    }

    override suspend fun startManualSleep() = Unit

    override suspend fun endManualSleep() = Unit

    override suspend fun recordSession(session: SleepSession, fromRemote: Boolean) {
        database.sleepSessionDao().insert(session.toEntity())
        refreshToday()
        if (!fromRemote) {
            bleSyncEngine.publishSleepState(currentState())
            bleSyncEngine.publishEvent(SyncEvent.SleepSessionRecorded(session))
        }
    }

    override suspend fun getWeeklyHistory(): List<DaySleep> {
        val days = DateUtils.daysAgo(7)
        return days.map { date ->
            val (start, end) = dayRange(date)
            DaySleep(date, database.sleepSessionDao().totalMinutesBetween(start, end))
        }
    }

    override suspend fun applyRemoteSession(session: SleepSession) {
        recordSession(session, fromRemote = true)
        bleSyncEngine.acknowledgeEvent(session.id)
    }

    override suspend fun applyRemoteGoals(goals: DailyGoals) {
        val current = database.dailyGoalsDao().get()?.toModel()
        if (ReconciliationPolicy.shouldApplyGoals(goals, current)) {
            database.dailyGoalsDao().upsert(goals.toEntity())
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

    private suspend fun refreshToday() {
        val today = DateUtils.todayKey()
        val (start, end) = dayRange(today)
        _todayMinutes.value = database.sleepSessionDao().totalMinutesBetween(start, end)
        _lastSession.value = database.sleepSessionDao().getAll()
            .firstOrNull { it.timestamp in start until end }
            ?.toSleepModel()
    }
}

private fun SleepSession.toEntity() = SleepSessionEntity(
    id = id,
    startTime = startTime,
    endTime = endTime,
    totalMinutes = totalMinutes,
    deepMinutes = deepMinutes,
    lightMinutes = lightMinutes,
    remMinutes = remMinutes,
    source = source.name,
    timestamp = timestamp,
    synced = false,
)

private fun SleepSessionEntity.toSleepModel() = SleepSession(
    id = id,
    startTime = startTime,
    endTime = endTime,
    totalMinutes = totalMinutes,
    deepMinutes = deepMinutes,
    lightMinutes = lightMinutes,
    remMinutes = remMinutes,
    source = br.com.williamfranco.synchealth.core.models.SleepSource.valueOf(source),
    timestamp = timestamp,
)
