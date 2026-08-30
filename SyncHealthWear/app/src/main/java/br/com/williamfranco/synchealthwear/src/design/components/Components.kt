package br.com.williamfranco.synchealthwear.src.design.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.Text

@Composable
fun CircularProgressIndicator(
    progress: Float,
    label: String,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.size(120.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(120.dp)) {
            drawArc(
                color = androidx.compose.ui.graphics.Color.LightGray,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = 10f, cap = StrokeCap.Round),
            )
            drawArc(
                color = androidx.compose.ui.graphics.Color(0xFF2E7D32),
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                style = Stroke(width = 10f, cap = StrokeCap.Round),
            )
        }
        Text(text = label)
    }
}

@Composable
fun BpmDisplay(bpm: Int?, zoneLabel: String) {
    Text(text = "${bpm ?: "--"} BPM")
    Text(text = zoneLabel)
}
