package br.com.williamfranco.synchealthwear.src.features.steps.view_models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.williamfranco.synchealthwear.src.utils.GoalProgressCalculator
import br.com.williamfranco.synchealthwear.src.features.steps.repositories.StepsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WearStepsUiState(
    val todaySteps: Int = 0,
    val goal: Int = 10_000,
    val progressPercent: Int = 0,
)

interface WearStepsViewModel {
    val uiState: StateFlow<WearStepsUiState>
    fun load()
}

class WearStepsViewModelImpl(
    private val stepsRepository: StepsRepository,
) : ViewModel(), WearStepsViewModel {
    private val _uiState = MutableStateFlow(WearStepsUiState())
    override val uiState: StateFlow<WearStepsUiState> = _uiState.asStateFlow()

    override fun load() {
        viewModelScope.launch {
            stepsRepository.loadToday()
            _uiState.value = WearStepsUiState(
                todaySteps = stepsRepository.todaySteps.value,
                goal = stepsRepository.stepsGoal.value,
                progressPercent = GoalProgressCalculator.progressPercentInt(
                    stepsRepository.todaySteps.value,
                    stepsRepository.stepsGoal.value,
                ),
            )
        }
    }
}
