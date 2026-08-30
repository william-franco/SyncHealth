package br.com.williamfranco.synchealthapp.src.design.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GreenPrimary = Color(0xFF2E7D32)
private val BluePrimary = Color(0xFF1565C0)
private val RedAccent = Color(0xFFC62828)

private val LightColors = lightColorScheme(
    primary = GreenPrimary,
    secondary = BluePrimary,
    tertiary = RedAccent,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF81C784),
    secondary = Color(0xFF64B5F6),
    tertiary = Color(0xFFEF5350),
)

@Composable
fun SyncHealthTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content,
    )
}
