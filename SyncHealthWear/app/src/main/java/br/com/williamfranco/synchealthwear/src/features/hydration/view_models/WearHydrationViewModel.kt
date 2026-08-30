package br.com.williamfranco.synchealthwear.src.features.hydration.view_models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.williamfranco.synchealthwear.src.utils.GoalProgressCalculator
import br.com.williamfranco.synchealthwear.src.features.hydration.repositories.HydrationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WearHydrationUiState(
    val todayMl: Int = 0,
    val goalMl: Int = 2_000,
    val progressPercent: Int = 0,
)

interface WearHydrationViewModel {
    val uiState: StateFlow<WearHydrationUiState>
    fun load()
    fun logWater(amountMl: Int)
}

class WearHydrationViewModelImpl(
    private val hydrationRepository: HydrationRepository,
) : ViewModel(), WearHydrationViewModel {
    private val _uiState = MutableStateFlow(WearHydrationUiState())
    override val uiState: StateFlow<WearHydrationUiState> = _uiState.asStateFlow()

    override fun load() {
        viewModelScope.launch {
            hydrationRepository.loadToday()
            refresh()
        }
    }

    override fun logWater(amountMl: Int) {
        viewModelScope.launch {
            hydrationRepository.logWater(amountMl)
            refresh()
        }
    }

    private fun refresh() {
        _uiState.value = WearHydrationUiState(
            todayMl = hydrationRepository.todayTotalMl.value,
            goalMl = hydrationRepository.hydrationGoal.value,
            progressPercent = GoalProgressCalculator.progressPercentInt(
                hydrationRepository.todayTotalMl.value,
                hydrationRepository.hydrationGoal.value,
            ),
        )
    }
}
