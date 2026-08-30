package br.com.williamfranco.synchealthwear.src.features.hydration.repositories

import br.com.williamfranco.synchealth.core.models.DailyGoals
import br.com.williamfranco.synchealth.core.models.DayHydration
import br.com.williamfranco.synchealth.core.models.HydrationEntry
import br.com.williamfranco.synchealth.core.models.HydrationState
import kotlinx.coroutines.flow.StateFlow

interface HydrationRepository {
    val todayTotalMl: StateFlow<Int>
    val hydrationGoal: StateFlow<Int>
    val todayEntries: StateFlow<List<HydrationEntry>>
    suspend fun loadToday()
    suspend fun logWater(amountMl: Int)
    suspend fun updateGoal(targetMl: Int)
    suspend fun deleteEntry(id: String)
    suspend fun getWeeklyHistory(): List<DayHydration>
    suspend fun applyRemoteEntry(entry: HydrationEntry)
    suspend fun applyRemoteGoals(goals: DailyGoals)
    suspend fun currentState(): HydrationState
}
