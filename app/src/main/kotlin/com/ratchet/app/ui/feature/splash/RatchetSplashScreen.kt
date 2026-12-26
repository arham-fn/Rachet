package com.ratchet.app.ui.feature.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.ratchet.app.R
import com.ratchet.app.ui.theme.RatchetTheme
import kotlinx.coroutines.delay

/**
 * Full-screen launch page spinning the user's exact supplied icon drawable.
 * No redrawn gear, no extra teeth.
 */
@Composable
fun RatchetSplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RatchetTheme.colors
    val systemDisabled = com.ratchet.app.ui.motion.rememberSystemAnimationsDisabled()
    val rotation = remember { Animatable(0f) }

    LaunchedEffect(systemDisabled) {
        if (systemDisabled) {
            rotation.snapTo(360f)
            onFinished()
        } else {
            rotation.animateTo(
                targetValue = 360f,
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
            )
            delay(150L)
            onFinished()
        }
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
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                contentDescription = "Ratchet",
                modifier = Modifier
                    .size(168.dp)
                    .graphicsLayer { rotationZ = rotation.value }
            )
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
