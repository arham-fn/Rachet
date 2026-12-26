package com.ratchet.app.ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ratchet.app.ui.theme.RatchetTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Hero moment: Ratchet wheel + check mark.
 * Each time [tickCount] increments, the outer toothed wheel advances one notch (30°)
 * with a crisp mechanical spring, haptic click, and short radial spark burst.
 * Animates exclusively in the draw phase.
 */
@Composable
fun RatchetWheelBadge(
    tickCount: Int,
    motionLevel: MotionLevel = MotionLevel.FULL,
    size: Dp = 72.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = RatchetTheme.colors
    val haptics = LocalHapticFeedback.current
    val rotation = remember { Animatable(0f) }
    val sparkProgress = remember { Animatable(0f) }

    LaunchedEffect(tickCount) {
        if (tickCount <= 0) return@LaunchedEffect
        val targetAngle = tickCount * 30f
        when (motionLevel) {
            MotionLevel.CALM_ZERO -> {
                rotation.snapTo(targetAngle)
                sparkProgress.snapTo(0f)
            }

            MotionLevel.REDUCED -> {
                rotation.animateTo(targetAngle, RatchetMotionSpec.calmSnap())
                sparkProgress.snapTo(0f)
            }

            MotionLevel.FULL -> {
                sparkProgress.snapTo(1f)
                rotation.animateTo(targetAngle, RatchetMotionSpec.wheelAdvance())
                sparkProgress.animateTo(0f, tween(durationMillis = RatchetMotionSpec.HERO_MS))
            }
        }
    }

    val clickableMod = if (onClick != null) {
        Modifier.clickable(
            role = Role.Button,
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
        )
    } else {
        Modifier
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Ratchet progress wheel, $tickCount clicks" }
            .then(clickableMod)
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val outerR = this.size.minDimension * 0.40f
            val innerR = this.size.minDimension * 0.30f
            val teeth = 12
            val strokePx = 2.dp.toPx()

            // Rotating ratchet gear teeth
            rotate(degrees = rotation.value, pivot = center) {
                val path = Path()
                for (i in 0 until teeth) {
                    val a0 = (i * 360.0 / teeth) * PI / 180.0
                    val a1 = ((i + 0.55) * 360.0 / teeth) * PI / 180.0
                    val a2 = ((i + 0.72) * 360.0 / teeth) * PI / 180.0

                    val p0 = Offset(center.x + (innerR * cos(a0)).toFloat(), center.y + (innerR * sin(a0)).toFloat())
                    val p1 = Offset(center.x + (outerR * cos(a1)).toFloat(), center.y + (outerR * sin(a1)).toFloat())
                    val p2 = Offset(center.x + (innerR * cos(a2)).toFloat(), center.y + (innerR * sin(a2)).toFloat())

                    if (i == 0) path.moveTo(p0.x, p0.y) else path.lineTo(p0.x, p0.y)
                    path.lineTo(p1.x, p1.y)
                    path.lineTo(p2.x, p2.y)
                }
                path.close()
                drawPath(path = path, color = colors.accentFill)
                drawPath(
                    path = path,
                    color = colors.borderStrong,
                    style = Stroke(width = strokePx, join = StrokeJoin.Miter)
                )
            }

            // Inner hub
            drawCircle(color = colors.ink, radius = innerR * 0.68f, center = center)
            drawCircle(
                color = colors.borderStrong,
                radius = innerR * 0.68f,
                center = center,
                style = Stroke(width = strokePx)
            )

            // Crisp fixed check mark inside the hub
            val checkScale = innerR * 0.36f
            val checkPath = Path().apply {
                moveTo(center.x - checkScale * 0.9f, center.y + checkScale * 0.05f)
                lineTo(center.x - checkScale * 0.2f, center.y + checkScale * 0.75f)
                lineTo(center.x + checkScale * 1.0f, center.y - checkScale * 0.65f)
            }
            drawPath(
                path = checkPath,
                color = colors.accent,
                style = Stroke(width = strokePx * 1.3f, cap = StrokeCap.Square, join = StrokeJoin.Miter)
            )

            // Short spark burst (draw phase only)
            val sp = sparkProgress.value
            if (sp > 0.01f) {
                val sparkStart = outerR + (1f - sp) * 4.dp.toPx()
                val sparkEnd = sparkStart + 6.dp.toPx() * sp
                for (i in 0 until 6) {
                    val angle = (i * 60.0 + 15.0) * PI / 180.0
                    val s = Offset(center.x + (sparkStart * cos(angle)).toFloat(), center.y + (sparkStart * sin(angle)).toFloat())
                    val e = Offset(center.x + (sparkEnd * cos(angle)).toFloat(), center.y + (sparkEnd * sin(angle)).toFloat())
                    drawLine(
                        color = colors.accent.copy(alpha = sp),
                        start = s,
                        end = e,
                        strokeWidth = strokePx,
                        cap = StrokeCap.Square
                    )
                }
            }
        }
    }
}
