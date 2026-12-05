package com.ndadiscipline.tracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ndadiscipline.tracker.ui.theme.ArmySecondary
import com.ndadiscipline.tracker.ui.theme.MutedMilitaryAccent
import com.ndadiscipline.tracker.ui.theme.OlivePrimaryDark
import com.ndadiscipline.tracker.ui.theme.TextPrimaryWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Original geometric military-inspired shield emblem drawn in Jetpack Compose Canvas.
 * Contains no official Indian Army or institutional insignia.
 */
@Composable
fun ShieldLogo(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Outer shield silhouette
        val outerPath = Path().apply {
            moveTo(w * 0.50f, h * 0.06f)
            lineTo(w * 0.88f, h * 0.19f)
            lineTo(w * 0.88f, h * 0.52f)
            cubicTo(w * 0.88f, h * 0.74f, w * 0.72f, h * 0.89f, w * 0.50f, h * 0.96f)
            cubicTo(w * 0.28f, h * 0.89f, w * 0.12f, h * 0.74f, w * 0.12f, h * 0.52f)
            lineTo(w * 0.12f, h * 0.19f)
            close()
        }
        drawPath(path = outerPath, color = ArmySecondary)

        // Inner olive shield face
        val innerPath = Path().apply {
            moveTo(w * 0.50f, h * 0.13f)
            lineTo(w * 0.81f, h * 0.24f)
            lineTo(w * 0.81f, h * 0.52f)
            cubicTo(w * 0.81f, h * 0.70f, w * 0.68f, h * 0.83f, w * 0.50f, h * 0.89f)
            cubicTo(w * 0.32f, h * 0.83f, w * 0.19f, h * 0.70f, w * 0.19f, h * 0.52f)
            lineTo(w * 0.19f, h * 0.24f)
            close()
        }
        drawPath(path = innerPath, color = OlivePrimaryDark)
        drawPath(
            path = innerPath,
            color = MutedMilitaryAccent,
            style = Stroke(width = w * 0.03f)
        )

        // Five-point geometric discipline star
        val cx = w * 0.50f
        val cy = h * 0.43f
        val outerR = w * 0.17f
        val innerR = w * 0.072f
        val starPath = Path().apply {
            for (i in 0 until 10) {
                val angle = -PI / 2.0 + i * PI / 5.0
                val radius = if (i % 2 == 0) outerR else innerR
                val px = cx + (radius * cos(angle)).toFloat()
                val py = cy + (radius * sin(angle)).toFloat()
                if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
        }
        drawPath(path = starPath, color = TextPrimaryWhite)

        // Discipline chevron
        val chevronPath = Path().apply {
            moveTo(w * 0.33f, h * 0.63f)
            lineTo(w * 0.50f, h * 0.74f)
            lineTo(w * 0.67f, h * 0.63f)
        }
        drawPath(
            path = chevronPath,
            color = Color(0xFFDDE3D5),
            style = Stroke(
                width = w * 0.055f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Subtle center pin
        drawCircle(
            color = OlivePrimaryDark,
            radius = w * 0.024f,
            center = Offset(cx, cy)
        )
    }
}
