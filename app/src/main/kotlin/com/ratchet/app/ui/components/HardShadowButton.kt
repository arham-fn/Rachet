package com.ratchet.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.ratchet.app.ui.motion.RatchetMotionSpec
import com.ratchet.app.ui.theme.RatchetTheme

enum class HardButtonVariant {
    PRIMARY,
    SECONDARY,
    SELECTED,
    DESTRUCTIVE
}

/**
 * Single button component with PRIMARY, SECONDARY, SELECTED, and DESTRUCTIVE states.
 * Uses propagateMinConstraints = true so the shadow is always the exact size and shape
 * of the foreground button, including with fillMaxWidth() or weight().
 */
@Composable
fun HardShadowButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: HardButtonVariant = HardButtonVariant.PRIMARY,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true
) {
    val colors = RatchetTheme.colors
    val spacing = RatchetTheme.spacing
    val shape = RatchetTheme.shapes.button
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val offsetPx = with(LocalDensity.current) { spacing.shadowOffset.toPx() }
    val animationsDisabled = com.ratchet.app.ui.motion.rememberSystemAnimationsDisabled()
    val pressProgress by animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec = if (animationsDisabled) androidx.compose.animation.core.snap() else RatchetMotionSpec.clickSnap(),
        label = "buttonPress"
    )

    val bg = when {
        !enabled -> colors.surfaceRaised
        variant == HardButtonVariant.PRIMARY -> colors.accentFill
        variant == HardButtonVariant.SELECTED -> colors.accentFill
        variant == HardButtonVariant.DESTRUCTIVE -> colors.danger
        else -> colors.surface
    }
    val fg = when {
        !enabled -> colors.textSecondary
        variant == HardButtonVariant.PRIMARY -> colors.onAccentFill
        variant == HardButtonVariant.SELECTED -> colors.onAccentFill
        variant == HardButtonVariant.DESTRUCTIVE -> colors.ink
        else -> colors.textPrimary
    }
    val borderColor = when {
        !enabled -> colors.border
        variant == HardButtonVariant.SELECTED -> colors.accent
        else -> colors.borderStrong
    }

    Box(
        propagateMinConstraints = true,
        modifier = modifier.padding(end = spacing.shadowOffset, bottom = spacing.shadowOffset)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = spacing.shadowOffset, y = spacing.shadowOffset)
                .background(colors.shadow, shape)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.sm, Alignment.CenterHorizontally),
            modifier = Modifier
                .graphicsLayer {
                    translationX = offsetPx * pressProgress
                    translationY = offsetPx * pressProgress
                }
                .defaultMinSize(minHeight = spacing.minTouchTarget)
                .background(bg, shape)
                .border(spacing.borderWidth, borderColor, shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onClick()
                    }
                )
                .padding(horizontal = spacing.lg, vertical = spacing.sm)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label.uppercase(),
                style = RatchetTheme.typography.labelLarge,
                color = fg
            )
        }
    }
}
