package br.com.williamfranco.synchealthapp.src.features.heart_rate.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.williamfranco.synchealthapp.src.utils.HeartRateZoneCalculator
import br.com.williamfranco.synchealth.core.models.DayHeartRate
import br.com.williamfranco.synchealth.core.models.HeartRateEntry
import br.com.williamfranco.synchealth.core.models.HeartRateZone
import br.com.williamfranco.synchealthapp.src.design.components.ErrorState
import br.com.williamfranco.synchealthapp.src.design.components.LoadingState
import br.com.williamfranco.synchealthapp.src.design.components.ProgressChart

@Composable
fun HeartRateView(
    isLoading: () -> Boolean,
    lastBpm: () -> Int?,
    zone: () -> HeartRateZone?,
    minBpm: () -> Int,
    maxBpm: () -> Int,
    todayEntries: () -> List<HeartRateEntry>,
    weeklyData: () -> List<DayHeartRate>,
    error: () -> String?,
    onRefresh: () -> Unit,
    onUpdateAlertRange: (Int, Int) -> Unit,
) {
    val minInput = remember { mutableStateOf(minBpm().toString()) }
    val maxInput = remember { mutableStateOf(maxBpm().toString()) }

    when {
        isLoading() -> LoadingState()
        error() != null -> ErrorState(error().orEmpty())
        else -> Column(
            modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("BPM: ${lastBpm()?.toString() ?: "--"}")
            Text("Zona: ${zone()?.let { HeartRateZoneCalculator.zoneLabel(it) } ?: "--"}")
            ProgressChart("Variação semanal (média)", weeklyData().map { it.averageBpm })
            todayEntries().takeLast(10).forEach { entry ->
                Text("${entry.bpm} bpm ${if (entry.isAlert) "⚠" else ""}")
            }
            OutlinedTextField(value = minInput.value, onValueChange = { minInput.value = it }, label = { Text("BPM mínimo") })
            OutlinedTextField(value = maxInput.value, onValueChange = { maxInput.value = it }, label = { Text("BPM máximo") })
            Button(onClick = {
                val min = minInput.value.toIntOrNull()
                val max = maxInput.value.toIntOrNull()
                if (min != null && max != null) onUpdateAlertRange(min, max)
            }) { Text("Salvar alertas") }
            Button(onClick = onRefresh) { Text("Atualizar") }
        }
    }
}
