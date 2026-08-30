package br.com.williamfranco.synchealthapp.src.features.heart_rate.routes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.williamfranco.synchealthapp.src.features.heart_rate.view_models.HeartRateViewModel
import br.com.williamfranco.synchealthapp.src.features.heart_rate.views.HeartRateView
import org.koin.androidx.compose.koinViewModel

@Composable
fun HeartRateRoute() {
    val viewModel: HeartRateViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.loadHeartRate() }

    HeartRateView(
        isLoading = { uiState.isLoading },
        lastBpm = { uiState.lastBpm },
        zone = { uiState.zone },
        minBpm = { uiState.minBpm },
        maxBpm = { uiState.maxBpm },
        todayEntries = { uiState.todayEntries },
        weeklyData = { uiState.weeklyData },
        error = { uiState.error },
        onRefresh = { viewModel.loadHeartRate() },
        onUpdateAlertRange = { min, max -> viewModel.updateAlertRange(min, max) },
    )
}
