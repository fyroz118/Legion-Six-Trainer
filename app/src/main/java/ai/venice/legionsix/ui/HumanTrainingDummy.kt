package ai.venice.legionsix.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.venice.legionsix.data.Kind
import ai.venice.legionsix.data.Step

private data class Cue(val heading: String, val body: String)

private fun cueFor(step: Step): Cue {
    val text = (step.title + " " + step.detail + " " + step.label.orEmpty()).lowercase()
    return when {
        step.kind == Kind.REST -> Cue("RECOVERY", "Relax your shoulders and hands. Breathe slowly. Use the remaining time to reset your posture and prepare for the next set.")
        step.kind == Kind.NOTE -> Cue("SESSION BRIEF", step.detail.ifBlank { "Read the instruction, prepare your space, then continue when ready." })
        "push-up" in text || "pushup" in text -> Cue("PUSH-UP", "Hands just outside shoulder width. Keep head, ribs and hips in one line. Lower under control, press the floor away, and stop before your lower back sags.")
        "squat" in text || "lunge" in text -> Cue("LOWER BODY", "Keep the whole foot grounded. Sit between the hips, track the knees in line with the toes, and stand smoothly without bouncing.")
        "rdl" in text || "deadlift" in text || "hinge" in text || "bridge" in text -> Cue("HIP HINGE", "Move from the hips while keeping the spine neutral. Keep the load close, brace gently, and finish by standing tall rather than leaning backwards.")
        "row" in text || "pull-up" in text || "hang" in text -> Cue("PULL", "Start with controlled shoulders. Pull without swinging, pause briefly, then lower with control. Use assistance if you cannot maintain a steady range.")
        "plank" in text || "dead bug" in text || "brace" in text || "suitcase" in text -> Cue("TRUNK CONTROL", "Breathe behind a lightly braced abdomen. Keep the pelvis steady and avoid twisting or arching as the limbs move.")
        "carry" in text || "ruck" in text -> Cue("CARRY / RUCK", "Walk at a sustainable pace. Keep the load close, shoulders level, eyes forward and steps quiet. Reduce the load if posture changes.")
        "calf" in text || "foot" in text || "barefoot" in text -> Cue("FOOT & ANKLE", "Move slowly through a comfortable range. Keep pressure distributed across the foot and use a stable support when balance is uncertain.")
        "shadow" in text || "combo" in text || "muay" in text || "boxing" in text || "stance" in text || "footwork" in text -> Cue("NON-CONTACT COMBAT-SPORT DRILL", "Work in open space or on a bag. Keep the hands relaxed near the cheeks, chin neutral and elbows comfortable. Perform the listed sequence in the air, return to stance after each repetition, and prioritise balance and control over speed.")
        "wrestling" in text || "movement" in text -> Cue("WRESTLING MOVEMENT", "Practise solo stance movement only: maintain a comfortable base, take short balanced steps, change direction smoothly and reset. No partner throws or forceful contact.")
        "run" in text || "jog" in text || "walk" in text || "march" in text -> Cue("AEROBIC", "Use a pace that allows full-sentence conversation. Keep steps quiet and relaxed. Slow down if you cannot speak comfortably.")
        "landing" in text || "step-off" in text -> Cue("LANDING MECHANICS", "Use a low stable step. Land softly with knees tracking over the feet, hold balance briefly, and reduce the height if the landing becomes noisy or unstable.")
        else -> Cue("MOVEMENT CUES", "Move deliberately and keep the range comfortable. Maintain steady breathing, controlled alignment and repeatable technique. Stop if sharp pain, dizziness or unusual symptoms occur.")
    }
}

@Composable
fun HumanTrainingDummy(step: Step, paused: Boolean) {
    val cue = cueFor(step)
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Ink.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("TEXT COACHING", fontFamily = FontFamily.Monospace, fontSize = 9.sp,
                letterSpacing = 1.2.sp, color = Ink.amber)
            Text(if (paused) "PAUSED" else "LIVE CUE", fontFamily = FontFamily.Monospace,
                fontSize = 9.sp, color = Ink.muted)
        }
        Text(cue.heading, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Ink.text)
        Text(cue.body, fontSize = 13.sp, lineHeight = 19.sp, color = Ink.muted)
        if (step.kind == Kind.WORK && step.label?.contains("combo", ignoreCase = true) == true) {
            Text("ROUND FORMAT", fontFamily = FontFamily.Monospace, fontSize = 9.sp,
                letterSpacing = 1.sp, color = Ink.amber)
            Text("Repeat the sequence smoothly for the full timer. Reset your stance between repetitions; do not rush the final seconds.",
                fontSize = 12.sp, lineHeight = 17.sp, color = Ink.text)
        }
    }
}
