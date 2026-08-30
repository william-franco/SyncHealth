package br.com.williamfranco.synchealthwear.src.features.workout.views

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
import br.com.williamfranco.synchealth.core.models.WorkoutType
import br.com.williamfranco.synchealthwear.src.features.workout.view_models.WearWorkoutViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun WearWorkoutScreen() {
    val viewModel: WearWorkoutViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.observeActive() }

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (uiState.active) {
            Text("${uiState.type?.name}: ${uiState.elapsedSeconds / 60} min")
            uiState.distanceMeters?.let { Text("${it}m") }
            uiState.currentBpm?.let { Text("$it BPM") }
            Button(onClick = { viewModel.stop() }) { Text("Encerrar") }
        } else {
            Text("Escolha o treino")
            Button(onClick = { viewModel.start(WorkoutType.RUN) }) { Text("Corrida") }
            Button(onClick = { viewModel.start(WorkoutType.WALK) }) { Text("Caminhada") }
            Button(onClick = { viewModel.start(WorkoutType.CYCLING) }) { Text("Bike") }
        }
    }
}
