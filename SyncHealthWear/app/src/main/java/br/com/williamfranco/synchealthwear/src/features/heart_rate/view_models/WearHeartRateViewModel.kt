package br.com.williamfranco.synchealthwear.src.features.heart_rate.view_models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.williamfranco.synchealthwear.src.utils.HeartRateZoneCalculator
import br.com.williamfranco.synchealth.core.models.HeartRateZone
import br.com.williamfranco.synchealthwear.src.features.heart_rate.repositories.HeartRateRepository
import br.com.williamfranco.synchealthwear.src.features.heart_rate.repositories.WearHeartRateRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WearHeartRateUiState(
    val currentBpm: Int? = null,
    val zone: HeartRateZone? = null,
    val zoneLabel: String = "--",
    val measuring: Boolean = false,
)

interface WearHeartRateViewModel {
    val uiState: StateFlow<WearHeartRateUiState>
    fun load()
    fun startMeasurement()
    fun stopMeasurement()
    fun measureNow()
}

class WearHeartRateViewModelImpl(
    private val heartRateRepository: HeartRateRepository,
) : ViewModel(), WearHeartRateViewModel {
    private val _uiState = MutableStateFlow(WearHeartRateUiState())
    override val uiState: StateFlow<WearHeartRateUiState> = _uiState.asStateFlow()

    override fun load() {
        viewModelScope.launch {
            heartRateRepository.loadToday()
            refresh()
        }
    }

    override fun startMeasurement() {
        viewModelScope.launch {
            heartRateRepository.startMeasurement()
            _uiState.value = _uiState.value.copy(measuring = true)
        }
    }

    override fun stopMeasurement() {
        viewModelScope.launch {
            heartRateRepository.stopMeasurement()
            _uiState.value = _uiState.value.copy(measuring = false)
        }
    }

    override fun measureNow() {
        viewModelScope.launch {
            heartRateRepository.startMeasurement()
            val bpm = heartRateRepository.currentBpm.value
            if (bpm != null && heartRateRepository is WearHeartRateRepositoryImpl) {
                heartRateRepository.recordBpm(bpm)
            } else {
                heartRateRepository.recordPeriodic()
            }
            refresh()
        }
    }

    private fun refresh() {
        val zone = heartRateRepository.currentZone.value
        _uiState.value = WearHeartRateUiState(
            currentBpm = heartRateRepository.currentBpm.value ?: heartRateRepository.lastRecordedBpm.value,
            zone = zone,
            zoneLabel = zone?.let { HeartRateZoneCalculator.zoneLabel(it) } ?: "--",
        )
    }
}
