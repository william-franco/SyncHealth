package br.com.williamfranco.synchealthapp.src.features.home.routes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.williamfranco.synchealthapp.src.features.home.view_models.HomeViewModel
import br.com.williamfranco.synchealthapp.src.features.home.views.HomeView
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeRoute(
    onOpenSettings: () -> Unit,
    onOpenSync: () -> Unit,
) {
    val viewModel: HomeViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.loadDashboard() }

    HomeView(
        isLoading = { uiState.isLoading },
        todaySteps = { uiState.todaySteps },
        stepsGoal = { uiState.stepsGoal },
        hydrationMl = { uiState.hydrationMl },
        hydrationGoal = { uiState.hydrationGoal },
        lastHeartRate = { uiState.lastHeartRate },
        sleepMinutes = { uiState.sleepMinutes },
        sleepGoal = { uiState.sleepGoal },
        workoutActive = { uiState.workoutActive },
        bleConnected = { uiState.bleConnected },
        blePhase = { uiState.blePhase },
        bleStatusMessage = { uiState.bleStatusMessage },
        pendingCount = { uiState.pendingCount },
        error = { uiState.error },
        onRefresh = { viewModel.loadDashboard() },
        onOpenSettings = onOpenSettings,
        onOpenSync = onOpenSync,
    )
}
