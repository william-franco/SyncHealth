package br.com.williamfranco.synchealthapp.src.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StepEntryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: StepEntryEntity)

    @Query("SELECT COALESCE(SUM(stepCount), 0) FROM step_entries WHERE timestamp >= :start AND timestamp < :end")
    suspend fun totalBetween(start: Long, end: Long): Int

    @Query("SELECT * FROM step_entries WHERE timestamp >= :start AND timestamp < :end ORDER BY timestamp DESC")
    suspend fun entriesBetween(start: Long, end: Long): List<StepEntryEntity>

    @Query("SELECT COALESCE(SUM(stepCount), 0) FROM step_entries WHERE timestamp >= :dayStart AND timestamp < :dayEnd")
    suspend fun totalForDay(dayStart: Long, dayEnd: Long): Int
}

@Dao
interface HydrationEntryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: HydrationEntryEntity)

    @Query("DELETE FROM hydration_entries WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COALESCE(SUM(amountMl), 0) FROM hydration_entries WHERE timestamp >= :start AND timestamp < :end")
    suspend fun totalBetween(start: Long, end: Long): Int

    @Query("SELECT * FROM hydration_entries WHERE timestamp >= :start AND timestamp < :end ORDER BY timestamp DESC")
    suspend fun entriesBetween(start: Long, end: Long): List<HydrationEntryEntity>
}

@Dao
interface HeartRateEntryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: HeartRateEntryEntity)

    @Query("SELECT * FROM heart_rate_entries WHERE timestamp >= :start AND timestamp < :end ORDER BY timestamp ASC")
    suspend fun entriesBetween(start: Long, end: Long): List<HeartRateEntryEntity>

    @Query("SELECT * FROM heart_rate_entries WHERE timestamp >= :start AND timestamp < :end ORDER BY timestamp DESC LIMIT 1")
    suspend fun latestBetween(start: Long, end: Long): HeartRateEntryEntity?
}

@Dao
interface DailyGoalsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(goals: DailyGoalsEntity)

    @Query("SELECT * FROM daily_goals WHERE id = 1 LIMIT 1")
    suspend fun get(): DailyGoalsEntity?

    @Query("SELECT * FROM daily_goals WHERE id = 1 LIMIT 1")
    fun observe(): Flow<DailyGoalsEntity?>
}

@Dao
interface SleepSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: SleepSessionEntity)

    @Query("SELECT * FROM sleep_sessions ORDER BY timestamp DESC")
    suspend fun getAll(): List<SleepSessionEntity>

    @Query("SELECT COALESCE(SUM(totalMinutes), 0) FROM sleep_sessions WHERE timestamp >= :start AND timestamp < :end")
    suspend fun totalMinutesBetween(start: Long, end: Long): Int
}

@Dao
interface WorkoutSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: WorkoutSessionEntity)

    @Query("SELECT * FROM workout_sessions ORDER BY timestamp DESC")
    suspend fun getAll(): List<WorkoutSessionEntity>

    @Query("SELECT COUNT(*) FROM workout_sessions WHERE timestamp >= :start AND timestamp < :end")
    suspend fun countBetween(start: Long, end: Long): Int
}

@Dao
interface PendingSyncDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PendingSyncEntity)

    @Query("SELECT * FROM pending_sync ORDER BY createdAt ASC")
    suspend fun getAll(): List<PendingSyncEntity>

    @Query("DELETE FROM pending_sync WHERE id = :id")
    suspend fun delete(id: String)
}
