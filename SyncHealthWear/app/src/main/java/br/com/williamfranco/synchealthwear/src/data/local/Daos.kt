package br.com.williamfranco.synchealthwear.src.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TodayStepsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: TodayStepsEntity)

    @Query("SELECT * FROM today_steps WHERE date = :date LIMIT 1")
    suspend fun get(date: String): TodayStepsEntity?
}

@Dao
interface TodayHydrationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TodayHydrationEntity)

    @Query("SELECT COALESCE(SUM(amountMl), 0) FROM today_hydration WHERE date = :date")
    suspend fun totalForDate(date: String): Int

    @Query("SELECT * FROM today_hydration WHERE date = :date ORDER BY timestamp DESC")
    suspend fun entriesForDate(date: String): List<TodayHydrationEntity>
}

@Dao
interface TodayHeartRateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TodayHeartRateEntity)

    @Query("SELECT * FROM today_heart_rate WHERE date = :date ORDER BY timestamp DESC LIMIT 1")
    suspend fun latestForDate(date: String): TodayHeartRateEntity?

    @Query("SELECT * FROM today_heart_rate WHERE date = :date ORDER BY timestamp DESC")
    suspend fun entriesForDate(date: String): List<TodayHeartRateEntity>
}

@Dao
interface CachedGoalsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CachedGoalsEntity)

    @Query("SELECT * FROM cached_goals WHERE id = 1 LIMIT 1")
    suspend fun get(): CachedGoalsEntity?
}

@Dao
interface TodaySleepDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: TodaySleepEntity)

    @Query("SELECT * FROM today_sleep WHERE date = :date LIMIT 1")
    suspend fun get(date: String): TodaySleepEntity?
}

@Dao
interface PendingEventDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PendingEventEntity)

    @Query("SELECT * FROM pending_events ORDER BY createdAt ASC")
    suspend fun getAll(): List<PendingEventEntity>

    @Query("DELETE FROM pending_events WHERE id = :id")
    suspend fun delete(id: String)
}
