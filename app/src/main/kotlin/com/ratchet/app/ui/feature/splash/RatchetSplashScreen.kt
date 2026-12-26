package com.ratchet.app.ui.feature.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.ratchet.app.ui.theme.RatchetTheme
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * High-FPS industrial launch page: gear geometry is cached via drawWithCache and rotated
 * strictly on the GPU RenderNode via graphicsLayer (zero per-frame Path allocation).
 */
@Composable
fun RatchetSplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RatchetTheme.colors
    val rotation = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        rotation.animateTo(
            targetValue = 360f,
            animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
        )
        delay(150L)
        onFinished()
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(colors.ink)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(160.dp)
            ) {
                // Rotating toothed gear cached once & rotated on GPU layer
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .graphicsLayer { rotationZ = rotation.value }
                        .drawWithCache {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val outerR = size.minDimension * 0.42f
                            val innerR = size.minDimension * 0.31f
                            val teeth = 12
                            val strokePx = 3.dp.toPx()
                            val gearPath = Path()
                            for (i in 0 until teeth) {
                                val a0 = (i * 360.0 / teeth) * PI / 180.0
                                val a1 = ((i + 0.55) * 360.0 / teeth) * PI / 180.0
                                val a2 = ((i + 0.72) * 360.0 / teeth) * PI / 180.0
                                val p0 = Offset(center.x + (innerR * cos(a0)).toFloat(), center.y + (innerR * sin(a0)).toFloat())
                                val p1 = Offset(center.x + (outerR * cos(a1)).toFloat(), center.y + (outerR * sin(a1)).toFloat())
                                val p2 = Offset(center.x + (innerR * cos(a2)).toFloat(), center.y + (innerR * sin(a2)).toFloat())
                                if (i == 0) gearPath.moveTo(p0.x, p0.y) else gearPath.lineTo(p0.x, p0.y)
                                gearPath.lineTo(p1.x, p1.y)
                                gearPath.lineTo(p2.x, p2.y)
                            }
                            gearPath.close()
                            val outline = Stroke(width = strokePx, join = StrokeJoin.Miter)
                            onDrawBehind {
                                drawPath(path = gearPath, color = colors.accentFill)
                                drawPath(path = gearPath, color = colors.borderStrong, style = outline)
                            }
                        }
                )

                // Static center hub + check mark (never re-allocated)
                Canvas(modifier = Modifier.size(160.dp)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val innerR = size.minDimension * 0.31f
                    val strokePx = 3.dp.toPx()
                    drawCircle(color = colors.ink, radius = innerR * 0.68f, center = center)
                    drawCircle(
                        color = colors.borderStrong,
                        radius = innerR * 0.68f,
                        center = center,
                        style = Stroke(width = strokePx)
                    )
                    val checkScale = innerR * 0.36f
                    val checkPath = Path().apply {
                        moveTo(center.x - checkScale * 0.9f, center.y + checkScale * 0.05f)
                        lineTo(center.x - checkScale * 0.2f, center.y + checkScale * 0.75f)
                        lineTo(center.x + checkScale * 1.0f, center.y - checkScale * 0.65f)
                    }
                    drawPath(
                        path = checkPath,
                        color = colors.accent,
                        style = Stroke(width = strokePx * 1.5f, cap = StrokeCap.Square, join = StrokeJoin.Miter)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "RATCHET",
                style = RatchetTheme.typography.displayLarge,
                color = colors.textPrimary
            )
            Text(
                text = "ONE CLICK AT A TIME",
                style = RatchetTheme.typography.labelLarge,
                color = colors.accent
            )
        }
    }
}
