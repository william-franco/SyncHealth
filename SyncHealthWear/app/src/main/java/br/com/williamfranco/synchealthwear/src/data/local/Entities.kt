package br.com.williamfranco.synchealthwear.src.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "today_steps")
data class TodayStepsEntity(
    @PrimaryKey val date: String,
    val totalSteps: Int,
    val goal: Int,
    val updatedAt: Long,
)

@Entity(tableName = "today_hydration")
data class TodayHydrationEntity(
    @PrimaryKey val id: String,
    val date: String,
    val amountMl: Int,
    val timestamp: Long,
)

@Entity(tableName = "today_heart_rate")
data class TodayHeartRateEntity(
    @PrimaryKey val id: String,
    val date: String,
    val bpm: Int,
    val timestamp: Long,
    val isAlert: Boolean = false,
)

@Entity(tableName = "cached_goals")
data class CachedGoalsEntity(
    @PrimaryKey val id: Int = 1,
    val stepsTarget: Int,
    val hydrationTargetMl: Int,
    val heartRateMinBpm: Int,
    val heartRateMaxBpm: Int,
    val heartRateRecordIntervalMinutes: Int,
    val hydrationReminderIntervalMinutes: Int,
    val sleepTargetMinutes: Int = 480,
    val workoutWeeklySessions: Int = 3,
    val updatedAt: Long,
)

@Entity(tableName = "today_sleep")
data class TodaySleepEntity(
    @PrimaryKey val date: String,
    val totalMinutes: Int,
    val lastSessionId: String?,
    val deepMinutes: Int = 0,
    val lightMinutes: Int = 0,
    val remMinutes: Int = 0,
    val updatedAt: Long,
)

@Entity(tableName = "pending_events")
data class PendingEventEntity(
    @PrimaryKey val id: String,
    val eventJson: String,
    val createdAt: Long,
)
