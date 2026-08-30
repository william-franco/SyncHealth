package br.com.williamfranco.synchealthapp.src.features.heart_rate.repositories

import br.com.williamfranco.synchealthapp.src.ble.BleSyncEngine
import br.com.williamfranco.synchealthapp.src.ble.ReconciliationPolicy
import br.com.williamfranco.synchealthapp.src.utils.DateUtils
import br.com.williamfranco.synchealthapp.src.utils.HeartRateZoneCalculator
import br.com.williamfranco.synchealth.core.models.DailyGoals
import br.com.williamfranco.synchealth.core.models.DayHeartRate
import br.com.williamfranco.synchealth.core.models.HeartRateEntry
import br.com.williamfranco.synchealth.core.models.HeartRateState
import br.com.williamfranco.synchealth.core.models.HeartRateZone
import br.com.williamfranco.synchealthapp.src.features.heart_rate.repositories.HeartRateRepository
import br.com.williamfranco.synchealthapp.src.data.local.HeartRateEntryEntity
import br.com.williamfranco.synchealthapp.src.data.local.SyncHealthDatabase
import br.com.williamfranco.synchealthapp.src.data.local.buildDayHeartRate
import br.com.williamfranco.synchealthapp.src.data.local.dayRange
import br.com.williamfranco.synchealthapp.src.data.local.toEntity
import br.com.williamfranco.synchealthapp.src.data.local.toModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PhoneHeartRateRepositoryImpl(
    private val database: SyncHealthDatabase,
    private val bleSyncEngine: BleSyncEngine,
) : HeartRateRepository {
    private val _currentBpm = MutableStateFlow<Int?>(null)
    override val currentBpm: StateFlow<Int?> = _currentBpm.asStateFlow()

    private val _lastRecordedBpm = MutableStateFlow<Int?>(null)
    override val lastRecordedBpm: StateFlow<Int?> = _lastRecordedBpm.asStateFlow()

    private val _minBpm = MutableStateFlow(60)
    override val minBpm: StateFlow<Int> = _minBpm.asStateFlow()

    private val _maxBpm = MutableStateFlow(120)
    override val maxBpm: StateFlow<Int> = _maxBpm.asStateFlow()

    private val _currentZone = MutableStateFlow<HeartRateZone?>(null)
    override val currentZone: StateFlow<HeartRateZone?> = _currentZone.asStateFlow()

    override suspend fun loadToday() {
        val goals = database.dailyGoalsDao().get()?.toModel() ?: DailyGoals()
        _minBpm.value = goals.heartRateMinBpm
        _maxBpm.value = goals.heartRateMaxBpm
        val today = DateUtils.todayKey()
        val (start, end) = dayRange(today)
        _lastRecordedBpm.value = database.heartRateEntryDao().latestBetween(start, end)?.bpm
        _currentZone.value = _lastRecordedBpm.value?.let { HeartRateZoneCalculator.zoneFor(it) }
    }

    override suspend fun startMeasurement() = Unit

    override suspend fun stopMeasurement() = Unit

    override suspend fun recordPeriodic() = Unit

    override suspend fun updateAlertRange(minBpm: Int, maxBpm: Int) {
        val current = database.dailyGoalsDao().get()?.toModel() ?: DailyGoals()
        val updated = current.copy(
            heartRateMinBpm = minBpm,
            heartRateMaxBpm = maxBpm,
            updatedAt = System.currentTimeMillis(),
        )
        database.dailyGoalsDao().upsert(updated.toEntity())
        _minBpm.value = minBpm
        _maxBpm.value = maxBpm
        bleSyncEngine.publishGoals(updated)
    }

    override suspend fun getTodayEntries(): List<HeartRateEntry> {
        val today = DateUtils.todayKey()
        val (start, end) = dayRange(today)
        return database.heartRateEntryDao().entriesBetween(start, end).map { it.toModel() }
    }

    override suspend fun getWeeklyHistory(): List<DayHeartRate> {
        val days = DateUtils.daysAgo(7)
        return buildDayHeartRate(database.heartRateEntryDao(), days)
    }

    override suspend fun applyRemoteEntry(entry: HeartRateEntry) {
        database.heartRateEntryDao().insert(
            HeartRateEntryEntity(entry.id, entry.bpm, entry.timestamp, entry.isAlert, synced = true),
        )
        _lastRecordedBpm.value = entry.bpm
        _currentBpm.value = entry.bpm
        _currentZone.value = HeartRateZoneCalculator.zoneFor(entry.bpm)
        bleSyncEngine.publishHeartRateState(currentState())
        bleSyncEngine.acknowledgeEvent(entry.id)
    }

    override suspend fun applyRemoteGoals(goals: DailyGoals) {
        val current = database.dailyGoalsDao().get()?.toModel()
        if (ReconciliationPolicy.shouldApplyGoals(goals, current)) {
            database.dailyGoalsDao().upsert(goals.toEntity())
            _minBpm.value = goals.heartRateMinBpm
            _maxBpm.value = goals.heartRateMaxBpm
        }
    }

    override suspend fun currentState(): HeartRateState =
        HeartRateState(
            lastBpm = _lastRecordedBpm.value,
            minBpm = _minBpm.value,
            maxBpm = _maxBpm.value,
            updatedAt = System.currentTimeMillis(),
        )
}
