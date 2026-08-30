package br.com.williamfranco.synchealthapp.src.features.steps.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.williamfranco.synchealth.core.models.DaySteps
import br.com.williamfranco.synchealthapp.src.design.components.DailyProgressCard
import br.com.williamfranco.synchealthapp.src.design.components.ErrorState
import br.com.williamfranco.synchealthapp.src.design.components.LoadingState
import br.com.williamfranco.synchealthapp.src.design.components.ProgressChart

@Composable
fun StepsView(
    isLoading: () -> Boolean,
    todaySteps: () -> Int,
    goal: () -> Int,
    weeklyData: () -> List<DaySteps>,
    monthlyData: () -> List<DaySteps>,
    error: () -> String?,
    onRefresh: () -> Unit,
    onUpdateGoal: (Int) -> Unit,
) {
    val goalInput = remember { mutableStateOf(goal().toString()) }

    when {
        isLoading() -> LoadingState()
        error() != null -> ErrorState(error().orEmpty())
        else -> Column(
            modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DailyProgressCard("Passos hoje", todaySteps(), goal(), "passos")
            ProgressChart("Semana", weeklyData().map { it.steps })
            ProgressChart("Mês", monthlyData().map { it.steps })
            OutlinedTextField(
                value = goalInput.value,
                onValueChange = { goalInput.value = it },
                label = { Text("Meta diária") },
            )
            Button(onClick = { goalInput.value.toIntOrNull()?.let(onUpdateGoal) }) {
                Text("Salvar meta")
            }
            Button(onClick = onRefresh) { Text("Atualizar") }
        }
    }
}
