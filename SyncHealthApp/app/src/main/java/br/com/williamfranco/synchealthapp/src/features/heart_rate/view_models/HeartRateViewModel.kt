package br.com.williamfranco.synchealthapp.src.features.heart_rate.view_models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.williamfranco.synchealth.core.models.DayHeartRate
import br.com.williamfranco.synchealth.core.models.HeartRateEntry
import br.com.williamfranco.synchealth.core.models.HeartRateZone
import br.com.williamfranco.synchealthapp.src.features.heart_rate.repositories.HeartRateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HeartRateUiState(
    val isLoading: Boolean = false,
    val currentBpm: Int? = null,
    val lastBpm: Int? = null,
    val zone: HeartRateZone? = null,
    val minBpm: Int = 60,
    val maxBpm: Int = 120,
    val todayEntries: List<HeartRateEntry> = emptyList(),
    val weeklyData: List<DayHeartRate> = emptyList(),
    val error: String? = null,
)

interface HeartRateViewModel {
    val uiState: StateFlow<HeartRateUiState>
    fun loadHeartRate()
    fun updateAlertRange(minBpm: Int, maxBpm: Int)
}

class HeartRateViewModelImpl(
    private val heartRateRepository: HeartRateRepository,
) : ViewModel(), HeartRateViewModel {
    private val _uiState = MutableStateFlow(HeartRateUiState(isLoading = true))
    override val uiState: StateFlow<HeartRateUiState> = _uiState.asStateFlow()

    override fun loadHeartRate() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            runCatching {
                heartRateRepository.loadToday()
                HeartRateUiState(
                    currentBpm = heartRateRepository.currentBpm.value,
                    lastBpm = heartRateRepository.lastRecordedBpm.value,
                    zone = heartRateRepository.currentZone.value,
                    minBpm = heartRateRepository.minBpm.value,
                    maxBpm = heartRateRepository.maxBpm.value,
                    todayEntries = heartRateRepository.getTodayEntries(),
                    weeklyData = heartRateRepository.getWeeklyHistory(),
                )
            }.onSuccess { _uiState.value = it }
                .onFailure { _uiState.value = HeartRateUiState(error = it.message) }
        }
    }

    override fun updateAlertRange(minBpm: Int, maxBpm: Int) {
        viewModelScope.launch {
            runCatching { heartRateRepository.updateAlertRange(minBpm, maxBpm) }
                .onSuccess { loadHeartRate() }
                .onFailure { _uiState.value = _uiState.value.copy(error = it.message) }
        }
    }
}
