package br.com.williamfranco.synchealthapp.src.features.steps.routes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.williamfranco.synchealthapp.src.features.steps.view_models.StepsViewModel
import br.com.williamfranco.synchealthapp.src.features.steps.views.StepsView
import org.koin.androidx.compose.koinViewModel

@Composable
fun StepsRoute() {
    val viewModel: StepsViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.loadSteps() }

    StepsView(
        isLoading = { uiState.isLoading },
        todaySteps = { uiState.todaySteps },
        goal = { uiState.goal },
        weeklyData = { uiState.weeklyData },
        monthlyData = { uiState.monthlyData },
        error = { uiState.error },
        onRefresh = { viewModel.loadSteps() },
        onUpdateGoal = { viewModel.updateGoal(it) },
    )
}
