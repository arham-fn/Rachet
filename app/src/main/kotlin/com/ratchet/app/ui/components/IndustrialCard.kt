package com.ratchet.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ratchet.app.ui.theme.RatchetTheme

/**
 * Core flat industrial block: clipped corners, 2dp border, hard offset shadow (zero soft blur).
 */
@Composable
fun IndustrialCard(
    modifier: Modifier = Modifier,
    containerColor: Color = RatchetTheme.colors.surface,
    borderColor: Color = RatchetTheme.colors.border,
    shadowColor: Color = RatchetTheme.colors.shadow,
    shadowOffset: Dp = RatchetTheme.spacing.shadowOffset,
    contentPadding: Dp = RatchetTheme.spacing.lg,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RatchetTheme.shapes.card
    val borderWidth = RatchetTheme.spacing.borderWidth

    Box(modifier = modifier.padding(end = shadowOffset, bottom = shadowOffset)) {
        // Hard offset shadow block
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset, y = shadowOffset)
                .background(shadowColor, shape)
        )
        // Foreground surface
        Box(
            modifier = Modifier
                .background(containerColor, shape)
                .border(borderWidth, borderColor, shape)
                .padding(contentPadding),
            content = content
        )
    }
}
