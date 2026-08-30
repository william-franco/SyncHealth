package br.com.williamfranco.synchealth.ble.protocol

import br.com.williamfranco.synchealth.core.models.DailyGoals
import br.com.williamfranco.synchealth.core.models.HydrationEntry
import br.com.williamfranco.synchealth.core.sync.SyncEvent
import org.junit.Assert.assertEquals
import org.junit.Test

class BleMessageCodecTest {
    private val codec = BleMessageCodec()

    @Test
    fun encodeDecode_goals() {
        val goals = DailyGoals(stepsTarget = 8000, hydrationTargetMl = 2500)
        val decoded = codec.decodeGoals(codec.encodeGoals(goals))
        assertEquals(goals.stepsTarget, decoded.stepsTarget)
        assertEquals(goals.hydrationTargetMl, decoded.hydrationTargetMl)
    }

    @Test
    fun encodeDecode_event() {
        val event = SyncEvent.HydrationLogged(HydrationEntry("1", 300, 1000L))
        val decoded = codec.decodeEvent(codec.encodeEvent(event))
        assertEquals(event, decoded)
    }
}
