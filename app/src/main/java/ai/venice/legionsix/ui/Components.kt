package ai.venice.legionsix.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        content = content
    )
}

@Composable
fun Kicker(text: String, color: Color = Ink.muted, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(), modifier,
        fontFamily = FontFamily.Monospace, fontSize = 10.sp,
        letterSpacing = 1.8.sp, color = color, fontWeight = FontWeight.Medium
    )
}

@Composable
fun Title(text: String) {
    Text(text, fontSize = 32.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
fun Sub(text: String) {
    Text(text, fontSize = 13.sp, lineHeight = 19.sp, color = Ink.muted)
}

@Composable
fun Sheet(
    modifier: Modifier = Modifier,
    accent: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Ink.surface,
        border = BorderStroke(1.dp, if (accent) Ink.amber.copy(alpha = .5f) else Ink.stroke)
    ) {
        Column(Modifier.padding(18.dp), content = content)
    }
}

@Composable
fun Hero(
    title: String,
    subtitle: String,
    kicker: String,
    brush: Brush = Heat,
    onClick: (() -> Unit)? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null
) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(brush)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(20.dp)
    ) {
        Column {
            Text(
                kicker.uppercase(), fontFamily = FontFamily.Monospace, fontSize = 10.sp,
                letterSpacing = 2.sp, color = Color(0xFF1A1206)
            )
            Spacer(Modifier.height(10.dp))
            Text(title, fontSize = 29.sp, lineHeight = 31.sp, fontWeight = FontWeight.SemiBold,
                color = Color(0xFF16110A))
            Spacer(Modifier.height(6.dp))
            Text(subtitle, fontSize = 13.sp, lineHeight = 18.sp, color = Color(0xFF2A2010))
            if (content != null) {
                Spacer(Modifier.height(16.dp))
                content()
            }
        }
    }
}

@Composable
fun Ring(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 240.dp,
    stroke: Dp = 10.dp,
    color: Color = Ink.amber,
    content: @Composable BoxScope.() -> Unit
) {
    val anim by animateFloatAsState(progress.coerceIn(0f, 1f), tween(500), label = "ring")
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = stroke.toPx()
            val inset = w / 2
            val arcSize = Size(this.size.width - w, this.size.height - w)
            drawArc(
                color = Ink.stroke, startAngle = 0f, sweepAngle = 360f, useCenter = false,
                topLeft = Offset(inset, inset), size = arcSize,
                style = Stroke(w, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(color.copy(alpha = .3f), color)),
                startAngle = -90f, sweepAngle = 360f * anim, useCenter = false,
                topLeft = Offset(inset, inset), size = arcSize,
                style = Stroke(w, cap = StrokeCap.Round)
            )
        }
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Chip(text: String, on: Boolean = false, color: Color = Ink.amber, onClick: (() -> Unit)? = null) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (on) color else Ink.surfaceHigh,
        border = BorderStroke(1.dp, if (on) color else Ink.stroke),
        onClick = { onClick?.invoke() },
        enabled = onClick != null
    ) {
        Text(
            text, Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
            fontFamily = FontFamily.Monospace, fontSize = 11.sp,
            color = if (on) Ink.onAccent else Ink.muted,
            fontWeight = if (on) FontWeight.Medium else FontWeight.Normal
        )
    }
}

@Composable
fun StatTile(value: String, caption: String, modifier: Modifier = Modifier, tint: Color = Ink.amber) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Ink.surface)
            .border(1.dp, Ink.stroke, RoundedCornerShape(16.dp))
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontFamily = FontFamily.Monospace, fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold, color = tint)
        Spacer(Modifier.height(2.dp))
        Kicker(caption)
    }
}

@Composable
fun Cta(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Heat)
            .clickable { onClick() }
            .padding(vertical = 15.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ink.onAccent)
    }
}

@Composable
fun GhostCta(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, Ink.stroke, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(vertical = 15.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 14.sp, color = Ink.muted)
    }
}

@Composable
fun SectionHead(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 10.dp),
        Arrangement.SpaceBetween, Alignment.CenterVertically
    ) {
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        if (action != null && onAction != null) {
            Text(action, fontSize = 12.sp, color = Ink.amber, modifier = Modifier.clickable { onAction() })
        }
    }
}

@Composable
fun Rule() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(Ink.stroke))
}

@Composable
fun CircleButton(icon: String, size: Dp = 56.dp, filled: Boolean = false, onClick: () -> Unit) {
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(if (filled) Ink.amber else Ink.surfaceHigh)
            .border(1.dp, if (filled) Ink.amber else Ink.stroke, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(icon, fontSize = if (size > 60.dp) 22.sp else 17.sp,
            color = if (filled) Ink.onAccent else Ink.text)
    }
}
