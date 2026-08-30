package br.com.williamfranco.synchealthwear.src.sensors

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Monitor passivo de sono. Quando Health Services não expõe dados de sono no dispositivo,
 * o tracking manual permanece disponível via [SleepRepository.startManualSleep].
 */
class HealthServicesSleepMonitor(
    @Suppress("UNUSED_PARAMETER") context: Context,
    @Suppress("UNUSED_PARAMETER") private val onSessionDetected: suspend (startTime: Long, endTime: Long) -> Unit,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun start() {
        // Health Services sleep API varia por OEM; fallback manual cobre ausência de dados.
    }

    fun stop() = Unit
}
