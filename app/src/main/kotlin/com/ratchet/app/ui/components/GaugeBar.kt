package com.ratchet.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ratchet.app.ui.theme.RatchetTheme
import kotlin.math.roundToInt

/**
 * Segmented industrial gauge bar replacing rounded Material progress indicators.
 */
@Composable
fun GaugeBar(
    label: String,
    progress: Float,
    modifier: Modifier = Modifier,
    segments: Int = 12,
    fillColor: Color = RatchetTheme.colors.accentFill,
    readoutText: String? = null
) {
    val colors = RatchetTheme.colors
    val clamped = progress.coerceIn(0f, 1f)
    val filledCount = (clamped * segments).roundToInt()

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label.uppercase(),
                style = RatchetTheme.typography.labelLarge,
                color = colors.textSecondary
            )
            Text(
                text = readoutText ?: "${(clamped * 100f).roundToInt()}%",
                style = RatchetTheme.typography.labelLarge,
                color = colors.textPrimary
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            for (i in 0 until segments) {
                val active = i < filledCount
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(14.dp)
                        .background(if (active) fillColor else colors.surfaceRaised)
                        .border(1.dp, if (active) colors.borderStrong else colors.border)
                )
            }
        }
    }
}
