package br.com.williamfranco.synchealthapp.src.features.settings.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.williamfranco.synchealth.core.models.DailyGoals

@Composable
fun SettingsView(
    goals: () -> DailyGoals,
    error: () -> String?,
    saved: () -> Boolean,
    onSave: (DailyGoals) -> Unit,
    onBack: () -> Unit,
) {
    val steps = remember(goals()) { mutableStateOf(goals().stepsTarget.toString()) }
    val hydration = remember(goals()) { mutableStateOf(goals().hydrationTargetMl.toString()) }
    val hrMin = remember(goals()) { mutableStateOf(goals().heartRateMinBpm.toString()) }
    val hrMax = remember(goals()) { mutableStateOf(goals().heartRateMaxBpm.toString()) }
    val sleepGoal = remember(goals()) { mutableStateOf(goals().sleepTargetMinutes.toString()) }
    val workoutGoal = remember(goals()) { mutableStateOf(goals().workoutWeeklySessions.toString()) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Configurações")
        OutlinedTextField(value = steps.value, onValueChange = { steps.value = it }, label = { Text("Meta passos") })
        OutlinedTextField(value = hydration.value, onValueChange = { hydration.value = it }, label = { Text("Meta água (ml)") })
        OutlinedTextField(value = hrMin.value, onValueChange = { hrMin.value = it }, label = { Text("BPM mínimo") })
        OutlinedTextField(value = hrMax.value, onValueChange = { hrMax.value = it }, label = { Text("BPM máximo") })
        OutlinedTextField(value = sleepGoal.value, onValueChange = { sleepGoal.value = it }, label = { Text("Meta sono (min)") })
        OutlinedTextField(value = workoutGoal.value, onValueChange = { workoutGoal.value = it }, label = { Text("Treinos/semana") })
        Button(onClick = {
            onSave(
                goals().copy(
                    stepsTarget = steps.value.toIntOrNull() ?: goals().stepsTarget,
                    hydrationTargetMl = hydration.value.toIntOrNull() ?: goals().hydrationTargetMl,
                    heartRateMinBpm = hrMin.value.toIntOrNull() ?: goals().heartRateMinBpm,
                    heartRateMaxBpm = hrMax.value.toIntOrNull() ?: goals().heartRateMaxBpm,
                    sleepTargetMinutes = sleepGoal.value.toIntOrNull() ?: goals().sleepTargetMinutes,
                    workoutWeeklySessions = workoutGoal.value.toIntOrNull() ?: goals().workoutWeeklySessions,
                ),
            )
        }) { Text("Salvar") }
        if (saved()) Text("Salvo com sucesso")
        error()?.let { Text(it) }
        Button(onClick = onBack) { Text("Voltar") }
    }
}
