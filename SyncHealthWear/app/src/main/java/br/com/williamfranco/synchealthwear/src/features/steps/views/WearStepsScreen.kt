package br.com.williamfranco.synchealthwear.src.features.steps.views

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.material3.Text
import br.com.williamfranco.synchealthwear.src.design.components.CircularProgressIndicator
import br.com.williamfranco.synchealthwear.src.features.steps.view_models.WearStepsViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun WearStepsScreen() {
    val viewModel: WearStepsViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.load() }

    Column(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(
            progress = uiState.progressPercent / 100f,
            label = "${uiState.todaySteps}\n/ ${uiState.goal}",
        )
        Text("Passos")
    }
}
