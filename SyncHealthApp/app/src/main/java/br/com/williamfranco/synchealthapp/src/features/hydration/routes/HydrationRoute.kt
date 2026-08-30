package br.com.williamfranco.synchealthapp.src.features.hydration.routes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.williamfranco.synchealthapp.src.features.hydration.view_models.HydrationViewModel
import br.com.williamfranco.synchealthapp.src.features.hydration.views.HydrationView
import org.koin.androidx.compose.koinViewModel

@Composable
fun HydrationRoute() {
    val viewModel: HydrationViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.loadHydration() }

    HydrationView(
        isLoading = { uiState.isLoading },
        todayTotalMl = { uiState.todayTotalMl },
        goalMl = { uiState.goalMl },
        entries = { uiState.entries },
        weeklyData = { uiState.weeklyData },
        error = { uiState.error },
        onRefresh = { viewModel.loadHydration() },
        onLogWater = { viewModel.logWater(it) },
        onUpdateGoal = { viewModel.updateGoal(it) },
        onDeleteEntry = { viewModel.deleteEntry(it) },
    )
}
