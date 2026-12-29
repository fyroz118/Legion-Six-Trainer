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
