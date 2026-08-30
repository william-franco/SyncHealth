package br.com.williamfranco.synchealthapp.src.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class GoalProgressCalculatorTest {
    @Test
    fun progressPercent_returnsCorrectValue() {
        assertEquals(0.5f, GoalProgressCalculator.progressPercent(5000, 10000), 0.01f)
        assertEquals(1f, GoalProgressCalculator.progressPercent(12000, 10000), 0.01f)
    }
}
