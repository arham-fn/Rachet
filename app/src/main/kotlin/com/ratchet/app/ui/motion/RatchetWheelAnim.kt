package com.ratchet.app.ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ratchet.app.R

/**
 * Displays the user's exact supplied launcher icon without redrawing or adding teeth.
 * Rotates smoothly on GPU layer when [tickCount] increments.
 */
@Composable
fun RatchetWheelBadge(
    tickCount: Int,
    motionLevel: MotionLevel = MotionLevel.FULL,
    size: Dp = 64.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val systemDisabled = rememberSystemAnimationsDisabled()
    val effectiveMotion = if (systemDisabled) MotionLevel.CALM_ZERO else motionLevel
    val rotation = remember { Animatable(0f) }

    LaunchedEffect(tickCount, effectiveMotion) {
        if (tickCount <= 0) return@LaunchedEffect
        val targetAngle = tickCount * 30f
        when (effectiveMotion) {
            MotionLevel.CALM_ZERO -> rotation.snapTo(targetAngle)
            MotionLevel.REDUCED -> rotation.animateTo(targetAngle, RatchetMotionSpec.calmSnap())
            MotionLevel.FULL -> rotation.animateTo(targetAngle, tween(durationMillis = RatchetMotionSpec.HERO_MS))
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
            .semantics { contentDescription = "Ratchet icon, $tickCount clicks" }
            .then(clickableMod)
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier
                .size(size)
                .graphicsLayer { rotationZ = rotation.value }
        )
    }
}
