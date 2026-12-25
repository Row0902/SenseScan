package io.github.row0902.ariadna.designsystem.molecules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.row0902.ariadna.designsystem.atoms.AriadnaHeading
import io.github.row0902.ariadna.designsystem.atoms.AriadnaHeadingLevel
import io.github.row0902.ariadna.designsystem.atoms.AriadnaPrimaryButton
import io.github.row0902.ariadna.designsystem.atoms.AriadnaSecondaryButton
import io.github.row0902.ariadna.designsystem.theme.AriadnaTheme

/** Recovery panel for permission denial, missing hardware, or transient failures. */
@Composable
fun AriadnaRecoveryState(
    title: String,
    message: String,
    primaryActionLabel: String,
    onPrimaryAction: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
) {
    val spacing = AriadnaTheme.spacing
    AriadnaCardSection(modifier = modifier) {
        Column(
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
            modifier = Modifier.fillMaxWidth(),
        ) {
            AriadnaHeading(text = title, level = AriadnaHeadingLevel.Section)
            Text(
                text = message,
                style = AriadnaTheme.typography.body,
                color = AriadnaTheme.colors.inkSecondary,
            )
            AriadnaPrimaryButton(text = primaryActionLabel, onClick = onPrimaryAction)
            if (secondaryActionLabel != null && onSecondaryAction != null) {
                AriadnaSecondaryButton(
                    text = secondaryActionLabel,
                    onClick = onSecondaryAction,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
