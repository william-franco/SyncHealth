package br.com.williamfranco.synchealthwear.src.features.sleep.repositories

import br.com.williamfranco.synchealth.core.models.DailyGoals
import br.com.williamfranco.synchealth.core.models.DaySleep
import br.com.williamfranco.synchealth.core.models.SleepSession
import br.com.williamfranco.synchealth.core.models.SleepState
import kotlinx.coroutines.flow.StateFlow

interface SleepRepository {
    val todayMinutes: StateFlow<Int>
    val sleepGoal: StateFlow<Int>
    val lastSession: StateFlow<SleepSession?>
    suspend fun loadToday()
    suspend fun startManualSleep()
    suspend fun endManualSleep()
    suspend fun recordSession(session: SleepSession, fromRemote: Boolean = false)
    suspend fun getWeeklyHistory(): List<DaySleep>
    suspend fun applyRemoteSession(session: SleepSession)
    suspend fun applyRemoteGoals(goals: DailyGoals)
    suspend fun currentState(): SleepState
}
