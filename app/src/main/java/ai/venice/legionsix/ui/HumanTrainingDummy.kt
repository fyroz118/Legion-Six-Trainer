package ai.venice.legionsix.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.venice.legionsix.data.Kind
import ai.venice.legionsix.data.Step
import io.github.sceneview.SceneStage
import io.github.sceneview.SceneView
import io.github.sceneview.rememberCameraManipulator
import io.github.sceneview.rememberModelInstance

private const val HUMAN_MODEL = "models/human-muscle-rig.male.glb"

private fun trainingMode(step: Step): String {
    val t = (step.title + " " + step.detail + " " + step.label.orEmpty()).lowercase()
    return when {
        step.kind == Kind.REST -> "RECOVER"
        listOf("push-up", "pushup", "press-up").any { t.contains(it) } -> "PUSH_UP"
        t.contains("side plank") -> "SIDE_PLANK"
        t.contains("plank") || t.contains("brace") || t.contains("hold") -> "PLANK"
        t.contains("dead bug") || t.contains("chin tuck") || t.contains("neck isometric") -> "DEAD_BUG"
        t.contains("bridge") -> "BRIDGE"
        t.contains("lunge") || t.contains("split squat") -> "LUNGE"
        t.contains("squat") || t.contains("stand-up") || t.contains("pistol") -> "SQUAT"
        t.contains("deadlift") || t.contains("rdl") || t.contains("hinge") -> "HIP_HINGE"
        t.contains("row") || t.contains("pummell") -> "ROW"
        t.contains("pull-up") || t.contains("chin-up") || t.contains("hang") -> "PULL"
        t.contains("carry") || t.contains("ruck") || t.contains("suitcase") -> "CARRY"
        t.contains("calf raise") -> "CALF_RAISE"
        t.contains("jumping jack") -> "JUMPING_JACK"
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
    val isRest = step.kind == Kind.REST

    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(Ink.surface).padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.fillMaxWidth().height(230.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF10151B))
        ) {
            // SceneStage.Studio supplies a visible background, studio lighting,
            // ground shadow and automatic camera framing. The 2.x scene used
            // an unlit black viewport and a manually positioned camera.
            SceneView(
                modifier = Modifier.fillMaxWidth().height(230.dp),
                stage = SceneStage.Studio,
                cameraManipulator = rememberCameraManipulator()
            ) {
                rememberModelInstance(modelLoader, HUMAN_MODEL)?.let { instance ->
                    ModelNode(
                        modelInstance = instance,
                        scaleToUnits = 1.78f,
                        autoAnimate = true
                    )
                }
            }
        }
        Text(
            "RIGGED HUMAN ANATOMY · 118-JOINT SKELETON",
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            letterSpacing = 1.1.sp,
            color = Ink.amber
        )
        Text(
            when {
                isRest -> "Rest position"
                paused -> "3D model · workout paused"
                else -> "3D anatomy · built-in model animation"
            },
            fontSize = 10.sp,
            color = Ink.muted
        )
        Text(
            "Exercise-specific motion mapping is not yet verified.",
            fontSize = 9.sp,
            color = Ink.muted
        )
        Text(
            "Model: human-muscle-rig © 2026 Robin Neubauer · CC BY 4.0",
            fontSize = 8.sp,
            color = Ink.muted
        )
    }
}
