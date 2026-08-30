package br.com.williamfranco.synchealthapp.src.features.settings.view_models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.williamfranco.synchealth.core.models.DailyGoals
import br.com.williamfranco.synchealthapp.src.features.settings.repositories.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SettingsUiState(
    val isLoading: Boolean = false,
    val goals: DailyGoals = DailyGoals(),
    val error: String? = null,
    val saved: Boolean = false,
)

interface SettingsViewModel {
    val uiState: StateFlow<SettingsUiState>
    fun loadSettings()
    fun saveGoals(goals: DailyGoals)
}

class SettingsViewModelImpl(
    private val settingsRepository: SettingsRepository,
) : ViewModel(), SettingsViewModel {
    private val _uiState = MutableStateFlow(SettingsUiState(isLoading = true))
    override val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    override fun loadSettings() {
        viewModelScope.launch {
            runCatching { settingsRepository.getGoals() }
                .onSuccess { _uiState.value = SettingsUiState(goals = it) }
                .onFailure { _uiState.value = SettingsUiState(error = it.message) }
        }
    }

    override fun saveGoals(goals: DailyGoals) {
        viewModelScope.launch {
            runCatching { settingsRepository.saveGoals(goals) }
                .onSuccess { _uiState.value = SettingsUiState(goals = goals, saved = true) }
                .onFailure { _uiState.value = _uiState.value.copy(error = it.message) }
        }
    }
}
