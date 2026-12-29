package ai.venice.legionsix.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.venice.legionsix.data.Kind
import ai.venice.legionsix.data.Step
import kotlin.math.sin

@Composable
fun HumanTrainingDummy(step: Step, paused: Boolean) {
    val transition = rememberInfiniteTransition(label = "dummy")
    val motion by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dummy-motion"
    )
    val phase = if (paused || step.kind != Kind.WORK) 0.5f else motion
    val title = step.title.lowercase()
    val isCombat = listOf("shadow", "guard", "footwork", "stance", "muay", "wrest", "clinch", "spar", "martial", "skill").any { title.contains(it) } ||
        step.label.orEmpty().lowercase().let { it.contains("skill") || it.contains("feet") }
    val mode = when {
        title.contains("push-up") || title.contains("push up") || title.contains("plank") -> "PLANK / PUSH"
        title.contains("squat") || title.contains("stand-up") -> "SQUAT"
        title.contains("jump") || title.contains("jack") -> "JUMPING JACK"
        title.contains("run") || title.contains("march") || title.contains("walk") || title.contains("ruck") -> "MARCH / RUN"
        isCombat -> "GUARD + FOOTWORK"
        step.kind == Kind.REST -> "RECOVER"
        else -> "MOVEMENT DEMO"
    }

    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Ink.surface).padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(Modifier.fillMaxWidth().height(176.dp)) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val bounce = if (paused || step.kind != Kind.WORK) 0f else sin(phase * Math.PI * 2).toFloat()
            val spread = if (mode == "JUMPING JACK") (0.18f + 0.12f * phase) else if (isCombat) 0.10f else 0.055f
            val squat = if (mode == "SQUAT") (0.18f * phase) else 0f
            val hip = Offset(cx, h * (0.59f + squat - bounce * 0.018f))
            val shoulder = Offset(cx, h * (0.34f + squat - bounce * 0.018f))
            val head = Offset(cx, h * (0.20f + squat - bounce * 0.018f))
            val shoulderX = w * 0.105f
            val hipX = w * spread
            val limb = w * 0.012f
            val color = Heat
            val muted = Ink.muted

            fun line(a: Offset, b: Offset, width: Float = limb) {
                drawLine(color, a, b, width, cap = StrokeCap.Round)
            }
            fun joint(p: Offset, r: Float = w * 0.018f) {
                drawCircle(color, r, p)
            }

            // Upright mannequin with exercise-specific limb motion.
            drawCircle(color, w * 0.045f, head)
            line(Offset(cx, head.y + w * 0.05f), shoulder)
            line(shoulder, hip, w * 0.018f)

            val armSwing = bounce * w * 0.07f
            val combatArm = isCombat
            val leftElbow = if (combatArm) Offset(cx - shoulderX * 0.55f, shoulder.y + h * 0.02f) else Offset(cx - shoulderX - armSwing, shoulder.y + h * 0.11f)
            val rightElbow = if (combatArm) Offset(cx + shoulderX * 0.55f, shoulder.y + h * 0.02f) else Offset(cx + shoulderX + armSwing, shoulder.y + h * 0.11f)
            val leftHand = if (combatArm) Offset(cx - shoulderX * 0.35f, shoulder.y - h * 0.055f) else Offset(cx - shoulderX - armSwing * 1.3f, shoulder.y + h * 0.23f)
            val rightHand = if (combatArm) Offset(cx + shoulderX * 0.35f, shoulder.y - h * 0.055f) else Offset(cx + shoulderX + armSwing * 1.3f, shoulder.y + h * 0.23f)

            line(Offset(cx - shoulderX, shoulder.y), leftElbow)
            line(leftElbow, leftHand)
            line(Offset(cx + shoulderX, shoulder.y), rightElbow)
            line(rightElbow, rightHand)
            joint(leftElbow); joint(rightElbow); joint(leftHand, w * 0.014f); joint(rightHand, w * 0.014f)

            val stepShift = if (isCombat) bounce * w * 0.035f else 0f
            val leftKnee = Offset(cx - hipX - stepShift, hip.y + h * 0.13f)
            val rightKnee = Offset(cx + hipX + stepShift, hip.y + h * 0.13f)
            val leftFoot = Offset(cx - hipX - stepShift * 1.4f, h * 0.94f)
            val rightFoot = Offset(cx + hipX + stepShift * 1.4f, h * 0.94f)
            line(Offset(cx - w * 0.025f, hip.y), leftKnee)
            line(leftKnee, leftFoot)
            line(Offset(cx + w * 0.025f, hip.y), rightKnee)
            line(rightKnee, rightFoot)
            joint(leftKnee); joint(rightKnee)
            drawLine(muted.copy(alpha = 0.55f), Offset(w * 0.18f, h * 0.965f), Offset(w * 0.82f, h * 0.965f), w * 0.006f, cap = StrokeCap.Round)
        }
        Text(mode, fontFamily = FontFamily.Monospace, fontSize = 10.sp, letterSpacing = 1.5.sp, color = Ink.amber)
        Text(
            when {
                paused -> "PAUSED — hold position"
                step.kind == Kind.REST -> "Breathe and recover"
                isCombat -> "Controlled, non-contact movement"
                else -> "Animated movement guide"
            },
            fontSize = 11.sp, color = Ink.muted
        )
    }
}
