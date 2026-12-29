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

@Composable
fun HumanTrainingDummy(step: Step, paused: Boolean) {
    val title = step.title.lowercase()
    val isCombat = listOf("shadow", "guard", "footwork", "stance", "muay", "wrest", "clinch", "spar", "martial", "skill")
        .any { title.contains(it) } ||
        step.label.orEmpty().lowercase().let { it.contains("skill") || it.contains("feet") }

    val mode = when {
        title.contains("squat") || title.contains("stand-up") -> "SQUAT"
        title.contains("jump") || title.contains("jack") -> "JUMPING JACK"
        title.contains("run") || title.contains("march") || title.contains("walk") || title.contains("ruck") -> "MARCH / RUN"
        isCombat -> "GUARD + FOOTWORK"
        step.kind == Kind.REST -> "RECOVER"
        else -> "MOVEMENT DEMO"
    }

    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(Ink.surface).padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnatomicalTrainingModel(
            mode = mode,
            paused = paused || step.kind != Kind.WORK,
            modifier = Modifier.fillMaxWidth().height(190.dp)
        )
        Text(
            mode,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            letterSpacing = 1.5.sp,
            color = Ink.amber
        )
        Text(
            when {
                paused -> "PAUSED — hold position"
                step.kind == Kind.REST -> "Breathe and recover"
                isCombat -> "Controlled, non-contact movement"
                else -> "3D anatomical movement guide"
            },
            fontSize = 11.sp,
            color = Ink.muted
        )
    }
}
