package br.com.williamfranco.synchealthwear.src.features.sleep.views

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.Text
import br.com.williamfranco.synchealthwear.src.features.sleep.view_models.WearSleepViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun WearSleepScreen() {
    val viewModel: WearSleepViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.load() }

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Sono: ${uiState.todayMinutes}/${uiState.goalMinutes} min")
        if (uiState.trackingManual) {
            Button(onClick = { viewModel.endManual() }) { Text("Acordar") }
        } else {
            Button(onClick = { viewModel.startManual() }) { Text("Iniciar sono") }
        }
    }
}
