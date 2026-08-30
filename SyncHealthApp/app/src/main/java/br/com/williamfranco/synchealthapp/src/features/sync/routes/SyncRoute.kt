package br.com.williamfranco.synchealthapp.src.features.sync.routes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.williamfranco.synchealthapp.src.features.sync.view_models.SyncViewModel
import br.com.williamfranco.synchealthapp.src.features.sync.views.SyncView
import org.koin.androidx.compose.koinViewModel

@Composable
fun SyncRoute(onBack: () -> Unit) {
    val viewModel: SyncViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.observeConnection() }

    SyncView(
        phase = { uiState.phase },
        statusMessage = { uiState.statusMessage },
        pendingCount = { uiState.pendingCount },
        lastError = { uiState.lastError },
        lastConnectedAt = { uiState.lastConnectedAt },
        onRetry = { viewModel.retryConnection() },
        onReconcile = { viewModel.reconcile() },
        onBack = onBack,
    )
}
