package com.ratchet.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ratchet.app.ui.theme.RatchetTheme

/**
 * 12-week habit consistency heatmap.
 * Intensity encoding: 0 = empty, 1 = minimum version (small inner square), 2 = full (solid fill).
 * Never relies on color alone.
 */
@Composable
fun HeatmapGrid(
    intensities: List<Int>,
    weeks: Int = 12,
    modifier: Modifier = Modifier
) {
    val colors = RatchetTheme.colors
    val cells = intensities.takeLast(weeks * 7)

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Habit consistency heatmap, $weeks weeks" }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            for (week in 0 until weeks) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    for (day in 0 until 7) {
                        val idx = week * 7 + day
                        val level = cells.getOrElse(idx) { 0 }
                        val bg = when (level) {
                            2 -> colors.heatFull
                            1 -> colors.heatMinimum
                            else -> colors.heatEmpty
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(16.dp)
                                .background(if (level == 1) colors.heatEmpty else bg)
                                .border(1.dp, if (level == 2) colors.borderStrong else colors.border)
                        ) {
                            if (level == 1) {
                                // Shape distinction so minimum version is readable without color
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(colors.heatMinimum)
                                )
                            }
                        }
                    }
                }
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendItem(label = "MISS/REST", level = 0)
            LegendItem(label = "MIN", level = 1)
            LegendItem(label = "FULL", level = 2)
        }
    }
}

@Composable
private fun LegendItem(label: String, level: Int) {
    val colors = RatchetTheme.colors
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(10.dp)
                .background(
                    when (level) {
                        2 -> colors.heatFull
                        else -> colors.heatEmpty
                    }
                )
                .border(1.dp, if (level == 2) colors.borderStrong else colors.border)
        ) {
            if (level == 1) {
                Box(modifier = Modifier.size(4.dp).background(colors.heatMinimum))
            }
        }
        Text(
            text = label,
            style = RatchetTheme.typography.labelSmall,
            color = colors.textSecondary
        )
    }
}
