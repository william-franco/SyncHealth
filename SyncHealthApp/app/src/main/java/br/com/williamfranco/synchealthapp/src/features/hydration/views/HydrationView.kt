package br.com.williamfranco.synchealthapp.src.features.hydration.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.williamfranco.synchealthapp.src.utils.HydrationAmountValidator
import br.com.williamfranco.synchealth.core.models.DayHydration
import br.com.williamfranco.synchealth.core.models.HydrationEntry
import br.com.williamfranco.synchealthapp.src.design.components.DailyProgressCard
import br.com.williamfranco.synchealthapp.src.design.components.ErrorState
import br.com.williamfranco.synchealthapp.src.design.components.LoadingState
import br.com.williamfranco.synchealthapp.src.design.components.ProgressChart

@Composable
fun HydrationView(
    isLoading: () -> Boolean,
    todayTotalMl: () -> Int,
    goalMl: () -> Int,
    entries: () -> List<HydrationEntry>,
    weeklyData: () -> List<DayHydration>,
    error: () -> String?,
    onRefresh: () -> Unit,
    onLogWater: (Int) -> Unit,
    onUpdateGoal: (Int) -> Unit,
    onDeleteEntry: (String) -> Unit,
) {
    val goalInput = remember { mutableStateOf(goalMl().toString()) }

    when {
        isLoading() -> LoadingState()
        error() != null -> ErrorState(error().orEmpty())
        else -> Column(
            modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DailyProgressCard("Hidratação hoje", todayTotalMl(), goalMl(), "ml")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HydrationAmountValidator.quickAmounts.forEach { amount ->
                    Button(onClick = { onLogWater(amount) }) { Text("${amount}ml") }
                }
            }
            ProgressChart("Semana", weeklyData().map { it.totalMl })
            entries().forEach { entry ->
                Row {
                    Text("${entry.amountMl}ml")
                    TextButton(onClick = { onDeleteEntry(entry.id) }) { Text("Remover") }
                }
            }
            OutlinedTextField(
                value = goalInput.value,
                onValueChange = { goalInput.value = it },
                label = { Text("Meta diária (ml)") },
            )
            Button(onClick = { goalInput.value.toIntOrNull()?.let(onUpdateGoal) }) {
                Text("Salvar meta")
            }
            Button(onClick = onRefresh) { Text("Atualizar") }
        }
    }
}
