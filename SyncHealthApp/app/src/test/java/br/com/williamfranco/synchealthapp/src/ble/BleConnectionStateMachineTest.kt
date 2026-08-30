package br.com.williamfranco.synchealthapp.src.ble

import br.com.williamfranco.synchealth.core.ble.BleConnectionPhase
import br.com.williamfranco.synchealth.core.ble.BleError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BleConnectionStateMachineTest {
    @Test
    fun connectedAndSyncing_areConnected() {
        val machine = BleConnectionStateMachine()
        machine.onScanning()
        machine.onConnecting()
        machine.onConnected()
        assertTrue(machine.status.value.isConnected)
        machine.onSyncing(3)
        assertEquals(BleConnectionPhase.Syncing, machine.status.value.phase)
        assertEquals(3, machine.status.value.pendingCount)
        assertTrue(machine.status.value.isConnected)
    }

    @Test
    fun failed_setsErrorAndDisconnects() {
        val machine = BleConnectionStateMachine()
        machine.onConnected()
        machine.onFailed(BleError.WriteTimeout)
        assertEquals(BleConnectionPhase.Failed, machine.status.value.phase)
        assertFalse(machine.status.value.isConnected)
    }
}
