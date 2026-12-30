package ai.venice.legionsix.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MapScreen() {
    ScreenColumn {
        Spacer(Modifier.height(4.dp))
        Title("Movement & combinations")
        Sub("A non-contact reference for the timed skill rounds.")

        Spacer(Modifier.height(14.dp))
        Hero(
            title = "Balance. Move. Reset.",
            subtitle = "Practise in open space or on a heavy bag. The goal is repeatable movement, not impact.",
            kicker = "Skill standard",
            brush = Ember
        )

        SectionHead("Timed combinations")
        val combos = listOf(
            "01 · Jab — cross — reset" to "Lead straight, rear straight, return both hands to guard, pause and reset your feet.",
            "02 · Jab — cross — lead hook — reset" to "Add a compact lead hook through a comfortable range. Keep the movement controlled and avoid over-rotation.",
            "03 · Jab — step out — cross — reset" to "Take a small balanced angle step between the two straight punches, then recover your stance.",
            "04 · Double jab — cross — exit step" to "Two light lead-hand straights, one rear straight, then step away and reset."
        )
        combos.forEach { (name, description) ->
            Sheet {
                Text(name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(5.dp))
                Text(description, fontSize = 12.sp, lineHeight = 18.sp, color = Ink.muted)
                Spacer(Modifier.height(5.dp))
                Text("Timer: 90 seconds", fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp, color = Ink.amber)
            }
            Spacer(Modifier.height(8.dp))
        }

        SectionHead("Footwork sequence")
        Sheet {
            listOf(
                "Forward and backward steps — short, quiet steps; keep balance.",
                "Lateral movement — step, bring the trailing foot with you, regain stance.",
                "Angle step — move diagonally, then re-establish a comfortable base.",
                "Exit and reset — create space, look around, and return to neutral posture."
            ).forEachIndexed { index, line ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text("${index + 1}.", fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp, color = Ink.amber, modifier = Modifier.weight(0.12f))
                    Text(line, fontSize = 12.sp, lineHeight = 17.sp,
                        color = Ink.muted, modifier = Modifier.weight(0.88f))
                }
            }
        }

        SectionHead("Wrestling movement")
        Sheet {
            Text(
                "Solo stance movement only: maintain a comfortable athletic base, practise short forward, backward and lateral steps, add controlled level changes, and reset. Partner takedowns, throws and live grappling belong in a coached class with mats.",
                fontSize = 12.sp, lineHeight = 18.sp, color = Ink.muted
            )
        }

        SectionHead("Weekly skill progression")
        Sheet {
            val progression = listOf(
                "Weeks 1, 3, 5 — boxing stance, straight-punch shadowboxing, balance and guard recovery.",
                "Weeks 2, 4, 6 — solo wrestling stance, controlled level changes and short directional steps.",
                "Weeks 7, 9, 11 — boxing footwork with controlled angle steps and varied shadowboxing.",
                "Weeks 8, 10, 12 — solo wrestling stance transitions, lateral movement and stable level changes."
            )
            progression.forEach { line ->
                Text(line, fontSize = 12.sp, lineHeight = 18.sp, color = Ink.muted)
                Spacer(Modifier.height(6.dp))
            }
            Text("Each skill session uses four 90-second non-contact rounds with 30-second resets, followed by movement practice and cooldown.", fontSize = 12.sp, lineHeight = 18.sp)
        }

        SectionHead("Pressure-day library")
        Sheet {
            val drills = listOf(
                "Conditioning circuit: wall sit, controlled floor-to-stand, moderate carry, supported hang and low step-downs; three rounds with recovery.",
                "Intervals: eight controlled 20-second uphill walks or gentle stair efforts, with easy recovery.",
                "Coordination: soft reaction-ball toss and catch in a clear space.",
                "Awareness: familiar, public, well-lit route walk; identify exits and safe public places.",
                "Scenario practice: calm voice, neutral posture, concise boundary, route choice and early disengagement.",
                "Assessment: non-contact movement rounds, awareness walk and verbal de-escalation rehearsal."
            )
            drills.forEach { line ->
                Text("• $line", fontSize = 12.sp, lineHeight = 18.sp, color = Ink.muted)
                Spacer(Modifier.height(6.dp))
            }
        }

        SectionHead("Session rules")
        Sheet {
            Text(
                "Use open space or a heavy bag. Do not practise combinations on another person. Keep the pace controlled, maintain balance, and stop if you develop pain, dizziness or loss of coordination.",
                fontSize = 12.sp, lineHeight = 18.sp, color = Ink.muted
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}
