package ai.venice.legionsix.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.venice.legionsix.AppViewModel
import ai.venice.legionsix.data.AppState
import ai.venice.legionsix.data.Program
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LogScreen(vm: AppViewModel, state: AppState) {
    var key by remember { mutableStateOf("A") }
    var rpe by remember { mutableStateOf(6f) }
    var note by remember { mutableStateOf("") }
    var open by remember { mutableStateOf(false) }
    val df = remember { SimpleDateFormat("dd MMM", Locale.getDefault()) }

    ScreenColumn {
        Spacer(Modifier.height(4.dp))
        Title("Log")
        Sub("One line per session. A record, not a diary.")

        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(10.dp)) {
            StatTile("${state.logs.size}", "sessions", Modifier.weight(1f))
            StatTile("${state.logs.count { it.key == "feet" }}", "feet", Modifier.weight(1f))
            StatTile(
                if (state.logs.isEmpty()) "0" else "${state.logs.sumOf { it.rpe } / state.logs.size}",
                "avg rpe", Modifier.weight(1f), Ink.lime
            )
        }

        SectionHead("New entry")
        Sheet {
            Box {
                GhostCta(Program.names[key] ?: key) { open = true }
                DropdownMenu(open, onDismissRequest = { open = false }) {
                    Program.names.forEach { (k, v) ->
                        DropdownMenuItem(text = { Text(v, fontSize = 13.sp) },
                            onClick = { key = k; open = false })
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Kicker("RPE ${rpe.toInt()} / 10", Ink.amber)
            Slider(value = rpe, onValueChange = { rpe = it }, valueRange = 1f..10f, steps = 8)
            OutlinedTextField(
                value = note, onValueChange = { note = it }, label = { Text("One note") },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
            )
            Spacer(Modifier.height(14.dp))
            Cta("Save line") { vm.addLog(key, rpe.toInt(), note.trim()); note = "" }
        }

        SectionHead("Record")
        if (state.logs.isEmpty()) Sub("Nothing yet.")
        state.logs.take(100).forEach { l ->
            Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.Top) {
                Text(df.format(Date(l.time)), fontFamily = FontFamily.Monospace, fontSize = 11.sp,
                    modifier = Modifier.width(56.dp), color = Ink.muted)
                Column(Modifier.weight(1f)) {
                    Text(l.name + if (l.floor) " · floor" else "", fontSize = 13.sp)
                    if (l.note.isNotBlank()) Text(l.note, fontSize = 11.sp, color = Ink.muted)
                }
                Box(
                    Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Ink.surfaceHigh)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) { Text("${l.rpe}", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Ink.amber) }
                TextButton(onClick = { vm.deleteLog(l.id) }) { Text("×", color = Ink.muted) }
            }
            Rule()
        }

        Spacer(Modifier.height(16.dp))
        GhostCta("Clear log") { vm.clearLogs() }
    }
}
