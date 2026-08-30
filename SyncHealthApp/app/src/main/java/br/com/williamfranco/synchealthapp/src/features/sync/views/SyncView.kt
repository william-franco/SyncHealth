package br.com.williamfranco.synchealthapp.src.features.sync.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.williamfranco.synchealth.core.ble.BleConnectionPhase

@Composable
fun SyncView(
    phase: () -> BleConnectionPhase,
    statusMessage: () -> String,
    pendingCount: () -> Int,
    lastError: () -> String?,
    lastConnectedAt: () -> Long?,
    onRetry: () -> Unit,
    onReconcile: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Sincronização BLE")
        Text("Status: ${phase().name}")
        Text(statusMessage())
        Text("Pendentes: ${pendingCount()}")
        lastError()?.let { Text("Erro: $it") }
        lastConnectedAt()?.let { Text("Última conexão: $it") }
        Button(onClick = onRetry) { Text("Tentar reconectar") }
        Button(onClick = onReconcile) { Text("Sincronizar agora") }
        Button(onClick = onBack) { Text("Voltar") }
    }
}
