package br.com.williamfranco.synchealthwear.src.features.heart_rate.repositories

import br.com.williamfranco.synchealth.core.models.DailyGoals
import br.com.williamfranco.synchealth.core.models.DayHeartRate
import br.com.williamfranco.synchealth.core.models.HeartRateEntry
import br.com.williamfranco.synchealth.core.models.HeartRateState
import br.com.williamfranco.synchealth.core.models.HeartRateZone
import kotlinx.coroutines.flow.StateFlow

interface HeartRateRepository {
    val currentBpm: StateFlow<Int?>
    val lastRecordedBpm: StateFlow<Int?>
    val minBpm: StateFlow<Int>
    val maxBpm: StateFlow<Int>
    val currentZone: StateFlow<HeartRateZone?>
    suspend fun loadToday()
    suspend fun startMeasurement()
    suspend fun stopMeasurement()
    suspend fun recordPeriodic()
    suspend fun updateAlertRange(minBpm: Int, maxBpm: Int)
    suspend fun getTodayEntries(): List<HeartRateEntry>
    suspend fun getWeeklyHistory(): List<DayHeartRate>
    suspend fun applyRemoteEntry(entry: HeartRateEntry)
    suspend fun applyRemoteGoals(goals: DailyGoals)
    suspend fun currentState(): HeartRateState
}
