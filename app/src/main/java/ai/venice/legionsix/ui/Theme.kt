package ai.venice.legionsix.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object Ink {
    val bg = Color(0xFF08090A)
    val surface = Color(0xFF111316)
    val surfaceHigh = Color(0xFF181B1F)
    val stroke = Color(0xFF262A2F)
    val text = Color(0xFFF2F3EF)
    val muted = Color(0xFF9BA1A8)
    val amber = Color(0xFFFFB020)
    val amberDeep = Color(0xFFFF6B35)
    val lime = Color(0xFFC8F169)
    val danger = Color(0xFFFF5C4D)
    val steel = Color(0xFF7FB2E5)
    val ash = Color(0xFF8A8F96)
    val onAccent = Color(0xFF16110A)
}

val Heat = Brush.linearGradient(listOf(Ink.amberDeep, Ink.amber))
val Limes = Brush.linearGradient(listOf(Color(0xFF9BD34A), Ink.lime))
val Cool = Brush.linearGradient(listOf(Color(0xFF2A3340), Color(0xFF141A22)))
val Ember = Brush.linearGradient(listOf(Color(0xFF8C2F1F), Color(0xFFE8553A)))

private val Scheme = darkColorScheme(
    primary = Ink.amber,
    onPrimary = Ink.onAccent,
    background = Ink.bg,
    onBackground = Ink.text,
    surface = Ink.surface,
    onSurface = Ink.text,
    surfaceVariant = Ink.surfaceHigh,
    onSurfaceVariant = Ink.muted,
    outline = Ink.stroke,
    outlineVariant = Ink.stroke,
    error = Ink.danger
)

@Composable
fun LegionTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}
