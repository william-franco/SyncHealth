package br.com.williamfranco.synchealthapp.src.features.workout.view_models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.williamfranco.synchealth.core.models.ActiveWorkoutState
import br.com.williamfranco.synchealth.core.models.DayWorkout
import br.com.williamfranco.synchealth.core.models.WorkoutSession
import br.com.williamfranco.synchealthapp.src.features.workout.repositories.WorkoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WorkoutUiState(
    val isLoading: Boolean = false,
    val activeWorkout: ActiveWorkoutState? = null,
    val lastCompleted: WorkoutSession? = null,
    val weeklyData: List<DayWorkout> = emptyList(),
    val sessions: List<WorkoutSession> = emptyList(),
    val error: String? = null,
)

interface WorkoutViewModel {
    val uiState: StateFlow<WorkoutUiState>
    fun loadWorkouts()
}

class WorkoutViewModelImpl(
    private val workoutRepository: WorkoutRepository,
) : ViewModel(), WorkoutViewModel {
    private val _uiState = MutableStateFlow(WorkoutUiState(isLoading = true))
    override val uiState: StateFlow<WorkoutUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            workoutRepository.activeWorkout.collect { active ->
                _uiState.value = _uiState.value.copy(activeWorkout = active)
            }
        }
    }

    override fun loadWorkouts() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            runCatching {
                workoutRepository.loadToday()
                WorkoutUiState(
                    activeWorkout = workoutRepository.activeWorkout.value,
                    lastCompleted = workoutRepository.lastCompleted.value,
                    weeklyData = workoutRepository.getWeeklyHistory(),
                    sessions = workoutRepository.getAllSessions(),
                )
            }.onSuccess { _uiState.value = it }
                .onFailure { _uiState.value = WorkoutUiState(error = it.message) }
        }
    }
}
