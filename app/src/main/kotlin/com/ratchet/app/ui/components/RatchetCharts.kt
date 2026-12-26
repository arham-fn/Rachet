package com.ratchet.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ratchet.app.ui.theme.RatchetTheme

/**
 * Compact industrial task completion donut chart (completed vs remaining).
 */
@Composable
fun CompletionDonutChart(
    completed: Int,
    remaining: Int,
    size: Dp = 76.dp,
    modifier: Modifier = Modifier
) {
    val colors = RatchetTheme.colors
    val total = (completed + remaining).coerceAtLeast(1)
    val sweep = if (completed + remaining == 0) 0f else (completed.toFloat() / total.toFloat()) * 360f
    val pct = if (completed + remaining == 0) 0 else (completed * 100) / total

    Box(contentAlignment = Alignment.Center, modifier = modifier.size(size)) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = 8.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            drawArc(
                color = colors.surfaceRaised,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Butt)
            )
            if (sweep > 0f) {
                drawArc(
                    color = colors.accent,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Butt)
                )
            }
        }
        Text(
            text = "$pct%",
            style = RatchetTheme.typography.labelLarge,
            color = colors.textPrimary
        )
    }
}

/**
 * Weekly bar chart; null values represent missing data (distinct from zero).
 */
@Composable
fun WeeklyBarChart(
    labels: List<String>,
    values: List<Float?>,
    height: Dp = 88.dp,
    modifier: Modifier = Modifier
) {
    val colors = RatchetTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
        ) {
            if (values.isEmpty()) return@Canvas
            val barSlot = size.width / values.size
            val barW = barSlot * 0.56f
            values.forEachIndexed { idx, v ->
                val x = idx * barSlot + (barSlot - barW) / 2f
                // Track background
                drawRect(
                    color = colors.surfaceRaised,
                    topLeft = Offset(x, 0f),
                    size = Size(barW, size.height)
                )
                if (v != null && v > 0f) {
                    val h = (v.coerceIn(0f, 1f)) * size.height
                    drawRect(
                        color = colors.accent,
                        topLeft = Offset(x, size.height - h),
                        size = Size(barW, h)
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            labels.forEach { label ->
                Text(
                    text = label,
                    style = RatchetTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
            }
        }
    }
}
