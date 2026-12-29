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
import ai.venice.legionsix.data.AppState
import ai.venice.legionsix.data.Content

@Composable
fun GatesScreen(vm: AppViewModel, state: AppState) {
    ScreenColumn {
        Spacer(Modifier.height(4.dp))
        Title("Gates")
        Sub("Nine tests. None of them gym tests.")
        Spacer(Modifier.height(16.dp))

        Content.gates.filter { it.block == state.block }.forEach { g ->
            val checked = state.gates[g.n] ?: emptyList()
            val done = checked.count { it }
            val passed = done == g.items.size
            val frac = done.toFloat() / g.items.size

            Sheet(accent = passed) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Kicker(if (passed) "passed" else "gate ${g.n}", if (passed) Ink.lime else Ink.amber)
                        Spacer(Modifier.height(4.dp))
                        Text(g.title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Text("$done/${g.items.size}", fontFamily = FontFamily.Monospace,
                        fontSize = 18.sp, color = if (passed) Ink.lime else Ink.muted)
                }
                Spacer(Modifier.height(12.dp))
                Box(
                    Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                        .background(Ink.surfaceHigh)
                ) {
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(frac.coerceAtLeast(0.01f))
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (passed) Ink.lime else Ink.amber)
                    )
                }
                Spacer(Modifier.height(6.dp))
                g.items.forEachIndexed { i, item ->
                    val on = checked.getOrNull(i) == true
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { vm.toggleGate(g.n, i) }
                            .padding(vertical = 9.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            Modifier
                                .size(20.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (on) Ink.lime else Ink.surfaceHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            if (on) Text("✓", fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                color = Color(0xFF141005))
                        }
                        Spacer(Modifier.width(11.dp))
                        Text(item, fontSize = 13.sp, lineHeight = 18.sp,
                            color = if (on) Ink.muted else Ink.text)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
