package br.com.williamfranco.synchealthwear.src.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {
    private val dayFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun todayKey(timestamp: Long = System.currentTimeMillis()): String =
        dayFormat.format(Date(timestamp))

    fun startOfDay(timestamp: Long): Long {
        val date = dayFormat.parse(dayFormat.format(Date(timestamp))) ?: Date(timestamp)
        return date.time
    }

    fun daysAgo(count: Int, fromTimestamp: Long = System.currentTimeMillis()): List<String> {
        val calendar = java.util.Calendar.getInstance()
        calendar.timeInMillis = fromTimestamp
        return (count - 1 downTo 0).map { offset ->
            calendar.timeInMillis = fromTimestamp
            calendar.add(java.util.Calendar.DAY_OF_YEAR, -offset)
            dayFormat.format(calendar.time)
        }
    }
}

object GoalProgressCalculator {
    fun progressPercent(current: Int, target: Int): Float {
        if (target <= 0) return 0f
        return (current.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    }

    fun progressPercentInt(current: Int, target: Int): Int =
        (progressPercent(current, target) * 100).toInt()
}
