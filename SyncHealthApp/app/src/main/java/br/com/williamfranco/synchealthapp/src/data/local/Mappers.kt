package br.com.williamfranco.synchealthapp.src.data.local

import br.com.williamfranco.synchealthapp.src.utils.DateUtils
import br.com.williamfranco.synchealth.core.models.DailyGoals
import br.com.williamfranco.synchealth.core.models.DayHydration
import br.com.williamfranco.synchealth.core.models.DayHeartRate
import br.com.williamfranco.synchealth.core.models.DaySteps
import br.com.williamfranco.synchealth.core.models.HeartRateEntry
import br.com.williamfranco.synchealth.core.models.HydrationEntry
import br.com.williamfranco.synchealth.core.models.StepEntry

fun DailyGoalsEntity.toModel() = DailyGoals(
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

fun DailyGoals.toEntity() = DailyGoalsEntity(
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

fun StepEntryEntity.toModel() = StepEntry(id, stepCount, timestamp)
fun HydrationEntryEntity.toModel() = HydrationEntry(id, amountMl, timestamp)
fun HeartRateEntryEntity.toModel() = HeartRateEntry(id, bpm, timestamp, isAlert)

fun dayRange(dateKey: String): Pair<Long, Long> {
    val start = DateUtils.startOfDay(
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).parse(dateKey)?.time
            ?: System.currentTimeMillis(),
    )
    return start to start + 86_400_000L
}

suspend fun buildDaySteps(dao: StepEntryDao, days: List<String>): List<DaySteps> =
    days.map { date ->
        val (start, end) = dayRange(date)
        DaySteps(date, dao.totalBetween(start, end))
    }

suspend fun buildDayHydration(dao: HydrationEntryDao, days: List<String>): List<DayHydration> =
    days.map { date ->
        val (start, end) = dayRange(date)
        DayHydration(date, dao.totalBetween(start, end))
    }

suspend fun buildDayHeartRate(dao: HeartRateEntryDao, days: List<String>): List<DayHeartRate> =
    days.map { date ->
        val (start, end) = dayRange(date)
        val entries = dao.entriesBetween(start, end)
        if (entries.isEmpty()) {
            DayHeartRate(date, 0, 0, 0)
        } else {
            DayHeartRate(
                date = date,
                averageBpm = entries.map { it.bpm }.average().toInt(),
                minBpm = entries.minOf { it.bpm },
                maxBpm = entries.maxOf { it.bpm },
            )
        }
    }
