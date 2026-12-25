package io.github.row0902.ariadna.designsystem.atoms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import io.github.row0902.ariadna.designsystem.theme.AriadnaTheme

/** Whole-row toggle control with contrast-verified switch colors. */
@Composable
fun AriadnaSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    enabled: Boolean = true,
) {
    val colors = AriadnaTheme.colors
    val spacing = AriadnaTheme.spacing
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = spacing.minTouchTarget)
            .ariadnaFocusRing(shape = AriadnaTheme.shapes.small)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .padding(horizontal = spacing.md, vertical = spacing.sm),
    ) {
        SelectionLabelColumn(
            label = label,
            supportingText = supportingText,
            modifier = Modifier.weight(1f).padding(end = spacing.md),
        )
        Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onPrimary,
                checkedTrackColor = colors.primary,
                uncheckedThumbColor = colors.switchThumb,
                uncheckedTrackColor = colors.switchTrackOff,
                uncheckedBorderColor = colors.switchTrackOff,
            ),
        )
    }
}

/** Whole-row radio option meeting the 48dp minimum touch target. */
@Composable
fun AriadnaRadioRow(
    label: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    enabled: Boolean = true,
) {
    val colors = AriadnaTheme.colors
    val spacing = AriadnaTheme.spacing
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = spacing.minTouchTarget)
            .ariadnaFocusRing(shape = AriadnaTheme.shapes.small)
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onSelect,
            )
            .padding(horizontal = spacing.md, vertical = spacing.sm),
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            enabled = enabled,
            colors = RadioButtonDefaults.colors(
                selectedColor = colors.primary,
                unselectedColor = colors.inkSecondary,
            ),
        )
        SelectionLabelColumn(
            label = label,
            supportingText = supportingText,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SelectionLabelColumn(
    label: String,
    supportingText: String?,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(AriadnaTheme.spacing.xxs),
        modifier = modifier,
    ) {
        Text(text = label, style = AriadnaTheme.typography.controlLabel, color = AriadnaTheme.colors.inkPrimary)
        if (supportingText != null) {
            Text(text = supportingText, style = AriadnaTheme.typography.caption, color = AriadnaTheme.colors.inkSecondary)
        }
    }
}
