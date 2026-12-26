package com.ratchet.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ratchet.app.ui.theme.RatchetTheme

/**
 * Editable Quick-Add preview chip with explicit dismiss button.
 */
@Composable
fun EditableChip(
    label: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RatchetTheme.colors
    val shape = RatchetTheme.shapes.chip

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .defaultMinSize(minHeight = 36.dp)
            .background(colors.surfaceRaised, shape)
            .border(1.5.dp, colors.accent, shape)
            .padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
    ) {
        Text(
            text = label,
            style = RatchetTheme.typography.labelLarge,
            color = colors.accent
        )
        Icon(
            imageVector = RatchetIcons.Close,
            contentDescription = "Remove $label",
            tint = colors.textPrimary,
            modifier = Modifier
                .size(20.dp)
                .semantics { contentDescription = "Remove $label" }
                .clickable(role = Role.Button, onClick = onDismiss)
                .padding(2.dp)
        )
    }
}
