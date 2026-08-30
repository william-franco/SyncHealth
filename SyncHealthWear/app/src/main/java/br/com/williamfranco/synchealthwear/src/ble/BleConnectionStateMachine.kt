package br.com.williamfranco.synchealthwear.src.ble

import br.com.williamfranco.synchealth.core.ble.BleConnectionPhase
import br.com.williamfranco.synchealth.core.ble.BleConnectionStatus
import br.com.williamfranco.synchealth.core.ble.BleError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted

class BleConnectionStateMachine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _status = MutableStateFlow(BleConnectionStatus())
    val status: StateFlow<BleConnectionStatus> = _status.asStateFlow()

    val isConnected: StateFlow<Boolean> = _status
        .map { it.isConnected }
        .stateIn(scope, SharingStarted.Eagerly, false)

    fun onScanning() = update(phase = BleConnectionPhase.Scanning, clearError = true)

    fun onConnecting() = update(phase = BleConnectionPhase.Connecting)

    fun onConnected() = update(
        phase = BleConnectionPhase.Connected,
        lastConnectedAt = System.currentTimeMillis(),
        clearError = true,
    )

    fun onSyncing(pendingCount: Int) = update(
        phase = BleConnectionPhase.Syncing,
        pendingCount = pendingCount,
    )

    fun onDisconnected() = update(phase = BleConnectionPhase.Disconnected)

    fun onFailed(error: BleError) = update(phase = BleConnectionPhase.Failed, error = error)

    fun updatePendingCount(count: Int) {
        _status.value = _status.value.copy(pendingCount = count)
    }

    private fun update(
        phase: BleConnectionPhase,
        error: BleError? = null,
        pendingCount: Int? = null,
        lastConnectedAt: Long? = null,
        clearError: Boolean = false,
    ) {
        val current = _status.value
        _status.value = current.copy(
            phase = phase,
            lastError = if (clearError) null else error ?: current.lastError,
            pendingCount = pendingCount ?: current.pendingCount,
            lastConnectedAt = lastConnectedAt ?: current.lastConnectedAt,
        )
    }
}
