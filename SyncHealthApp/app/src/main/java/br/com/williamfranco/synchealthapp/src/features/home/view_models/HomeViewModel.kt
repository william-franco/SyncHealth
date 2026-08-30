package br.com.williamfranco.synchealthapp.src.features.home.view_models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.williamfranco.synchealthapp.src.ble.BleSyncEngine
import br.com.williamfranco.synchealth.core.ble.BleConnectionPhase
import br.com.williamfranco.synchealthapp.src.features.heart_rate.repositories.HeartRateRepository
import br.com.williamfranco.synchealthapp.src.features.hydration.repositories.HydrationRepository
import br.com.williamfranco.synchealthapp.src.features.sleep.repositories.SleepRepository
import br.com.williamfranco.synchealthapp.src.features.steps.repositories.StepsRepository
import br.com.williamfranco.synchealthapp.src.features.workout.repositories.WorkoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = false,
    val todaySteps: Int = 0,
    val stepsGoal: Int = 10_000,
    val hydrationMl: Int = 0,
    val hydrationGoal: Int = 2_000,
    val lastHeartRate: Int? = null,
    val sleepMinutes: Int = 0,
    val sleepGoal: Int = 480,
    val workoutActive: Boolean = false,
    val bleConnected: Boolean = false,
    val blePhase: BleConnectionPhase = BleConnectionPhase.Disconnected,
    val bleStatusMessage: String = "Desconectado",
    val pendingCount: Int = 0,
    val error: String? = null,
)

interface HomeViewModel {
    val uiState: StateFlow<HomeUiState>
    fun loadDashboard()
}

class HomeViewModelImpl(
    private val stepsRepository: StepsRepository,
    private val hydrationRepository: HydrationRepository,
    private val heartRateRepository: HeartRateRepository,
    private val sleepRepository: SleepRepository,
    private val workoutRepository: WorkoutRepository,
    private val bleSyncEngine: BleSyncEngine,
) : ViewModel(), HomeViewModel {
    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true))
    override val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            bleSyncEngine.connectionStatus.collect { status ->
                _uiState.value = _uiState.value.copy(
                    bleConnected = status.isConnected,
                    blePhase = status.phase,
                    bleStatusMessage = when (status.phase) {
                        BleConnectionPhase.Connected -> "Relógio conectado"
                        BleConnectionPhase.Syncing -> "Sincronizando..."
                        BleConnectionPhase.Scanning -> "Buscando relógio..."
                        BleConnectionPhase.Connecting -> "Conectando..."
                        BleConnectionPhase.Failed -> "Falha BLE — toque para detalhes"
                        BleConnectionPhase.Disconnected -> "Desconectado"
                    },
                    pendingCount = status.pendingCount,
                )
            }
        }
    }

    override fun loadDashboard() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            runCatching {
                stepsRepository.loadToday()
                hydrationRepository.loadToday()
                heartRateRepository.loadToday()
                sleepRepository.loadToday()
                workoutRepository.loadToday()
            }.onSuccess {
                _uiState.value = HomeUiState(
                    todaySteps = stepsRepository.todaySteps.value,
                    stepsGoal = stepsRepository.stepsGoal.value,
                    hydrationMl = hydrationRepository.todayTotalMl.value,
                    hydrationGoal = hydrationRepository.hydrationGoal.value,
                    lastHeartRate = heartRateRepository.lastRecordedBpm.value,
                    sleepMinutes = sleepRepository.todayMinutes.value,
                    sleepGoal = sleepRepository.sleepGoal.value,
                    workoutActive = workoutRepository.activeWorkout.value != null,
                    bleConnected = bleSyncEngine.isConnected.value,
                    blePhase = bleSyncEngine.connectionStatus.value.phase,
                    bleStatusMessage = _uiState.value.bleStatusMessage,
                    pendingCount = bleSyncEngine.connectionStatus.value.pendingCount,
                )
            }.onFailure {
                _uiState.value = HomeUiState(error = it.message)
            }
        }
    }
}
