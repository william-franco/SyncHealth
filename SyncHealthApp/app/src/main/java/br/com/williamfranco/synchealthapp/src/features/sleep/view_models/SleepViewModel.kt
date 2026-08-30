package br.com.williamfranco.synchealthapp.src.features.sleep.view_models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.williamfranco.synchealth.core.models.DaySleep
import br.com.williamfranco.synchealth.core.models.SleepSession
import br.com.williamfranco.synchealthapp.src.features.sleep.repositories.SleepRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SleepUiState(
    val isLoading: Boolean = false,
    val todayMinutes: Int = 0,
    val goalMinutes: Int = 480,
    val lastSession: SleepSession? = null,
    val weeklyData: List<DaySleep> = emptyList(),
    val error: String? = null,
)

interface SleepViewModel {
    val uiState: StateFlow<SleepUiState>
    fun loadSleep()
}

class SleepViewModelImpl(
    private val sleepRepository: SleepRepository,
) : ViewModel(), SleepViewModel {
    private val _uiState = MutableStateFlow(SleepUiState(isLoading = true))
    override val uiState: StateFlow<SleepUiState> = _uiState.asStateFlow()

    override fun loadSleep() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            runCatching {
                sleepRepository.loadToday()
                SleepUiState(
                    todayMinutes = sleepRepository.todayMinutes.value,
                    goalMinutes = sleepRepository.sleepGoal.value,
                    lastSession = sleepRepository.lastSession.value,
                    weeklyData = sleepRepository.getWeeklyHistory(),
                )
            }.onSuccess { _uiState.value = it }
                .onFailure { _uiState.value = SleepUiState(error = it.message) }
        }
    }
}
