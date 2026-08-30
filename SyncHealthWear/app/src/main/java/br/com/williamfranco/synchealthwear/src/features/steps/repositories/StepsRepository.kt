package br.com.williamfranco.synchealthwear.src.features.steps.repositories

import br.com.williamfranco.synchealth.core.models.DailyGoals
import br.com.williamfranco.synchealth.core.models.DaySteps
import br.com.williamfranco.synchealth.core.models.StepEntry
import br.com.williamfranco.synchealth.core.models.StepsState
import kotlinx.coroutines.flow.StateFlow

interface StepsRepository {
    val todaySteps: StateFlow<Int>
    val stepsGoal: StateFlow<Int>
    suspend fun loadToday()
    suspend fun addSteps(count: Int)
    suspend fun updateGoal(target: Int)
    suspend fun getWeeklyHistory(): List<DaySteps>
    suspend fun getMonthlyHistory(): List<DaySteps>
    suspend fun applyRemoteEntry(entry: StepEntry)
    suspend fun applyRemoteGoals(goals: DailyGoals)
    suspend fun currentState(): StepsState
}
