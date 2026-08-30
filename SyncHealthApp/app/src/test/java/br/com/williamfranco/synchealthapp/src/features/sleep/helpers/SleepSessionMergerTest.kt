package br.com.williamfranco.synchealthapp.src.features.sleep.helpers

import br.com.williamfranco.synchealth.core.models.SleepSession
import br.com.williamfranco.synchealth.core.models.SleepSource
import org.junit.Assert.assertEquals
import org.junit.Test

class SleepSessionMergerTest {
    @Test
    fun merge_replacesOverlappingSession() {
        val existing = SleepSession(
            id = "a",
            startTime = 1_000L,
            endTime = 5_000L,
            totalMinutes = 60,
            source = SleepSource.MANUAL,
            timestamp = 5_000L,
        )
        val incoming = SleepSession(
            id = "b",
            startTime = 2_000L,
            endTime = 6_000L,
            totalMinutes = 65,
            source = SleepSource.AUTO,
            timestamp = 6_000L,
        )
        val merged = SleepSessionMerger.merge(listOf(existing), incoming)
        assertEquals(1, merged.size)
        assertEquals("b", merged.first().id)
    }

    @Test
    fun buildManualSession_calculatesMinutes() {
        val session = SleepSessionMerger.buildManualSession(0L, 3_600_000L)
        assertEquals(60, session.totalMinutes)
        assertEquals(SleepSource.MANUAL, session.source)
    }
}
