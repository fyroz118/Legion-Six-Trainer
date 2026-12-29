package ai.venice.legionsix.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.venice.legionsix.AppViewModel
import ai.venice.legionsix.RunState
import ai.venice.legionsix.data.Kind

private fun clock(secs: Int): String = "%02d:%02d".format(secs / 60, secs % 60)

@Composable
fun RunnerScreen(vm: AppViewModel, run: RunState) {
    var showFinish by remember { mutableStateOf(false) }
    LaunchedEffect(run.finished) { showFinish = run.finished }

    val step = run.current
    val rest = step.kind == Kind.REST
    val note = step.kind == Kind.NOTE
    val ringColor = when {
        rest -> Ink.lime
        note -> Ink.steel
        else -> Ink.amber
    }
    val frac = if (step.secs > 0) run.remaining.toFloat() / step.secs else 1f

    Column(
        Modifier.fillMaxSize().background(Ink.bg).padding(20.dp)
    ) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Column {
                Kicker(run.title, Ink.amber)
                Text("B${run.block} · W${run.week}", fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp, color = Ink.muted)
            }
            CircleButton("✕", 38.dp) { vm.exit() }
        }

        Spacer(Modifier.height(16.dp))

        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(3.dp)) {
            run.steps.indices.forEach { i ->
                Box(
                    Modifier
                        .weight(1f)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            when {
                                i < run.index -> Ink.amber
                                i == run.index -> Ink.amber.copy(alpha = .55f)
                                else -> Ink.stroke
                            }
                        )
                )
            }
        }

        Spacer(Modifier.weight(1f))

        AnimatedContent(
            targetState = run.index,
            transitionSpec = {
                (fadeIn() + slideInVertically { it / 8 }) togetherWith
                    (fadeOut() + slideOutVertically { -it / 8 })
            },
            label = "step"
        ) { _ ->
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val lbl = step.label
                if (lbl != null) {
                    Kicker(step.set?.let { s -> "$s  ·  $lbl" } ?: lbl, ringColor)
                    Spacer(Modifier.height(10.dp))
                }

                if (step.kind != Kind.NOTE) {
                    HumanTrainingDummy(step, run.paused)
                    Spacer(Modifier.height(14.dp))
                }

                if (step.secs > 0) {
                    Ring(frac, color = ringColor) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                if (rest) "REST" else if (run.paused) "PAUSED" else "HOLD",
                                fontFamily = FontFamily.Monospace, fontSize = 10.sp,
                                letterSpacing = 3.sp, color = Ink.muted
                            )
                            Text(
                                clock(run.remaining), fontFamily = FontFamily.Monospace,
                                fontSize = 54.sp, fontWeight = FontWeight.Medium,
                                color = if (step.kind == Kind.WORK && run.remaining <= 5) Ink.danger else Ink.text
                            )
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                }

                Text(step.title, fontSize = 25.sp, lineHeight = 29.sp,
                    fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                if (step.detail.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(step.detail, fontSize = 14.sp, lineHeight = 20.sp,
                        color = Ink.muted, textAlign = TextAlign.Center)
                }
                if (note) {
                    Spacer(Modifier.height(14.dp))
                    Text("READ IT. THEN GO.", fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp, letterSpacing = 2.sp, color = Ink.amber)
                }
            }
        }

        Spacer(Modifier.weight(1f))

        run.next?.let {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Ink.surface)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Kicker("next")
                Spacer(Modifier.width(12.dp))
                Text(it.title, fontSize = 13.sp, color = Ink.muted, maxLines = 1)
            }
            Spacer(Modifier.height(14.dp))
        }

        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
            CircleButton("←", 58.dp) { vm.prev() }
            Box(
                Modifier
                    .weight(1f)
                    .height(58.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Heat)
                    .clickable { if (step.secs > 0) vm.togglePause() else vm.next() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    when {
                        step.secs > 0 && run.paused -> "RESUME"
                        step.secs > 0 -> "PAUSE"
                        else -> "DONE"
                    },
                    fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
                    letterSpacing = 1.sp, color = Ink.onAccent
                )
            }
            CircleButton("→", 58.dp) { vm.next() }
        }

        Spacer(Modifier.height(6.dp))
        TextButton(onClick = { vm.finish() }, modifier = Modifier.fillMaxWidth()) {
            Text("finish session", fontSize = 12.sp, color = Ink.muted)
        }

        if (showFinish) LogSheet(vm, run) { showFinish = false }
    }
}

@Composable
private fun LogSheet(vm: AppViewModel, run: RunState, onDismiss: () -> Unit) {
    var rpe by remember { mutableStateOf(6f) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Ink.surface,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Session complete", fontSize = 20.sp) },
        text = {
            Column {
                Sub("Log it. One line. Nothing else.")
                Spacer(Modifier.height(16.dp))
                Kicker("RPE ${rpe.toInt()} / 10", Ink.amber)
                Slider(value = rpe, onValueChange = { rpe = it }, valueRange = 1f..10f, steps = 8)
                OutlinedTextField(
                    value = note, onValueChange = { note = it },
                    label = { Text("One note") }, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { vm.addLog(run.key, rpe.toInt(), note.trim()); vm.exit() }) {
                Text("Save log", color = Ink.amber)
            }
        },
        dismissButton = {
            TextButton(onClick = { vm.exit() }) { Text("Discard", color = Ink.muted) }
        }
    )
}
