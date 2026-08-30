package br.com.williamfranco.synchealthwear.src.features.heart_rate.views

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.Text
import br.com.williamfranco.synchealthwear.src.design.components.BpmDisplay
import br.com.williamfranco.synchealthwear.src.features.heart_rate.view_models.WearHeartRateViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun WearHeartRateScreen() {
    val viewModel: WearHeartRateViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.load()
        viewModel.startMeasurement()
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BpmDisplay(uiState.currentBpm, uiState.zoneLabel)
        Button(onClick = { viewModel.measureNow() }) { Text("Medir agora") }
        Button(onClick = { viewModel.stopMeasurement() }) { Text("Parar") }
    }
}
