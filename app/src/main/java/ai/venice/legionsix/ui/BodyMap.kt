package ai.venice.legionsix.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.venice.legionsix.data.Target

private val frontCoords = mapOf(
    "Eyes" to (0.470f to 0.062f), "Brow ridge" to (0.545f to 0.052f),
    "Nose" to (0.500f to 0.075f), "Jaw point" to (0.575f to 0.088f),
    "Throat / larynx" to (0.500f to 0.125f), "Jaw angle" to (0.585f to 0.097f),
    "Temple" to (0.605f to 0.070f), "Erb's point" to (0.635f to 0.155f),
    "Clavicle" to (0.415f to 0.165f), "Solar plexus" to (0.500f to 0.245f),
    "Liver" to (0.575f to 0.275f), "Spleen" to (0.425f to 0.275f),
    "Groin" to (0.500f to 0.505f), "Knee" to (0.430f to 0.700f),
    "Common peroneal" to (0.425f to 0.740f), "Shin" to (0.430f to 0.800f),
    "Biceps" to (0.285f to 0.245f), "Forearm / wrist" to (0.260f to 0.440f),
    "Fingers" to (0.252f to 0.545f), "Instep" to (0.430f to 0.955f)
)

private val backCoords = mapOf(
    "Occiput" to (0.500f to 0.035f), "Cervical spine" to (0.500f to 0.115f),
    "Ribs" to (0.575f to 0.265f), "Kidney / flank" to (0.565f to 0.325f),
    "Elbow" to (0.730f to 0.400f), "Vastus lateralis" to (0.585f to 0.640f)
)

fun tierColor(tier: String): Color = when (tier) {
    "FUNCTION" -> Ink.danger
    "STRUCTURE" -> Ink.steel
    else -> Ink.ash
}

@Composable
fun BodyChart(
    targets: List<Target>,
    filter: String,
    selected: String?,
    onPick: (Target) -> Unit
) {
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
        Figure("FRONT", frontCoords, targets, filter, selected, onPick, Modifier.weight(1f))
        Figure("BACK", backCoords, targets, filter, selected, onPick, Modifier.weight(1f))
    }
}

@Composable
private fun Figure(
    caption: String,
    coords: Map<String, Pair<Float, Float>>,
    targets: List<Target>,
    filter: String,
    selected: String?,
    onPick: (Target) -> Unit,
    modifier: Modifier = Modifier
) {
    val points = targets.filter { coords.containsKey(it.name) }
    Column(modifier) {
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .aspectRatio(0.62f)
                .clip(RoundedCornerShape(18.dp))
                .background(Ink.surface)
        ) {
            val w = maxWidth
            val h = maxHeight
            Canvas(Modifier.fillMaxSize()) { silhouette() }
            points.forEach { t ->
                val (fx, fy) = coords.getValue(t.name)
                val dim = filter != "ALL" && t.tier != filter
                Box(
                    Modifier
                        .offset(x = w * fx - 11.dp, y = h * fy - 11.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (dim) Ink.surfaceHigh else tierColor(t.tier))
                        .border(1.dp, if (selected == t.name) Ink.text else Color.Transparent, CircleShape)
                        .clickable { onPick(t) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "${t.n}", fontFamily = FontFamily.Monospace, fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (dim) Ink.ash else Ink.onAccent
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(caption, fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = Ink.muted)
    }
}

private fun DrawScope.silhouette() {
    val w = size.width
    val h = size.height
    val fill = Color(0xFF1B1F24)

    fun limb(width: Float, vararg pts: Pair<Float, Float>) {
        val path = Path().apply {
            pts.forEachIndexed { i, (x, y) ->
                if (i == 0) moveTo(x * w, y * h) else lineTo(x * w, y * h)
            }
        }
        drawPath(path, fill, style = Stroke(width * w, cap = StrokeCap.Round))
    }

    limb(0.055f, 0.500f to 0.130f, 0.500f to 0.200f)
    limb(0.070f, 0.340f to 0.205f, 0.285f to 0.330f, 0.262f to 0.460f, 0.255f to 0.545f)
    limb(0.070f, 0.660f to 0.205f, 0.715f to 0.330f, 0.738f to 0.460f, 0.745f to 0.545f)
    limb(0.090f, 0.435f to 0.540f, 0.428f to 0.720f, 0.432f to 0.890f, 0.436f to 0.975f)
    limb(0.090f, 0.565f to 0.540f, 0.572f to 0.720f, 0.568f to 0.890f, 0.564f to 0.975f)

    drawOval(fill, topLeft = Offset(w * 0.428f, 0f), size = Size(w * 0.144f, h * 0.115f))

    val torso = Path().apply {
        moveTo(0.360f * w, 0.190f * h)
        quadraticBezierTo(0.305f * w, 0.200f * h, 0.318f * w, 0.285f * h)
        lineTo(0.342f * w, 0.405f * h)
        lineTo(0.352f * w, 0.520f * h)
        lineTo(0.648f * w, 0.520f * h)
        lineTo(0.658f * w, 0.405f * h)
        lineTo(0.682f * w, 0.285f * h)
        quadraticBezierTo(0.695f * w, 0.200f * h, 0.640f * w, 0.190f * h)
        close()
    }
    drawPath(torso, fill)
}
