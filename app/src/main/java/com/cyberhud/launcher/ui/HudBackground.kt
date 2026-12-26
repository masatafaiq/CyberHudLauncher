package com.cyberhud.launcher.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.cyberhud.launcher.data.HudThemeMode

class ChamferedTechShape(private val cutSize: Dp = 10.dp) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val cut = with(density) { cutSize.toPx() }.coerceAtMost(minOf(size.width, size.height) / 3f)
        val path = Path().apply {
            moveTo(cut, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, size.height - cut)
            lineTo(size.width - cut, size.height)
            lineTo(0f, size.height)
            lineTo(0f, cut)
            close()
        }
        return Outline.Generic(path)
    }
}

@Composable
fun CyberHudBackground(
    theme: HudThemeMode,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "hud_bg")
    val outerRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outer_rot"
    )
    val innerRotation by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "inner_rot"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        // Deep radial backdrop
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    theme.surface.copy(alpha = 0.7f),
                    theme.bgDeep,
                    Color.Black
                ),
                center = Offset(size.width / 2f, size.height * 0.34f),
                radius = size.maxDimension * 0.85f
            )
        )

        // Subtle tactical grid
        val gridSpacing = 44.dp.toPx()
        val gridColor = theme.primary.copy(alpha = 0.045f)
        var x = 0f
        while (x < size.width) {
            drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
            x += gridSpacing
        }
        var y = 0f
        while (y < size.height) {
            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
            y += gridSpacing
        }

        // Rotating HUD reticle behind clock
        val center = Offset(size.width / 2f, size.height * 0.27f)
        val outerRadius = minOf(size.width, size.height) * 0.34f
        val innerRadius = outerRadius * 0.76f

        rotate(degrees = outerRotation, pivot = center) {
            drawArc(
                color = theme.primary.copy(alpha = 0.22f),
                startAngle = 0f,
                sweepAngle = 70f,
                useCenter = false,
                topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
                size = Size(outerRadius * 2, outerRadius * 2),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Butt)
            )
            drawArc(
                color = theme.primary.copy(alpha = 0.22f),
                startAngle = 140f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
                size = Size(outerRadius * 2, outerRadius * 2),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Butt)
            )
            drawArc(
                color = theme.secondary.copy(alpha = 0.35f),
                startAngle = 260f,
                sweepAngle = 55f,
                useCenter = false,
                topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
                size = Size(outerRadius * 2, outerRadius * 2),
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Butt)
            )
        }

        rotate(degrees = innerRotation, pivot = center) {
            drawArc(
                color = theme.secondary.copy(alpha = pulseAlpha * 0.45f),
                startAngle = 20f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(center.x - innerRadius, center.y - innerRadius),
                size = Size(innerRadius * 2, innerRadius * 2),
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawArc(
                color = theme.primary.copy(alpha = pulseAlpha * 0.45f),
                startAngle = 200f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(center.x - innerRadius, center.y - innerRadius),
                size = Size(innerRadius * 2, innerRadius * 2),
                style = Stroke(width = 1.5.dp.toPx())
            )
        }

        // Corner targeting brackets
        val pad = 16.dp.toPx()
        val bracketLen = 22.dp.toPx()
        val bracketStroke = 2.dp.toPx()
        val bracketColor = theme.primary.copy(alpha = 0.45f)

        // Top-left
        drawLine(bracketColor, Offset(pad, pad), Offset(pad + bracketLen, pad), bracketStroke)
        drawLine(bracketColor, Offset(pad, pad), Offset(pad, pad + bracketLen), bracketStroke)
        // Top-right
        drawLine(bracketColor, Offset(size.width - pad, pad), Offset(size.width - pad - bracketLen, pad), bracketStroke)
        drawLine(bracketColor, Offset(size.width - pad, pad), Offset(size.width - pad, pad + bracketLen), bracketStroke)
        // Bottom-left
        drawLine(bracketColor, Offset(pad, size.height - pad), Offset(pad + bracketLen, size.height - pad), bracketStroke)
        drawLine(bracketColor, Offset(pad, size.height - pad), Offset(pad, size.height - pad - bracketLen), bracketStroke)
        // Bottom-right
        drawLine(bracketColor, Offset(size.width - pad, size.height - pad), Offset(size.width - pad - bracketLen, size.height - pad), bracketStroke)
        drawLine(bracketColor, Offset(size.width - pad, size.height - pad), Offset(size.width - pad, size.height - pad - bracketLen), bracketStroke)
    }
}
