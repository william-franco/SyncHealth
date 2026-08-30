package br.com.williamfranco.synchealthapp.src.features.settings.routes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.williamfranco.synchealthapp.src.features.settings.view_models.SettingsViewModel
import br.com.williamfranco.synchealthapp.src.features.settings.views.SettingsView
import org.koin.androidx.compose.koinViewModel

@Composable
fun SettingsRoute(onBack: () -> Unit) {
    val viewModel: SettingsViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.loadSettings() }

    SettingsView(
        goals = { uiState.goals },
        error = { uiState.error },
        saved = { uiState.saved },
        onSave = { viewModel.saveGoals(it) },
        onBack = onBack,
    )
}
