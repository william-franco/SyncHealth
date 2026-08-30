package br.com.williamfranco.synchealthapp.src.features.workout.routes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.williamfranco.synchealthapp.src.features.workout.view_models.WorkoutViewModel
import br.com.williamfranco.synchealthapp.src.features.workout.views.WorkoutView
import org.koin.androidx.compose.koinViewModel

@Composable
fun WorkoutRoute() {
    val viewModel: WorkoutViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.loadWorkouts() }

    WorkoutView(
        isLoading = { uiState.isLoading },
        activeWorkout = { uiState.activeWorkout },
        lastCompleted = { uiState.lastCompleted },
        weeklyData = { uiState.weeklyData },
        sessions = { uiState.sessions },
        error = { uiState.error },
        onRefresh = { viewModel.loadWorkouts() },
    )
}
