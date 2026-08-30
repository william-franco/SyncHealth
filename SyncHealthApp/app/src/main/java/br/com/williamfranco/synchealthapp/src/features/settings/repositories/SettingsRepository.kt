package br.com.williamfranco.synchealthapp.src.features.settings.repositories

import br.com.williamfranco.synchealthapp.src.ble.BleSyncEngine
import br.com.williamfranco.synchealth.core.models.DailyGoals
import br.com.williamfranco.synchealthapp.src.data.local.SyncHealthDatabase
import br.com.williamfranco.synchealthapp.src.data.local.toEntity
import br.com.williamfranco.synchealthapp.src.data.local.toModel

interface SettingsRepository {
    suspend fun getGoals(): DailyGoals
    suspend fun saveGoals(goals: DailyGoals)
}

class SettingsRepositoryImpl(
    private val database: SyncHealthDatabase,
    private val bleSyncEngine: BleSyncEngine,
) : SettingsRepository {
    override suspend fun getGoals(): DailyGoals =
        database.dailyGoalsDao().get()?.toModel() ?: DailyGoals()

    override suspend fun saveGoals(goals: DailyGoals) {
        val updated = goals.copy(updatedAt = System.currentTimeMillis())
        database.dailyGoalsDao().upsert(updated.toEntity())
        bleSyncEngine.publishGoals(updated)
    }
}
