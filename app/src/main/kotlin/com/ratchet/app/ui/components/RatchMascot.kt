package com.ratchet.app.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ratchet.app.domain.persona.RatchExpression
import com.ratchet.app.domain.persona.RatchState
import com.ratchet.app.ui.motion.rememberSystemAnimationsDisabled
import com.ratchet.app.ui.theme.RatchetTheme

/**
 * RATCH: compact industrial robotic companion rendered in Compose Canvas.
 * Brushed-steel/graphite chassis, dark face display, lime LED eyes, antenna tip.
 */
@Composable
fun RatchAvatar(
    expression: RatchExpression,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val colors = RatchetTheme.colors
    val animationsDisabled = rememberSystemAnimationsDisabled()

    val pulseAlpha = if (animationsDisabled) {
        0.95f
    } else {
        val transition = rememberInfiniteTransition(label = "ratchAntenna")
        val a by transition.animateFloat(
            initialValue = 0.5f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(if (expression == RatchExpression.SLEEPY) 1600 else 900),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ratchPulse"
        )
        a
    }

    val ledColor = when (expression) {
        RatchExpression.DISAPPOINTED -> colors.warning
        RatchExpression.RECOVERY, RatchExpression.SLEEPY -> colors.accent.copy(alpha = 0.72f)
        else -> colors.accent
    }

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "RATCH mascot, expression ${expression.name}" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val stroke = 2.dp.toPx()

        // Slight asymmetrical antenna
        val antX = w * 0.62f
        drawLine(
            color = Color(0xFF6B747C),
            start = Offset(antX, h * 0.24f),
            end = Offset(antX + w * 0.04f, h * 0.08f),
            strokeWidth = stroke,
            cap = StrokeCap.Square
        )
        drawCircle(
            color = ledColor.copy(alpha = pulseAlpha),
            radius = w * 0.055f,
            center = Offset(antX + w * 0.04f, h * 0.08f)
        )

        // Brushed-steel / graphite head chassis
        drawRoundRect(
            color = Color(0xFF2B3136),
            topLeft = Offset(w * 0.12f, h * 0.24f),
            size = Size(w * 0.76f, h * 0.60f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        drawRoundRect(
            color = Color(0xFF4F5961),
            topLeft = Offset(w * 0.12f, h * 0.24f),
            size = Size(w * 0.76f, h * 0.60f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
            style = Stroke(width = stroke)
        )

        // Side ear bolt (asymmetrical industrial detail)
        drawRect(
            color = Color(0xFF4F5961),
            topLeft = Offset(w * 0.04f, h * 0.44f),
            size = Size(w * 0.08f, h * 0.20f)
        )

        // Dark face display
        drawRect(
            color = Color(0xFF0B0E10),
            topLeft = Offset(w * 0.20f, h * 0.34f),
            size = Size(w * 0.60f, h * 0.40f)
        )

        // Expressive LED eyes + mouth
        val leftX = w * 0.35f
        val rightX = w * 0.65f
        val eyeY = h * 0.50f
        val mouthY = h * 0.65f

        when (expression) {
            RatchExpression.NEUTRAL -> {
                drawRect(ledColor, Offset(leftX - w * 0.05f, eyeY - h * 0.05f), Size(w * 0.10f, h * 0.09f))
                drawRect(ledColor, Offset(rightX - w * 0.05f, eyeY - h * 0.05f), Size(w * 0.10f, h * 0.09f))
                drawLine(ledColor, Offset(w * 0.42f, mouthY), Offset(w * 0.58f, mouthY), strokeWidth = stroke)
            }
            RatchExpression.PROUD -> {
                drawRect(ledColor, Offset(leftX - w * 0.06f, eyeY - h * 0.06f), Size(w * 0.12f, h * 0.11f))
                drawRect(ledColor, Offset(rightX - w * 0.06f, eyeY - h * 0.06f), Size(w * 0.12f, h * 0.11f))
                drawLine(ledColor, Offset(w * 0.40f, mouthY - 2f), Offset(w * 0.50f, mouthY + 3f), strokeWidth = stroke)
                drawLine(ledColor, Offset(w * 0.50f, mouthY + 3f), Offset(w * 0.60f, mouthY - 2f), strokeWidth = stroke)
            }
            RatchExpression.SMUG -> {
                drawRect(ledColor, Offset(leftX - w * 0.04f, eyeY - h * 0.03f), Size(w * 0.09f, h * 0.05f))
                drawRect(ledColor, Offset(rightX - w * 0.05f, eyeY - h * 0.07f), Size(w * 0.11f, h * 0.09f))
                drawLine(ledColor, Offset(w * 0.42f, mouthY + 1f), Offset(w * 0.58f, mouthY - 3f), strokeWidth = stroke)
            }
            RatchExpression.DISAPPOINTED -> {
                drawRect(ledColor, Offset(leftX - w * 0.05f, eyeY + h * 0.01f), Size(w * 0.10f, h * 0.05f))
                drawRect(ledColor, Offset(rightX - w * 0.05f, eyeY + h * 0.01f), Size(w * 0.10f, h * 0.05f))
                drawLine(ledColor, Offset(w * 0.40f, mouthY), Offset(w * 0.60f, mouthY), strokeWidth = stroke)
            }
            RatchExpression.DRILL -> {
                drawLine(ledColor, Offset(leftX - w * 0.06f, eyeY - h * 0.04f), Offset(leftX + w * 0.05f, eyeY), strokeWidth = stroke * 1.4f)
                drawLine(ledColor, Offset(rightX + w * 0.06f, eyeY - h * 0.04f), Offset(rightX - w * 0.05f, eyeY), strokeWidth = stroke * 1.4f)
                drawLine(ledColor, Offset(w * 0.40f, mouthY), Offset(w * 0.60f, mouthY), strokeWidth = stroke)
            }
            RatchExpression.FOCUSED -> {
                drawRect(ledColor, Offset(leftX - w * 0.06f, eyeY - h * 0.02f), Size(w * 0.12f, h * 0.045f))
                drawRect(ledColor, Offset(rightX - w * 0.06f, eyeY - h * 0.02f), Size(w * 0.12f, h * 0.045f))
                drawLine(ledColor, Offset(w * 0.45f, mouthY), Offset(w * 0.55f, mouthY), strokeWidth = stroke)
            }
            RatchExpression.SLEEPY -> {
                drawLine(ledColor, Offset(leftX - w * 0.05f, eyeY + h * 0.01f), Offset(leftX + w * 0.05f, eyeY + h * 0.01f), strokeWidth = stroke * 1.2f)
                drawLine(ledColor, Offset(rightX - w * 0.05f, eyeY + h * 0.01f), Offset(rightX + w * 0.05f, eyeY + h * 0.01f), strokeWidth = stroke * 1.2f)
                drawCircle(ledColor, radius = 2.5f, center = Offset(w * 0.50f, mouthY))
            }
            RatchExpression.RECOVERY -> {
                drawRect(ledColor, Offset(leftX - w * 0.045f, eyeY - h * 0.03f), Size(w * 0.09f, h * 0.06f))
                drawRect(ledColor, Offset(rightX - w * 0.045f, eyeY - h * 0.03f), Size(w * 0.09f, h * 0.06f))
                drawLine(ledColor, Offset(w * 0.44f, mouthY), Offset(w * 0.56f, mouthY), strokeWidth = stroke)
            }
        }
    }
}

/**
 * Compact horizontal banner pairing RATCH with its current contextual dialogue.
 */
@Composable
fun RatchBanner(
    state: RatchState,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RatchetTheme.colors
    val spacing = RatchetTheme.spacing

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.md),
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surface, RatchetTheme.shapes.chip)
            .border(1.5.dp, colors.border, RatchetTheme.shapes.chip)
            .padding(spacing.md)
    ) {
        RatchAvatar(expression = state.expression, size = 52.dp)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RATCH // ${state.personaMode.name}",
                    style = RatchetTheme.typography.labelSmall,
                    color = colors.accent
                )
                Text(
                    text = "HIDE",
                    style = RatchetTheme.typography.labelSmall,
                    color = colors.textSecondary,
                    modifier = Modifier.clickable(onClick = onDismiss)
                )
            }
            Text(
                text = state.dialogue,
                style = RatchetTheme.typography.bodyMedium,
                color = colors.textPrimary
            )
        }
    }
}
