package io.github.row0902.ariadna.designsystem.molecules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.row0902.ariadna.designsystem.atoms.AriadnaHeading
import io.github.row0902.ariadna.designsystem.atoms.AriadnaHeadingLevel
import io.github.row0902.ariadna.designsystem.atoms.AriadnaPrimaryButton
import io.github.row0902.ariadna.designsystem.atoms.AriadnaSecondaryButton
import io.github.row0902.ariadna.designsystem.theme.AriadnaTheme

/** Accessible alert dialog requiring a heading title and explicit actions. */
@Composable
fun AriadnaAlertDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    dismissLabel: String? = null,
    isWarning: Boolean = false,
) {
    val colors = AriadnaTheme.colors
    val bodyColor = if (isWarning) colors.danger else colors.inkPrimary
    AlertDialog(
        onDismissRequest = onDismissRequest,
        containerColor = colors.surfaceDialog,
        shape = AriadnaTheme.shapes.large,
        title = {
            AriadnaHeading(text = title, level = AriadnaHeadingLevel.Section)
        },
        text = {
            Text(
                text = message,
                style = AriadnaTheme.typography.body,
                color = bodyColor,
            )
        },
        confirmButton = {
            Column(verticalArrangement = Arrangement.spacedBy(AriadnaTheme.spacing.xs)) {
                AriadnaPrimaryButton(text = confirmLabel, onClick = onConfirm)
                if (dismissLabel != null) {
                    AriadnaSecondaryButton(text = dismissLabel, onClick = onDismissRequest)
                }
            }
        },
        modifier = modifier,
    )
}
