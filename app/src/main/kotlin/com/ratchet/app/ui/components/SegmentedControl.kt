package com.ratchet.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import com.ratchet.app.ui.motion.RatchetMotionSpec
import com.ratchet.app.ui.motion.rememberSystemAnimationsDisabled
import com.ratchet.app.ui.theme.RatchetTheme

/**
 * Shared full-width segmented control where every option fills width evenly.
 * Used for Open/Done, Day/Week/Month, and 1-5 ratings.
 */
@Composable
fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RatchetTheme.colors
    val spacing = RatchetTheme.spacing
    val shape = RatchetTheme.shapes.button
    val haptics = LocalHapticFeedback.current
    val animationsDisabled = rememberSystemAnimationsDisabled()
    val duration = if (animationsDisabled) 0 else RatchetMotionSpec.QUICK_MS

    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        modifier = modifier.fillMaxWidth()
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val bg by animateColorAsState(
                targetValue = if (selected) colors.accentFill else colors.surface,
                animationSpec = tween(duration),
                label = "segBg"
            )
            val borderColor by animateColorAsState(
                targetValue = if (selected) colors.borderStrong else colors.border,
                animationSpec = tween(duration),
                label = "segBorder"
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = spacing.minTouchTarget)
                    .background(bg, shape)
                    .border(
                        width = spacing.borderWidth,
                        color = borderColor,
                        shape = shape
                    )
                    .clickable(role = Role.Tab) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(index)
                    }
                    .padding(horizontal = spacing.sm, vertical = spacing.xs)
            ) {
                Text(
                    text = label.uppercase(),
                    style = RatchetTheme.typography.labelLarge,
                    color = if (selected) colors.onAccentFill else colors.textPrimary,
                    maxLines = 1
                )
            }
        }
    }
}
