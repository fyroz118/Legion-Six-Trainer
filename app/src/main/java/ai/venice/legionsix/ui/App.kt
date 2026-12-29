package ai.venice.legionsix.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ai.venice.legionsix.AppViewModel

private data class Tab(val route: String, val icon: ImageVector, val label: String)

private val tabs = listOf(
    Tab("today", Icons.Filled.Bolt, "Today"),
    Tab("plan", Icons.Filled.GridView, "Plan"),
    Tab("log", Icons.Filled.Insights, "Log"),
    Tab("gates", Icons.Filled.Flag, "Gates"),
    Tab("map", Icons.Filled.GpsFixed, "Map"),
    Tab("card", Icons.Filled.MedicalServices, "Card")
)

@Composable
fun App(vm: AppViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val run by vm.runner.collectAsStateWithLifecycle()
    var screen by rememberSaveable { mutableStateOf("today") }

    if (!state.onboarded) {
        OnboardingScreen { vm.completeOnboarding() }
        return
    }

    run?.let { RunnerScreen(vm, it); return }

    Scaffold(
        containerColor = Ink.bg,
        bottomBar = { BottomBar(screen) { screen = it } }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 12.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically
            ) {
                Column {
                    Kicker("Legion six")
                    Text(
                        "Block ${state.block} · Week ${state.week}",
                        fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = Ink.amber
                    )
                }
                Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Ink.surfaceHigh)
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        when (state.week) {
                            4, 8, 12 -> "TEST"
                            5, 9 -> "DELOAD"
                            else -> "ON TRACK"
                        },
                        fontFamily = FontFamily.Monospace, fontSize = 10.sp,
                        letterSpacing = 1.sp, color = Ink.lime
                    )
                }
            }
            AnimatedContent(
                targetState = screen,
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    (fadeIn() + slideInHorizontally { it / 14 }) togetherWith
                        (fadeOut() + slideOutHorizontally { -it / 14 })
                },
                label = "nav"
            ) { route ->
                when (route) {
                    "today" -> TodayScreen(vm, state)
                    "plan" -> PlanScreen(vm, state)
                    "log" -> LogScreen(vm, state)
                    "gates" -> GatesScreen(vm, state)
                    "map" -> MapScreen()
                    "card" -> CardScreen(state)
                }
            }
        }
    }
}

@Composable
private fun BottomBar(current: String, onPick: (String) -> Unit) {
    Surface(color = Ink.surface, border = BorderStroke(1.dp, Ink.stroke)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            tabs.forEach { tab ->
                val on = current == tab.route
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onPick(tab.route) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        tab.icon, tab.label,
                        tint = if (on) Ink.amber else Ink.muted,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(tab.label, fontSize = 9.sp, fontFamily = FontFamily.Monospace,
                        color = if (on) Ink.amber else Ink.muted)
                }
            }
        }
    }
}
