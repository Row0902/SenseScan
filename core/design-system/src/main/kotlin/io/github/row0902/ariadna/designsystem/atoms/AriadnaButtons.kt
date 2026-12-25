package io.github.row0902.ariadna.designsystem.atoms

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.row0902.ariadna.designsystem.theme.AriadnaTheme

/** Dominant single-tap action with at least 64dp height. */
@Composable
fun AriadnaPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = AriadnaTheme.colors
    val shape = AriadnaTheme.shapes.medium
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = colors.onPrimary,
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AriadnaTheme.spacing.primaryTouchTarget)
            .ariadnaFocusRing(shape = shape)
            .semantics { role = Role.Button },
    ) {
        Text(text = text, style = AriadnaTheme.typography.primaryAction)
    }
}

/** Outlined secondary action meeting the 48dp minimum touch target. */
@Composable
fun AriadnaSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = AriadnaTheme.colors
    val shape = AriadnaTheme.shapes.small
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        border = BorderStroke(width = 1.dp, color = colors.primary),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
        modifier = modifier
            .heightIn(min = AriadnaTheme.spacing.minTouchTarget)
            .ariadnaFocusRing(shape = shape)
            .semantics { role = Role.Button },
    ) {
        Text(text = text, style = AriadnaTheme.typography.controlLabel)
    }
}

/** Full-width row button for settings and navigation menus. */
@Composable
fun AriadnaRowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    enabled: Boolean = true,
) {
    val spacing = AriadnaTheme.spacing
    val colors = AriadnaTheme.colors
    Column(
        verticalArrangement = Arrangement.spacedBy(spacing.xxs),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = spacing.minTouchTarget)
            .ariadnaFocusRing(shape = AriadnaTheme.shapes.small)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = spacing.md, vertical = spacing.sm),
    ) {
        Text(text = text, style = AriadnaTheme.typography.controlLabel, color = colors.inkPrimary)
        if (supportingText != null) {
            Text(text = supportingText, style = AriadnaTheme.typography.caption, color = colors.inkSecondary)
        }
    }
}

/** Low-emphasis text action meeting the 48dp minimum touch target. */
@Composable
fun AriadnaTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val shape = AriadnaTheme.shapes.small
    TextButton(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.textButtonColors(contentColor = AriadnaTheme.colors.primary),
        modifier = modifier
            .heightIn(min = AriadnaTheme.spacing.minTouchTarget)
            .ariadnaFocusRing(shape = shape)
            .semantics { role = Role.Button },
    ) {
        Text(text = text, style = AriadnaTheme.typography.controlLabel)
    }
}
