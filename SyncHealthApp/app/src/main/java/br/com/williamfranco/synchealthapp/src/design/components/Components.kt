package br.com.williamfranco.synchealthapp.src.design.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp

@Composable
fun ProgressChart(
    title: String,
    values: List<Int>,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        val max = values.maxOrNull()?.coerceAtLeast(1) ?: 1
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .padding(top = 8.dp),
        ) {
            val barWidth = size.width / (values.size.coerceAtLeast(1) * 1.5f)
            values.forEachIndexed { index, value ->
                val barHeight = (value.toFloat() / max.toFloat()) * size.height
                drawRoundRect(
                    color = androidx.compose.ui.graphics.Color(0xFF2E7D32),
                    topLeft = androidx.compose.ui.geometry.Offset(index * barWidth * 1.5f, size.height - barHeight),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(8f, 8f),
                )
            }
        }
    }
}

@Composable
fun DailyProgressCard(
    title: String,
    current: Int,
    target: Int,
    unit: String,
    modifier: Modifier = Modifier,
) {
    val percent = if (target > 0) (current * 100 / target).coerceAtMost(100) else 0
    Column(modifier = modifier.fillMaxWidth().padding(8.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        Text(text = "$current / $target $unit ($percent%)", style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
fun LoadingState(message: String = "Carregando...") {
    Text(text = message, modifier = Modifier.padding(16.dp))
}

@Composable
fun ErrorState(message: String) {
    Text(text = message, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
}
