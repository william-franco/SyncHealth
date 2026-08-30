package br.com.williamfranco.synchealthapp.src.features.workout.helpers

import br.com.williamfranco.synchealth.core.models.GpsSource
import br.com.williamfranco.synchealth.core.models.WorkoutSession
import br.com.williamfranco.synchealth.core.models.WorkoutType
import org.junit.Assert.assertEquals
import org.junit.Test

class WorkoutMetricsCalculatorTest {
    @Test
    fun mergeDistance_prefersPhoneGps() {
        assertEquals(1200, WorkoutMetricsCalculator.mergeDistance(800, 1200))
    }

    @Test
    fun preferredGpsSource_returnsPhoneWhenAvailable() {
        assertEquals(GpsSource.PHONE, WorkoutMetricsCalculator.preferredGpsSource(true, true))
        assertEquals(GpsSource.WATCH, WorkoutMetricsCalculator.preferredGpsSource(false, true))
    }

    @Test
    fun mergeSession_keepsPhoneGpsSource() {
        val existing = WorkoutSession(
            id = "1",
            type = WorkoutType.RUN,
            startTime = 0,
            endTime = null,
            durationMinutes = 10,
            distanceMeters = 500,
            gpsSource = GpsSource.WATCH,
        )
        val update = existing.copy(distanceMeters = 900, gpsSource = GpsSource.PHONE)
        val merged = WorkoutMetricsCalculator.mergeSession(existing, update)
        assertEquals(GpsSource.PHONE, merged.gpsSource)
        assertEquals(900, merged.distanceMeters)
    }
}
