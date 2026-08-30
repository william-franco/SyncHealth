package br.com.williamfranco.synchealthapp.src.features.home.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.williamfranco.synchealth.core.ble.BleConnectionPhase
import br.com.williamfranco.synchealthapp.src.design.components.DailyProgressCard
import br.com.williamfranco.synchealthapp.src.design.components.ErrorState
import br.com.williamfranco.synchealthapp.src.design.components.LoadingState

@Composable
fun HomeView(
    isLoading: () -> Boolean,
    todaySteps: () -> Int,
    stepsGoal: () -> Int,
    hydrationMl: () -> Int,
    hydrationGoal: () -> Int,
    lastHeartRate: () -> Int?,
    sleepMinutes: () -> Int,
    sleepGoal: () -> Int,
    workoutActive: () -> Boolean,
    bleConnected: () -> Boolean,
    blePhase: () -> BleConnectionPhase,
    bleStatusMessage: () -> String,
    pendingCount: () -> Int,
    error: () -> String?,
    onRefresh: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSync: () -> Unit,
) {
    when {
        isLoading() -> LoadingState()
        error() != null -> ErrorState(error().orEmpty())
        else -> Column(
            modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("SyncHealth Dashboard")
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("BLE: ${bleStatusMessage()}")
                    if (pendingCount() > 0) Text("${pendingCount()} mensagens pendentes")
                    if (blePhase() == BleConnectionPhase.Failed || !bleConnected()) {
                        Button(onClick = onOpenSync) { Text("Ver sync / reconectar") }
                    }
                }
            }
            DailyProgressCard("Passos", todaySteps(), stepsGoal(), "passos")
            DailyProgressCard("Hidratação", hydrationMl(), hydrationGoal(), "ml")
            DailyProgressCard("Sono", sleepMinutes(), sleepGoal(), "min")
            Text("Último BPM: ${lastHeartRate()?.toString() ?: "--"}")
            Text(if (workoutActive()) "Treino ativo no relógio" else "Nenhum treino ativo")
            Button(onClick = onRefresh) { Text("Atualizar") }
            Button(onClick = onOpenSettings) { Text("Configurações") }
        }
    }
}
