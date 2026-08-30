package br.com.williamfranco.synchealthwear.src.features.hydration.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import br.com.williamfranco.synchealthwear.src.utils.HydrationAmountValidator
import br.com.williamfranco.synchealthwear.src.design.components.CircularProgressIndicator
import br.com.williamfranco.synchealthwear.src.features.hydration.view_models.WearHydrationViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun WearHydrationScreen() {
    val viewModel: WearHydrationViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.load() }

    Column(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        CircularProgressIndicator(
            progress = uiState.progressPercent / 100f,
            label = "${uiState.todayMl}ml\n/ ${uiState.goalMl}ml",
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            HydrationAmountValidator.quickAmounts.forEach { amount ->
                Button(onClick = { viewModel.logWater(amount) }, modifier = Modifier.weight(1f)) {
                    Text("${amount}ml")
                }
            }
        }
    }
}
