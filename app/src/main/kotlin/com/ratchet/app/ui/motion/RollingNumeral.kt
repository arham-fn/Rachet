package com.ratchet.app.ui.motion

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.ratchet.app.ui.theme.RatchetTheme

/**
 * Rolling numeral readout that honours MotionLevel (instant swap in CALM_ZERO).
 */
@Composable
fun RollingNumeral(
    value: Int,
    style: TextStyle = RatchetTheme.typography.numeralHero,
    color: Color = RatchetTheme.colors.textPrimary,
    motionLevel: MotionLevel = MotionLevel.FULL,
    modifier: Modifier = Modifier
) {
    if (motionLevel == MotionLevel.CALM_ZERO) {
        Text(text = value.toString(), style = style, color = color, modifier = modifier)
        return
    }
    AnimatedContent(
        targetState = value,
        transitionSpec = {
            if (targetState >= initialState) {
                (slideInVertically { it / 2 } + fadeIn()) togetherWith (slideOutVertically { -it / 2 } + fadeOut())
            } else {
                (slideInVertically { -it / 2 } + fadeIn()) togetherWith (slideOutVertically { it / 2 } + fadeOut())
            }
        },
        label = "rollingNumeral",
        modifier = modifier
    ) { target ->
        Text(text = target.toString(), style = style, color = color)
    }
}
