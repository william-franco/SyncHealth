package br.com.williamfranco.synchealth.core.models

import kotlinx.serialization.Serializable

@Serializable
data class StepEntry(
    val id: String,
    val stepCount: Int,
    val timestamp: Long,
)

@Serializable
data class HydrationEntry(
    val id: String,
    val amountMl: Int,
    val timestamp: Long,
)

@Serializable
data class HeartRateEntry(
    val id: String,
    val bpm: Int,
    val timestamp: Long,
    val isAlert: Boolean = false,
)

@Serializable
enum class WorkoutType {
    RUN,
    WALK,
    CYCLING,
}

@Serializable
enum class SleepSource {
    AUTO,
    MANUAL,
}

@Serializable
enum class GpsSource {
    WATCH,
    PHONE,
    NONE,
}

@Serializable
data class DailyGoals(
    val stepsTarget: Int = 10_000,
    val hydrationTargetMl: Int = 2_000,
    val heartRateMinBpm: Int = 60,
    val heartRateMaxBpm: Int = 120,
    val heartRateRecordIntervalMinutes: Int = 15,
    val hydrationReminderIntervalMinutes: Int = 120,
    val sleepTargetMinutes: Int = 480,
    val workoutWeeklySessions: Int = 3,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Serializable
data class DailyProgress(
    val steps: Int = 0,
    val hydrationMl: Int = 0,
    val lastHeartRateBpm: Int? = null,
    val date: String,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Serializable
data class StepsState(
    val goal: Int,
    val totalSteps: Int,
    val updatedAt: Long,
)

@Serializable
data class HydrationState(
    val goalMl: Int,
    val totalMl: Int,
    val updatedAt: Long,
)

@Serializable
data class HeartRateState(
    val lastBpm: Int?,
    val minBpm: Int,
    val maxBpm: Int,
    val updatedAt: Long,
)

@Serializable
data class DaySteps(
    val date: String,
    val steps: Int,
)

@Serializable
data class DayHydration(
    val date: String,
    val totalMl: Int,
)

@Serializable
data class DayHeartRate(
    val date: String,
    val averageBpm: Int,
    val minBpm: Int,
    val maxBpm: Int,
)

@Serializable
enum class HeartRateZone {
    REST,
    MODERATE,
    INTENSE,
}

@Serializable
data class SyncAck(
    val eventId: String,
    val processedAt: Long = System.currentTimeMillis(),
)

@Serializable
data class SleepSession(
    val id: String,
    val startTime: Long,
    val endTime: Long?,
    val totalMinutes: Int,
    val deepMinutes: Int = 0,
    val lightMinutes: Int = 0,
    val remMinutes: Int = 0,
    val source: SleepSource = SleepSource.MANUAL,
    val timestamp: Long = System.currentTimeMillis(),
)

@Serializable
data class SleepState(
    val goalMinutes: Int,
    val totalMinutesToday: Int,
    val lastSession: SleepSession?,
    val updatedAt: Long,
)

@Serializable
data class WorkoutSession(
    val id: String,
    val type: WorkoutType,
    val startTime: Long,
    val endTime: Long?,
    val durationMinutes: Int,
    val distanceMeters: Int? = null,
    val avgHeartRateBpm: Int? = null,
    val calories: Int? = null,
    val gpsSource: GpsSource = GpsSource.NONE,
    val timestamp: Long = System.currentTimeMillis(),
)

@Serializable
data class ActiveWorkoutState(
    val sessionId: String,
    val type: WorkoutType,
    val elapsedSeconds: Int,
    val currentBpm: Int? = null,
    val distanceMeters: Int? = null,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Serializable
data class DaySleep(
    val date: String,
    val totalMinutes: Int,
)

@Serializable
data class DayWorkout(
    val date: String,
    val sessionCount: Int,
    val totalMinutes: Int,
)
