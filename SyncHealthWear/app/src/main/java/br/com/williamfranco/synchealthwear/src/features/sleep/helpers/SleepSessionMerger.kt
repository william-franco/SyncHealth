package br.com.williamfranco.synchealthwear.src.features.sleep.helpers

import br.com.williamfranco.synchealth.core.models.SleepSession
import br.com.williamfranco.synchealth.core.models.SleepSource

object SleepSessionMerger {
    fun merge(existing: List<SleepSession>, incoming: SleepSession): List<SleepSession> {
        val filtered = existing.filterNot { overlaps(it, incoming) }.toMutableList()
        filtered.add(incoming)
        return filtered.sortedByDescending { it.endTime ?: it.startTime }
    }

    fun totalMinutes(sessions: List<SleepSession>): Int =
        sessions.sumOf { it.totalMinutes }

    private fun overlaps(a: SleepSession, b: SleepSession): Boolean {
        val aEnd = a.endTime ?: a.startTime
        val bEnd = b.endTime ?: b.startTime
        return a.startTime <= bEnd && b.startTime <= aEnd
    }

    fun buildManualSession(startTime: Long, endTime: Long): SleepSession {
        val minutes = ((endTime - startTime) / 60_000L).toInt().coerceAtLeast(1)
        return SleepSession(
            id = "sleep-$endTime",
            startTime = startTime,
            endTime = endTime,
            totalMinutes = minutes,
            source = SleepSource.MANUAL,
            timestamp = endTime,
        )
    }
}
