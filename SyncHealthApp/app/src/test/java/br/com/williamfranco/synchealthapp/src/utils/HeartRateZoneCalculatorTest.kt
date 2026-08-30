package br.com.williamfranco.synchealthapp.src.utils

import br.com.williamfranco.synchealth.core.models.HeartRateZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HeartRateZoneCalculatorTest {
    @Test
    fun zoneFor_classifiesCorrectly() {
        assertEquals(HeartRateZone.REST, HeartRateZoneCalculator.zoneFor(70))
        assertEquals(HeartRateZone.MODERATE, HeartRateZoneCalculator.zoneFor(100))
        assertEquals(HeartRateZone.INTENSE, HeartRateZoneCalculator.zoneFor(140))
    }

    @Test
    fun alertEvaluator_detectsOutOfRange() {
        assertTrue(HeartRateAlertEvaluator.isOutOfRange(50, 60, 120))
        assertTrue(HeartRateAlertEvaluator.isOutOfRange(130, 60, 120))
        assertFalse(HeartRateAlertEvaluator.isOutOfRange(80, 60, 120))
    }
}
