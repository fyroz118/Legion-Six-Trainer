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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.venice.legionsix.AppViewModel
import ai.venice.legionsix.data.*

@Composable
fun PlanScreen(vm: AppViewModel, state: AppState) {
    val blk = Program.blocks.getValue(state.block)

    ScreenColumn {
        Spacer(Modifier.height(4.dp))
        Title("Programme")
        Sub("Three blocks, twelve weeks each.")

        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
            (1..3).forEach { b ->
                Box(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (state.block == b) Ink.amber else Ink.surface)
                        .clickable { vm.setBlock(b) }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$b", fontFamily = FontFamily.Monospace, fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (state.block == b) Ink.onAccent else Ink.muted)
                        Text(Program.blocks.getValue(b).tag.uppercase(), fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp, color = if (state.block == b) Ink.onAccent else Ink.muted)
                    }
                }
            }
        }

        SectionHead("Week")
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(5.dp)) {
            (1..12).forEach { w ->
                val sel = state.week == w
                Box(
                    Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (sel) Ink.amber else Ink.surface)
                        .clickable { vm.setWeek(w) },
                    contentAlignment = Alignment.Center
                ) {
                    Text("$w", fontFamily = FontFamily.Monospace, fontSize = 12.sp,
                        color = if (sel) Ink.onAccent else Ink.muted)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip("← week") { vm.setWeek(state.week - 1) }
            Chip(
                when (state.week) { 4, 8, 12 -> "GATE WEEK"; 5, 9 -> "DELOAD 60%"; else -> "NORMAL" },
                state.week in listOf(4, 8, 12, 5, 9), Ink.lime
            )
            Chip("week →") { vm.setWeek(state.week + 1) }
        }

        SectionHead("This week")
        dayKeys.forEach { d ->
            val s = vm.sessionsFor(d)
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = s.isNotEmpty()) { s.firstOrNull()?.let { vm.start(it) } }
                    .padding(vertical = 11.dp, horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(dayNames[d] ?: d, fontFamily = FontFamily.Monospace, fontSize = 11.sp,
                    modifier = Modifier.width(44.dp), color = Ink.muted)
                Text(
                    if (s.isEmpty()) "Rest" else Program.names[s.first()] ?: "",
                    Modifier.weight(1f), fontSize = 13.sp,
                    color = if (s.isEmpty()) Ink.muted else Ink.text
                )
                if (s.isNotEmpty()) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Ink.surfaceHigh)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) { Text("start", fontSize = 10.sp, color = Ink.amber) }
                }
            }
            Rule()
        }

        ExerciseList("Strength A", Program.slotsA, blk.a, state.week)
        ExerciseList("Strength B", Program.slotsB, blk.b, state.week)

        SectionHead("Settings")
        SettingRow("Saturday partner", if (state.partner) "yes" else "solo", state.partner) { vm.togglePartner() }
        SettingRow("Voice callouts", if (state.voice) "on" else "off", state.voice) { vm.toggleVoice() }
        SettingRow("Beeps and buzz", if (state.sound) "on" else "off", state.sound) { vm.toggleSound() }
        if (!state.partner) {
            Spacer(Modifier.height(10.dp))
            Sub(Content.solo.joinToString(" "))
        }

        SectionHead("Ten rules")
        Content.rules.forEachIndexed { i, r ->
            Row(Modifier.padding(vertical = 6.dp)) {
                Text("${i + 1}".padStart(2, '0'), fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp, color = Ink.amber, modifier = Modifier.width(28.dp))
                Text(r, fontSize = 12.sp, lineHeight = 18.sp, color = Ink.muted)
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SettingRow(title: String, value: String, on: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), Arrangement.SpaceBetween,
        Alignment.CenterVertically) {
        Text(title, fontSize = 14.sp)
        Chip(value, on) { onClick() }
    }
}

@Composable
private fun ExerciseList(title: String, slots: List<String>, table: Map<String, List<Presc>>, week: Int) {
    SectionHead(title)
    slots.forEachIndexed { i, slot ->
        val p = Program.pick(table.getValue(slot), week)
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Ink.surface)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "${i + 1}".padStart(2, '0'), fontFamily = FontFamily.Monospace, fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold, color = Ink.stroke, modifier = Modifier.width(40.dp)
            )
            Column(Modifier.weight(1f)) {
                Kicker(Program.slotNames[slot] ?: slot, Ink.amber)
                Spacer(Modifier.height(3.dp))
                Text(p.name, fontSize = 14.sp, lineHeight = 19.sp)
                Text(
                    "${p.sets} × " +
                        (if (p.timed) "${p.reps}s" else if (p.per != null) "${p.reps}/${p.per}" else "${p.reps}") +
                        (p.load?.let { " · $it" } ?: ""),
                    fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Ink.muted
                )
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
