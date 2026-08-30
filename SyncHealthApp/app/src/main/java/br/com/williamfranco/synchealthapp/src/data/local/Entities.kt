package br.com.williamfranco.synchealthapp.src.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "step_entries")
data class StepEntryEntity(
    @PrimaryKey val id: String,
    val stepCount: Int,
    val timestamp: Long,
    val synced: Boolean = false,
)

@Entity(tableName = "hydration_entries")
data class HydrationEntryEntity(
    @PrimaryKey val id: String,
    val amountMl: Int,
    val timestamp: Long,
    val synced: Boolean = false,
)

@Entity(tableName = "heart_rate_entries")
data class HeartRateEntryEntity(
    @PrimaryKey val id: String,
    val bpm: Int,
    val timestamp: Long,
    val isAlert: Boolean = false,
    val synced: Boolean = false,
)

@Entity(tableName = "daily_goals")
data class DailyGoalsEntity(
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

@Entity(tableName = "sleep_sessions")
data class SleepSessionEntity(
    @PrimaryKey val id: String,
    val startTime: Long,
    val endTime: Long?,
    val totalMinutes: Int,
    val deepMinutes: Int,
    val lightMinutes: Int,
    val remMinutes: Int,
    val source: String,
    val timestamp: Long,
    val synced: Boolean = false,
)

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey val id: String,
    val type: String,
    val startTime: Long,
    val endTime: Long?,
    val durationMinutes: Int,
    val distanceMeters: Int?,
    val avgHeartRateBpm: Int?,
    val calories: Int?,
    val gpsSource: String,
    val timestamp: Long,
    val synced: Boolean = false,
)

@Entity(tableName = "pending_sync")
data class PendingSyncEntity(
    @PrimaryKey val id: String,
    val eventJson: String,
    val createdAt: Long,
    val retryCount: Int = 0,
)
