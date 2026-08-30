package br.com.williamfranco.synchealthapp.src.features.sync.view_models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.williamfranco.synchealthapp.src.ble.BleSyncEngine
import br.com.williamfranco.synchealth.core.ble.BleConnectionPhase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SyncUiState(
    val connected: Boolean = false,
    val phase: BleConnectionPhase = BleConnectionPhase.Disconnected,
    val statusMessage: String = "Desconectado",
    val pendingCount: Int = 0,
    val lastError: String? = null,
    val lastConnectedAt: Long? = null,
)

interface SyncViewModel {
    val uiState: StateFlow<SyncUiState>
    fun observeConnection()
    fun reconcile()
    fun retryConnection()
}

class SyncViewModelImpl(
    private val bleSyncEngine: BleSyncEngine,
) : ViewModel(), SyncViewModel {
    private val _uiState = MutableStateFlow(SyncUiState())
    override val uiState: StateFlow<SyncUiState> = _uiState.asStateFlow()

    override fun observeConnection() {
        viewModelScope.launch {
            bleSyncEngine.connectionStatus.collect { status ->
                _uiState.value = SyncUiState(
                    connected = status.isConnected,
                    phase = status.phase,
                    statusMessage = messageFor(status.phase),
                    pendingCount = status.pendingCount,
                    lastError = status.lastError?.toString(),
                    lastConnectedAt = status.lastConnectedAt,
                )
            }
        }
    }

    override fun reconcile() {
        viewModelScope.launch {
            bleSyncEngine.reconcileOnReconnect()
        }
    }

    override fun retryConnection() {
        bleSyncEngine.retryConnection()
    }

    private fun messageFor(phase: BleConnectionPhase): String = when (phase) {
        BleConnectionPhase.Disconnected -> "Desconectado"
        BleConnectionPhase.Scanning -> "Buscando relógio..."
        BleConnectionPhase.Connecting -> "Conectando..."
        BleConnectionPhase.Connected -> "Relógio conectado"
        BleConnectionPhase.Syncing -> "Sincronizando..."
        BleConnectionPhase.Failed -> "Falha na conexão — toque para tentar"
    }
}
