package br.com.williamfranco.synchealthapp.src.features.sleep.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.williamfranco.synchealth.core.models.DaySleep
import br.com.williamfranco.synchealth.core.models.SleepSession
import br.com.williamfranco.synchealthapp.src.design.components.DailyProgressCard
import br.com.williamfranco.synchealthapp.src.design.components.ErrorState
import br.com.williamfranco.synchealthapp.src.design.components.LoadingState

@Composable
fun SleepView(
    isLoading: () -> Boolean,
    todayMinutes: () -> Int,
    goalMinutes: () -> Int,
    lastSession: () -> SleepSession?,
    weeklyData: () -> List<DaySleep>,
    error: () -> String?,
    onRefresh: () -> Unit,
) {
    when {
        isLoading() -> LoadingState()
        error() != null -> ErrorState(error().orEmpty())
        else -> Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Sono")
            DailyProgressCard("Hoje", todayMinutes(), goalMinutes(), "min")
            lastSession()?.let { session ->
                Text("Última sessão: ${session.totalMinutes} min (${session.source.name.lowercase()})")
            }
            Text("Histórico 7 dias")
            weeklyData().forEach { day ->
                Text("${day.date}: ${day.totalMinutes} min")
            }
            Button(onClick = onRefresh) { Text("Atualizar") }
        }
    }
}
