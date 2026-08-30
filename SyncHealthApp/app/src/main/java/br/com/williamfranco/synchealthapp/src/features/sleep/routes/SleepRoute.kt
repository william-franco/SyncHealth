package br.com.williamfranco.synchealthapp.src.features.sleep.routes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.williamfranco.synchealthapp.src.features.sleep.view_models.SleepViewModel
import br.com.williamfranco.synchealthapp.src.features.sleep.views.SleepView
import org.koin.androidx.compose.koinViewModel

@Composable
fun SleepRoute() {
    val viewModel: SleepViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.loadSleep() }

    SleepView(
        isLoading = { uiState.isLoading },
        todayMinutes = { uiState.todayMinutes },
        goalMinutes = { uiState.goalMinutes },
        lastSession = { uiState.lastSession },
        weeklyData = { uiState.weeklyData },
        error = { uiState.error },
        onRefresh = { viewModel.loadSleep() },
    )
}
