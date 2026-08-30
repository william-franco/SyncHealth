package br.com.williamfranco.synchealthwear.src.data.local

import br.com.williamfranco.synchealth.core.models.DailyGoals
import br.com.williamfranco.synchealth.core.models.HeartRateEntry
import br.com.williamfranco.synchealth.core.models.HydrationEntry

fun CachedGoalsEntity.toModel() = DailyGoals(
    stepsTarget = stepsTarget,
    hydrationTargetMl = hydrationTargetMl,
    heartRateMinBpm = heartRateMinBpm,
    heartRateMaxBpm = heartRateMaxBpm,
    heartRateRecordIntervalMinutes = heartRateRecordIntervalMinutes,
    hydrationReminderIntervalMinutes = hydrationReminderIntervalMinutes,
    sleepTargetMinutes = sleepTargetMinutes,
    workoutWeeklySessions = workoutWeeklySessions,
    updatedAt = updatedAt,
)

fun DailyGoals.toCachedEntity() = CachedGoalsEntity(
    stepsTarget = stepsTarget,
    hydrationTargetMl = hydrationTargetMl,
    heartRateMinBpm = heartRateMinBpm,
    heartRateMaxBpm = heartRateMaxBpm,
    heartRateRecordIntervalMinutes = heartRateRecordIntervalMinutes,
    hydrationReminderIntervalMinutes = hydrationReminderIntervalMinutes,
    sleepTargetMinutes = sleepTargetMinutes,
    workoutWeeklySessions = workoutWeeklySessions,
    updatedAt = updatedAt,
)

fun TodayHydrationEntity.toModel() = HydrationEntry(id, amountMl, timestamp)
fun TodayHeartRateEntity.toModel() = HeartRateEntry(id, bpm, timestamp, isAlert)
