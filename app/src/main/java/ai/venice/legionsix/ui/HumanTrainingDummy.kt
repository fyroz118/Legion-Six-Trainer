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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.venice.legionsix.data.Kind
import ai.venice.legionsix.data.Step
import io.github.sceneview.Scene
import io.github.sceneview.math.Position
import io.github.sceneview.node.ModelNode
import io.github.sceneview.rememberCameraManipulator
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberNode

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

/*
 * The model is a real skinned anatomical mesh with 118 joints and separate
 * muscle, bone, tendon and fascia structures. Only exact clips shipped by the
 * model are selected; unsupported exercises remain a neutral anatomical view
 * rather than being shown with a misleading animation.
 */
private fun clipFor(mode: String): String? = when (mode) {
    "PUSH_UP" -> "push_up"
    "PLANK" -> "push_up" // Its first frame is the plank start position; hold it.
    "SQUAT" -> "squat"
    "PULL" -> "chin_up"
    "DEAD_BUG" -> "crunch" // Nearest available floor-core clip; caption identifies the clip.
    "JUMPING_JACK" -> "jumping_jack"
    else -> null
}

@Composable
fun HumanTrainingDummy(step: Step, paused: Boolean) {
    val mode = trainingMode(step)
    val isRest = step.kind == Kind.REST
    val clipName = clipFor(mode)
    val holdAtStart = mode == "PLANK"
    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)

    val targetNode = rememberNode(engine) {
        position = Position(y = 0.90f)
    }
    val cameraNode = rememberCameraNode(engine) {
        position = Position(z = 3.55f)
        lookAt(targetNode)
        targetNode.addChildNode(this)
    }
    val modelNode = rememberNode(engine) {
        ModelNode(
            modelInstance = modelLoader.createModelInstance(assetFileLocation = HUMAN_MODEL),
            autoAnimate = false,
            scaleToUnits = 1.78f,
            centerOrigin = Position(y = -1.0f)
        )
    }

    var activeClip by remember(modelNode) { mutableStateOf<String?>(null) }

    LaunchedEffect(modelNode, clipName, paused, holdAtStart, isRest) {
        val nextClip = if (isRest) null else clipName
        if (activeClip != nextClip) {
            activeClip?.let { modelNode.stopAnimation(it) }
            activeClip = nextClip
            if (nextClip != null) {
                modelNode.playAnimation(
                    nextClip,
                    speed = if (paused || holdAtStart) 0f else 1f,
                    loop = true
                )
            }
        } else if (nextClip != null) {
            modelNode.setAnimationSpeed(
                nextClip,
                speed = if (paused || holdAtStart) 0f else 1f
            )
        }
    }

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
            Scene(
                modifier = Modifier.fillMaxWidth().height(230.dp),
                engine = engine,
                modelLoader = modelLoader,
                cameraNode = cameraNode,
                cameraManipulator = rememberCameraManipulator(
                    orbitHomePosition = cameraNode.worldPosition,
                    targetPosition = targetNode.worldPosition
                ),
                childNodes = listOf(targetNode, modelNode)
            )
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
                clipName == null -> "Anatomical model · no exact motion clip for this exercise"
                mode == "DEAD_BUG" -> "Closest available clip: crunch · not a dead-bug demonstration"
                mode == "PLANK" -> "Plank start pose held"
                paused -> "Animation paused"
                else -> "Motion clip: $clipName"
            },
            fontSize = 10.sp,
            color = Ink.muted
        )
        Text(
            "Model: human-muscle-rig © 2026 Robin Neubauer · CC BY 4.0",
            fontSize = 8.sp,
            color = Ink.muted
        )
    }
}
