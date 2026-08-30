package br.com.williamfranco.synchealthwear.src.features.heart_rate.repositories

import br.com.williamfranco.synchealthwear.src.ble.BleSyncEngine
import br.com.williamfranco.synchealthwear.src.ble.ReconciliationPolicy
import br.com.williamfranco.synchealthwear.src.utils.DateUtils
import br.com.williamfranco.synchealthwear.src.utils.HeartRateAlertEvaluator
import br.com.williamfranco.synchealthwear.src.utils.HeartRateZoneCalculator
import br.com.williamfranco.synchealth.core.models.DailyGoals
import br.com.williamfranco.synchealth.core.models.DayHeartRate
import br.com.williamfranco.synchealth.core.models.HeartRateEntry
import br.com.williamfranco.synchealth.core.models.HeartRateState
import br.com.williamfranco.synchealth.core.models.HeartRateZone
import br.com.williamfranco.synchealth.core.sync.SyncEvent
import br.com.williamfranco.synchealthwear.src.features.heart_rate.repositories.HeartRateRepository
import br.com.williamfranco.synchealthwear.src.data.local.TodayHeartRateEntity
import br.com.williamfranco.synchealthwear.src.data.local.WearDatabase
import br.com.williamfranco.synchealthwear.src.data.local.toCachedEntity
import br.com.williamfranco.synchealthwear.src.data.local.toModel
import br.com.williamfranco.synchealthwear.src.sensors.HeartRateSensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class WearHeartRateRepositoryImpl(
    private val database: WearDatabase,
    private val bleSyncEngine: BleSyncEngine,
    private val heartRateSensorManager: HeartRateSensorManager,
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

    init {
        heartRateSensorManager.onBpmUpdate = { bpm ->
            _currentBpm.value = bpm
            _currentZone.value = HeartRateZoneCalculator.zoneFor(bpm)
        }
    }

    override suspend fun loadToday() {
        val goals = database.cachedGoalsDao().get()?.toModel() ?: DailyGoals()
        _minBpm.value = goals.heartRateMinBpm
        _maxBpm.value = goals.heartRateMaxBpm
        val date = DateUtils.todayKey()
        _lastRecordedBpm.value = database.todayHeartRateDao().latestForDate(date)?.bpm
    }

    override suspend fun startMeasurement() {
        heartRateSensorManager.start()
    }

    override suspend fun stopMeasurement() {
        heartRateSensorManager.stop()
    }

    override suspend fun recordPeriodic() {
        val bpm = _currentBpm.value ?: return
        recordBpm(bpm)
    }

    override suspend fun updateAlertRange(minBpm: Int, maxBpm: Int) {
        _minBpm.value = minBpm
        _maxBpm.value = maxBpm
    }

    override suspend fun getTodayEntries(): List<HeartRateEntry> {
        val date = DateUtils.todayKey()
        return database.todayHeartRateDao().entriesForDate(date).map { it.toModel() }
    }

    override suspend fun getWeeklyHistory(): List<DayHeartRate> {
        val entries = getTodayEntries()
        if (entries.isEmpty()) return listOf(DayHeartRate(DateUtils.todayKey(), 0, 0, 0))
        return listOf(
            DayHeartRate(
                date = DateUtils.todayKey(),
                averageBpm = entries.map { it.bpm }.average().toInt(),
                minBpm = entries.minOf { it.bpm },
                maxBpm = entries.maxOf { it.bpm },
            ),
        )
    }

    override suspend fun applyRemoteEntry(entry: HeartRateEntry) {
        recordBpm(entry.bpm)
    }

    override suspend fun applyRemoteGoals(goals: DailyGoals) {
        val current = database.cachedGoalsDao().get()?.toModel()
        if (ReconciliationPolicy.shouldApplyGoals(goals, current)) {
            database.cachedGoalsDao().upsert(goals.toCachedEntity())
            _minBpm.value = goals.heartRateMinBpm
            _maxBpm.value = goals.heartRateMaxBpm
        }
    }

    override suspend fun currentState(): HeartRateState =
        HeartRateState(_lastRecordedBpm.value, _minBpm.value, _maxBpm.value, System.currentTimeMillis())

    suspend fun recordBpm(bpm: Int) {
        val date = DateUtils.todayKey()
        val isAlert = HeartRateAlertEvaluator.isOutOfRange(bpm, _minBpm.value, _maxBpm.value)
        val entry = HeartRateEntry(
            id = "hr-${System.currentTimeMillis()}",
            bpm = bpm,
            timestamp = System.currentTimeMillis(),
            isAlert = isAlert,
        )
        database.todayHeartRateDao().insert(
            TodayHeartRateEntity(entry.id, date, bpm, entry.timestamp, isAlert),
        )
        _lastRecordedBpm.value = bpm
        _currentZone.value = HeartRateZoneCalculator.zoneFor(bpm)
        bleSyncEngine.publishHeartRateState(currentState())
        bleSyncEngine.publishEvent(SyncEvent.HeartRateRecorded(entry))
        if (isAlert) heartRateSensorManager.vibrateAlert()
    }
}
