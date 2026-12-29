package ai.venice.legionsix.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.venice.legionsix.data.Kind
import ai.venice.legionsix.data.Step

private fun trainingMode(step: Step): String {
    val t = (step.title + " " + step.detail + " " + step.label.orEmpty()).lowercase()
    return when {
        step.kind == Kind.REST -> "RECOVER"
        listOf("push-up", "pushup", "press-up").any { t.contains(it) } -> "PUSH_UP"
        t.contains("side plank") -> "SIDE_PLANK"
        t.contains("plank") || t.contains("brace") || t.contains("hold") -> "PLANK"
        t.contains("dead bug") || t.contains("chin tuck") || t.contains("neck isometric") -> "DEAD_BUG"
        t.contains("bridge") -> "BRIDGE"
        t.contains("squat") || t.contains("stand-up") || t.contains("pistol") -> "SQUAT"
        t.contains("lunge") || t.contains("split squat") -> "LUNGE"
        t.contains("deadlift") || t.contains("rdl") || t.contains("hinge") -> "HIP_HINGE"
        t.contains("row") || t.contains("pummell") -> "ROW"
        t.contains("pull-up") || t.contains("hang") -> "PULL"
        t.contains("carry") || t.contains("ruck") || t.contains("suitcase") -> "CARRY"
        t.contains("calf raise") -> "CALF_RAISE"
        t.contains("run") || t.contains("jog") || t.contains("walk") || t.contains("march") -> "RUN"
        t.contains("landing") || t.contains("step-off") -> "LANDING"
        t.contains("shadow") || t.contains("stance") || t.contains("footwork") ||
            t.contains("muay") || t.contains("wrestling") || t.contains("lathi") ||
            t.contains("guard") || t.contains("distance step") -> "GUARD_FOOTWORK"
        else -> "GENERAL_MOVEMENT"
    }
}

@Composable
fun HumanTrainingDummy(step: Step, paused: Boolean) {
    val mode = trainingMode(step)
    val isCombat = mode == "GUARD_FOOTWORK"
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(Ink.surface).padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnatomicalTrainingModel(
            mode = mode,
            paused = paused || step.kind != Kind.WORK,
            modifier = Modifier.fillMaxWidth().height(220.dp)
        )
        Text(mode.replace('_', ' '), fontFamily = FontFamily.Monospace,
            fontSize = 10.sp, letterSpacing = 1.5.sp, color = Ink.amber)
        Text(
            when {
                paused -> "PAUSED — hold position"
                step.kind == Kind.REST -> "Breathe and recover"
                isCombat -> "Non-contact stance and footwork demonstration"
                else -> "3D movement demonstration · follow the exercise title"
            },
            fontSize = 11.sp, color = Ink.muted
        )
    }
}
