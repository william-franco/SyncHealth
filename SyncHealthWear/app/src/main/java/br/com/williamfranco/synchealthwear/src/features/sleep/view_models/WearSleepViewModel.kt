package br.com.williamfranco.synchealthwear.src.features.sleep.view_models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.williamfranco.synchealthwear.src.features.sleep.repositories.SleepRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WearSleepUiState(
    val todayMinutes: Int = 0,
    val goalMinutes: Int = 480,
    val trackingManual: Boolean = false,
)

interface WearSleepViewModel {
    val uiState: StateFlow<WearSleepUiState>
    fun load()
    fun startManual()
    fun endManual()
}

class WearSleepViewModelImpl(
    private val sleepRepository: SleepRepository,
) : ViewModel(), WearSleepViewModel {
    private val _uiState = MutableStateFlow(WearSleepUiState())
    override val uiState: StateFlow<WearSleepUiState> = _uiState.asStateFlow()

    override fun load() {
        viewModelScope.launch {
            sleepRepository.loadToday()
            _uiState.value = WearSleepUiState(
                todayMinutes = sleepRepository.todayMinutes.value,
                goalMinutes = sleepRepository.sleepGoal.value,
            )
        }
    }

    override fun startManual() {
        viewModelScope.launch {
            sleepRepository.startManualSleep()
            _uiState.value = _uiState.value.copy(trackingManual = true)
        }
    }

    override fun endManual() {
        viewModelScope.launch {
            sleepRepository.endManualSleep()
            load()
            _uiState.value = _uiState.value.copy(trackingManual = false)
        }
    }
}
