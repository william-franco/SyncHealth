package br.com.williamfranco.synchealthapp.src.features.workout.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.williamfranco.synchealth.core.models.ActiveWorkoutState
import br.com.williamfranco.synchealth.core.models.DayWorkout
import br.com.williamfranco.synchealth.core.models.WorkoutSession
import br.com.williamfranco.synchealthapp.src.design.components.ErrorState
import br.com.williamfranco.synchealthapp.src.design.components.LoadingState

@Composable
fun WorkoutView(
    isLoading: () -> Boolean,
    activeWorkout: () -> ActiveWorkoutState?,
    lastCompleted: () -> WorkoutSession?,
    weeklyData: () -> List<DayWorkout>,
    sessions: () -> List<WorkoutSession>,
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
            Text("Treinos")
            activeWorkout()?.let { active ->
                Text("Treino ativo: ${active.type.name} — ${active.elapsedSeconds / 60} min")
                active.distanceMeters?.let { Text("Distância: ${it}m") }
            } ?: Text("Nenhum treino ativo no relógio")
            lastCompleted()?.let { session ->
                Text("Último: ${session.type.name} — ${session.durationMinutes} min")
            }
            Text("Histórico semanal")
            weeklyData().forEach { day ->
                Text("${day.date}: ${day.sessionCount} sessões, ${day.totalMinutes} min")
            }
            Text("Sessões (${sessions().size})")
            sessions().take(10).forEach { session ->
                Text("${session.type.name}: ${session.durationMinutes} min, ${session.distanceMeters ?: 0}m")
            }
            Button(onClick = onRefresh) { Text("Atualizar") }
        }
    }
}
