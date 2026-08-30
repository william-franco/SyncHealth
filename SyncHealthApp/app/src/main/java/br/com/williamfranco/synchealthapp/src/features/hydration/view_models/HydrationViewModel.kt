package br.com.williamfranco.synchealthapp.src.features.hydration.view_models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.williamfranco.synchealth.core.models.DayHydration
import br.com.williamfranco.synchealth.core.models.HydrationEntry
import br.com.williamfranco.synchealthapp.src.features.hydration.repositories.HydrationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HydrationUiState(
    val isLoading: Boolean = false,
    val todayTotalMl: Int = 0,
    val goalMl: Int = 2_000,
    val entries: List<HydrationEntry> = emptyList(),
    val weeklyData: List<DayHydration> = emptyList(),
    val error: String? = null,
)

interface HydrationViewModel {
    val uiState: StateFlow<HydrationUiState>
    fun loadHydration()
    fun logWater(amountMl: Int)
    fun updateGoal(targetMl: Int)
    fun deleteEntry(id: String)
}

class HydrationViewModelImpl(
    private val hydrationRepository: HydrationRepository,
) : ViewModel(), HydrationViewModel {
    private val _uiState = MutableStateFlow(HydrationUiState(isLoading = true))
    override val uiState: StateFlow<HydrationUiState> = _uiState.asStateFlow()

    override fun loadHydration() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            runCatching {
                hydrationRepository.loadToday()
                HydrationUiState(
                    todayTotalMl = hydrationRepository.todayTotalMl.value,
                    goalMl = hydrationRepository.hydrationGoal.value,
                    entries = hydrationRepository.todayEntries.value,
                    weeklyData = hydrationRepository.getWeeklyHistory(),
                )
            }.onSuccess { _uiState.value = it }
                .onFailure { _uiState.value = HydrationUiState(error = it.message) }
        }
    }

    override fun logWater(amountMl: Int) {
        viewModelScope.launch {
            runCatching { hydrationRepository.logWater(amountMl) }
                .onSuccess { loadHydration() }
                .onFailure { _uiState.value = _uiState.value.copy(error = it.message) }
        }
    }

    override fun updateGoal(targetMl: Int) {
        viewModelScope.launch {
            runCatching { hydrationRepository.updateGoal(targetMl) }
                .onSuccess { loadHydration() }
                .onFailure { _uiState.value = _uiState.value.copy(error = it.message) }
        }
    }

    override fun deleteEntry(id: String) {
        viewModelScope.launch {
            runCatching { hydrationRepository.deleteEntry(id) }
                .onSuccess { loadHydration() }
                .onFailure { _uiState.value = _uiState.value.copy(error = it.message) }
        }
    }
}
