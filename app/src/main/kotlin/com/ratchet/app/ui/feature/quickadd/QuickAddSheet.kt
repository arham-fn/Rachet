package com.ratchet.app.ui.feature.quickadd

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.ratchet.app.domain.parser.QuickAddParseResult
import com.ratchet.app.ui.components.EditableChip
import com.ratchet.app.ui.components.HardButtonVariant
import com.ratchet.app.ui.components.HardShadowButton
import com.ratchet.app.ui.components.RatchetIcons
import com.ratchet.app.ui.theme.RatchetTheme

/**
 * Persistent Quick-Add bottom sheet available on every main screen.
 * Keyboard comes up immediately, live NL preview chips are dismissible,
 * and draft text is persisted to Room so it survives process death.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuickAddSheet(
    draftText: String,
    parsed: QuickAddParseResult,
    onDraftChange: (String) -> Unit,
    onDismissChip: (IntRange) -> Unit,
    onSave: () -> Unit,
    onDismissRequest: () -> Unit
) {
    val colors = RatchetTheme.colors
    val spacing = RatchetTheme.spacing
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = colors.surface,
        dragHandle = null
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(spacing.md),
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surface)
                .border(spacing.borderWidth, colors.borderStrong)
                .imePadding()
                .padding(spacing.lg)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "QUICK ADD",
                    style = RatchetTheme.typography.titleLarge,
                    color = colors.accent
                )
                Text(
                    text = "DRAFT SAVED",
                    style = RatchetTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
            }

            BasicTextField(
                value = draftText,
                onValueChange = onDraftChange,
                textStyle = RatchetTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(colors.accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { if (parsed.isValid) onSave() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .background(colors.ink, RatchetTheme.shapes.chip)
                    .border(spacing.borderWidth, colors.border, RatchetTheme.shapes.chip)
                    .padding(spacing.md),
                decorationBox = { innerTextField ->
                    if (draftText.isEmpty()) {
                        Text(
                            text = "e.g. gym tomorrow 6pm @health #core 45m",
                            style = RatchetTheme.typography.bodyLarge,
                            color = colors.textSecondary
                        )
                    }
                    innerTextField()
                }
            )

            if (parsed.chips.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    parsed.chips.forEach { chip ->
                        EditableChip(
                            label = chip.label,
                            onDismiss = { onDismissChip(chip.range) }
                        )
                    }
                }
            }

            if (parsed.title.isNotBlank() && parsed.chips.isNotEmpty()) {
                Text(
                    text = "TITLE: ${parsed.title}",
                    style = RatchetTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                HardShadowButton(
                    label = "Cancel",
                    variant = HardButtonVariant.SECONDARY,
                    onClick = onDismissRequest,
                    modifier = Modifier.weight(1f)
                )
                HardShadowButton(
                    label = "Add Task",
                    leadingIcon = RatchetIcons.Plus,
                    enabled = parsed.isValid,
                    onClick = onSave,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
