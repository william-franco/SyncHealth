package br.com.williamfranco.synchealthapp.src.features.steps.view_models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.williamfranco.synchealth.core.models.DaySteps
import br.com.williamfranco.synchealthapp.src.features.steps.repositories.StepsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class StepsUiState(
    val isLoading: Boolean = false,
    val todaySteps: Int = 0,
    val goal: Int = 10_000,
    val weeklyData: List<DaySteps> = emptyList(),
    val monthlyData: List<DaySteps> = emptyList(),
    val error: String? = null,
)

interface StepsViewModel {
    val uiState: StateFlow<StepsUiState>
    fun loadSteps()
    fun updateGoal(target: Int)
}

class StepsViewModelImpl(
    private val stepsRepository: StepsRepository,
) : ViewModel(), StepsViewModel {
    private val _uiState = MutableStateFlow(StepsUiState(isLoading = true))
    override val uiState: StateFlow<StepsUiState> = _uiState.asStateFlow()

    override fun loadSteps() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            runCatching {
                stepsRepository.loadToday()
                StepsUiState(
                    todaySteps = stepsRepository.todaySteps.value,
                    goal = stepsRepository.stepsGoal.value,
                    weeklyData = stepsRepository.getWeeklyHistory(),
                    monthlyData = stepsRepository.getMonthlyHistory(),
                )
            }.onSuccess { _uiState.value = it }
                .onFailure { _uiState.value = StepsUiState(error = it.message) }
        }
    }

    override fun updateGoal(target: Int) {
        viewModelScope.launch {
            runCatching { stepsRepository.updateGoal(target) }
                .onSuccess { loadSteps() }
                .onFailure { _uiState.value = _uiState.value.copy(error = it.message) }
        }
    }
}
