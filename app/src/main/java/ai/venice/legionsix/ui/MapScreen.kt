package ai.venice.legionsix.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.venice.legionsix.data.Content
import ai.venice.legionsix.data.Target

@Composable
fun MapScreen() {
    var filter by remember { mutableStateOf("ALL") }
    var picked by remember { mutableStateOf<Target?>(null) }

    ScreenColumn {
        Spacer(Modifier.height(4.dp))
        Title("Target map")
        Sub("Separate function from pain.")

        Spacer(Modifier.height(14.dp))
        Hero(
            title = "Pain buys space.\nFunction ends it.",
            subtitle = "Commit to three — opening, real, insurance.",
            kicker = "The one principle",
            brush = Ember
        )

        Spacer(Modifier.height(14.dp))
        BodyChart(Content.targets, filter, picked?.name) { picked = it }

        picked?.let { t ->
            Spacer(Modifier.height(12.dp))
            Sheet(accent = true) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    Text(t.name, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text("%02d".format(t.n), fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = tierColor(t.tier))
                }
                Spacer(Modifier.height(4.dp))
                Text(t.tier, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = tierColor(t.tier))
                Spacer(Modifier.height(6.dp))
                Text(t.note, fontSize = 13.sp, lineHeight = 19.sp, color = Ink.muted)
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("ALL", "FUNCTION", "STRUCTURE", "PAIN").forEach { f ->
                Chip(
                    f, filter == f,
                    when (f) {
                        "FUNCTION" -> Ink.danger
                        "STRUCTURE" -> Ink.steel
                        "PAIN" -> Ink.ash
                        else -> Ink.amber
                    }
                ) { filter = f }
            }
        }

        Spacer(Modifier.height(14.dp))

        Content.targets.filter { filter == "ALL" || it.tier == filter }.forEach { t ->
            val bar = tierColor(t.tier)
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { picked = t }
            ) {
                Box(
                    Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(2.dp))
                        .background(bar)
                )
                Column(
                    Modifier
                        .weight(1f)
                        .padding(start = 8.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Ink.surface)
                        .padding(14.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Text(t.name, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Text("%02d".format(t.n), fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = bar)
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(t.note, fontSize = 12.sp, lineHeight = 17.sp, color = Ink.muted)
                }
            }
        }

        SectionHead("Five drills")
        Sheet {
            listOf(
                "Call-out — partner calls the name, you hit it.",
                "Number drill — 1–12, no thinking time.",
                "Eyes closed — you hit, they tell you what you actually hit.",
                "Three-hit bursts — opening, real, insurance.",
                "Hands-up rule — non-hitting hand stays high or the rep doesn't count."
            ).forEachIndexed { i, d ->
                Row(Modifier.padding(vertical = 5.dp)) {
                    Text("${i + 1}", fontFamily = FontFamily.Monospace, fontSize = 11.sp,
                        color = Ink.amber, modifier = Modifier.width(24.dp))
                    Text(d, fontSize = 12.sp, lineHeight = 17.sp, color = Ink.muted)
                }
            }
        }

        SectionHead("Overrated")
        Sheet {
            Text(
                "Forehead punches. High kicks. Baton to the shoulder. Body shots into a big man's abs. Knife slashes to the torso. One-shot stops.",
                fontSize = 12.sp, lineHeight = 18.sp, color = Ink.muted
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}
