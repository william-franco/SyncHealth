package br.com.williamfranco.synchealthwear.src.features.workout.view_models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.williamfranco.synchealth.core.models.WorkoutType
import br.com.williamfranco.synchealthwear.src.features.workout.repositories.WorkoutRepository
import br.com.williamfranco.synchealthwear.src.sensors.WorkoutSessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WearWorkoutUiState(
    val active: Boolean = false,
    val elapsedSeconds: Int = 0,
    val type: WorkoutType? = null,
    val distanceMeters: Int? = null,
    val currentBpm: Int? = null,
)

interface WearWorkoutViewModel {
    val uiState: StateFlow<WearWorkoutUiState>
    fun observeActive()
    fun start(type: WorkoutType)
    fun stop()
}

class WearWorkoutViewModelImpl(
    private val workoutRepository: WorkoutRepository,
    private val sessionManager: WorkoutSessionManager,
) : ViewModel(), WearWorkoutViewModel {
    private val _uiState = MutableStateFlow(WearWorkoutUiState())
    override val uiState: StateFlow<WearWorkoutUiState> = _uiState.asStateFlow()

    override fun observeActive() {
        viewModelScope.launch {
            workoutRepository.activeWorkout.collect { active ->
                _uiState.value = if (active == null) {
                    WearWorkoutUiState()
                } else {
                    WearWorkoutUiState(
                        active = true,
                        elapsedSeconds = active.elapsedSeconds,
                        type = active.type,
                        distanceMeters = active.distanceMeters,
                        currentBpm = active.currentBpm,
                    )
                }
            }
        }
    }

    override fun start(type: WorkoutType) {
        viewModelScope.launch { sessionManager.start(type) }
    }

    override fun stop() {
        viewModelScope.launch { sessionManager.stop() }
    }
}
