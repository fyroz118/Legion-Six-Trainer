package ai.venice.legionsix.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.venice.legionsix.AppViewModel
import ai.venice.legionsix.data.*

@Composable
fun TodayScreen(vm: AppViewModel, state: AppState) {
    val day = state.dayOverride ?: todayKey()
    val sessions = vm.sessionsFor(day)
    val feetDone = state.logs.any { it.key == "feet" && sameDay(it.time, System.currentTimeMillis()) }
    val weekDone = state.logs.count { it.week == state.week && it.block == state.block }
    val target = 6

    ScreenColumn {
        Spacer(Modifier.height(4.dp))
        Title(
            when {
                state.floor -> "Floor week"
                day == "fri" -> "Rest day"
                else -> "Today"
            }
        )
        Sub(
            if (state.floor) "Two sessions and the twelve. That's a pass."
            else "$weekDone of $target logged this week."
        )

        Spacer(Modifier.height(16.dp))

        Box(
            Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(Ink.surfaceHigh)
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth((weekDone.toFloat() / target).coerceIn(0.02f, 1f))
                    .clip(RoundedCornerShape(4.dp))
                    .background(Limes)
            )
        }

        Spacer(Modifier.height(20.dp))

        if (sessions.isNotEmpty()) {
            Hero(
                title = Program.names[sessions.first()] ?: "",
                subtitle = if (sessions.first() == "A" || sessions.first() == "B")
                    "${Program.blocks.getValue(state.block).tag} · timers and callouts, follow along"
                else "Follow along, timers included",
                kicker = "Next up · ${dayNames[day]}",
                onClick = { vm.start(sessions.first()) }
            ) { Cta("Start session") { vm.start(sessions.first()) } }
        } else {
            Hero(
                title = "Rest",
                subtitle = "Sleep is a session. Seven hours minimum.",
                kicker = "Recovery",
                brush = Cool
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Ink.bg.copy(alpha = .55f))
                        .clickable { vm.setDay("mon") }
                        .padding(vertical = 15.dp),
                    contentAlignment = Alignment.Center
                ) { Text("Show me Monday", fontSize = 14.sp, color = Ink.text) }
            }
        }

        SectionHead("Daily twelve", if (feetDone) "done" else null)
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Ink.surface)
                .clickable { vm.start("feet") }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (feetDone) Ink.lime else Ink.amber),
                contentAlignment = Alignment.Center
            ) {
                Text(if (feetDone) "✓" else "12", fontWeight = FontWeight.Bold, color = Ink.onAccent)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("Feet on concrete", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text("6 min barefoot · 6 min in shoes", fontSize = 12.sp, color = Ink.muted)
            }
            Text(if (feetDone) "again" else "start", fontSize = 12.sp, color = Ink.amber)
        }

        SectionHead("The week")
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(6.dp)) {
            dayKeys.forEach { d ->
                val has = vm.sessionsFor(d).isNotEmpty()
                val sel = d == day
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (sel) Ink.amber else Ink.surface)
                        .clickable { vm.setDay(d) }
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        dayNames[d]?.take(1) ?: "", fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp, color = if (sel) Ink.onAccent else Ink.muted
                    )
                    Spacer(Modifier.height(6.dp))
                    Box(
                        Modifier.size(5.dp).clip(RoundedCornerShape(50)).background(
                            when {
                                sel -> Ink.onAccent
                                has -> Ink.amber
                                else -> Ink.stroke
                            }
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(10.dp)) {
            StatTile("$weekDone", "logged", Modifier.weight(1f))
            StatTile("${state.logs.count { it.key == "feet" }}", "feet", Modifier.weight(1f))
            StatTile(
                if (state.floor) "FLOOR" else "FULL", "mode", Modifier.weight(1f),
                tint = if (state.floor) Ink.steel else Ink.lime
            )
        }

        Spacer(Modifier.height(10.dp))
        GhostCta(if (state.floor) "Back to normal week" else "Switch to floor week") { vm.toggleFloor() }

        SectionHead("Awareness")
        Sheet {
            Text("Two minutes, whenever you're outside.", fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))
            Text(
                "Count the exits — two minimum. Note the nearest shutter or gate. Read the crowd temperature. Note which side of the street has walls. One deliberate backward glance per walk.",
                fontSize = 12.sp, lineHeight = 18.sp, color = Ink.muted
            )
            Spacer(Modifier.height(12.dp))
            Text("At 3 m, decide. At 4:1, leave.", fontFamily = FontFamily.Monospace,
                fontSize = 12.sp, color = Ink.amber)
        }
    }
}
