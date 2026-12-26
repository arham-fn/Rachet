package com.ratchet.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.ratchet.app.ui.theme.RatchetTheme

data class RatchetNavItem(
    val id: String,
    val label: String,
    val icon: ImageVector
)

/**
 * Labelled industrial bottom navigation bar with 48dp+ touch targets and 2dp top border.
 */
@Composable
fun RatchetBottomNavBar(
    items: List<RatchetNavItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RatchetTheme.colors

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(RatchetTheme.spacing.borderWidth)
                .background(colors.borderStrong)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surface)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            items.forEach { item ->
                val selected = item.id == selectedId
                val fg = if (selected) colors.accent else colors.textSecondary
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = RatchetTheme.spacing.minTouchTarget)
                        .background(if (selected) colors.surfaceRaised else colors.surface)
                        .clickable(
                            role = Role.Tab,
                            onClick = { onSelect(item.id) }
                        )
                        .padding(vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = item.label.uppercase(),
                        style = RatchetTheme.typography.labelSmall,
                        color = fg
                    )
                }
            }
        }
    }
}
