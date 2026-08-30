package br.com.williamfranco.synchealth.core.ble

import kotlinx.serialization.Serializable

enum class BleConnectionPhase {
    Disconnected,
    Scanning,
    Connecting,
    Connected,
    Syncing,
    Failed,
}

@Serializable
sealed class BleError {
    @Serializable
    data object ScanTimeout : BleError()

    @Serializable
    data class GattError(val status: Int) : BleError()

    @Serializable
    data object WriteTimeout : BleError()

    @Serializable
    data class AdvertisingFailed(val errorCode: Int) : BleError()

    @Serializable
    data object MaxRetriesExceeded : BleError()
}

data class BleConnectionStatus(
    val phase: BleConnectionPhase = BleConnectionPhase.Disconnected,
    val lastError: BleError? = null,
    val pendingCount: Int = 0,
    val lastConnectedAt: Long? = null,
) {
    val isConnected: Boolean
        get() = phase == BleConnectionPhase.Connected || phase == BleConnectionPhase.Syncing
}
