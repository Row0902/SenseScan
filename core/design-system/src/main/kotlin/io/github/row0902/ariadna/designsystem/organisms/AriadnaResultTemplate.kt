package io.github.row0902.ariadna.designsystem.organisms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.row0902.ariadna.designsystem.atoms.AriadnaActionItem
import io.github.row0902.ariadna.designsystem.atoms.AriadnaAnnouncementMode
import io.github.row0902.ariadna.designsystem.atoms.AriadnaPrimaryButton
import io.github.row0902.ariadna.designsystem.atoms.AriadnaStatusBanner
import io.github.row0902.ariadna.designsystem.atoms.ariadnaCustomActions
import io.github.row0902.ariadna.designsystem.molecules.AriadnaCollapsibleSection
import io.github.row0902.ariadna.designsystem.theme.AriadnaTheme

/** Ordered result layout prioritizing announcement, warning, primary CTA, and details. */
@Composable
fun AriadnaResultTemplate(
    primaryAnnouncement: String,
    primaryActionLabel: String,
    onPrimaryAction: () -> Unit,
    modifier: Modifier = Modifier,
    warningMessage: String? = null,
    detailsTitle: String? = null,
    detailsExpanded: Boolean = false,
    onToggleDetails: (() -> Unit)? = null,
    expandedStateDescription: String = "",
    collapsedStateDescription: String = "",
    detailsContent: (@Composable ColumnScope.() -> Unit)? = null,
    customActions: List<AriadnaActionItem> = emptyList(),
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(AriadnaTheme.spacing.md),
        modifier = modifier
            .fillMaxWidth()
            .ariadnaCustomActions(customActions),
    ) {
        AriadnaStatusBanner(
            text = primaryAnnouncement,
            mode = AriadnaAnnouncementMode.Assertive,
        )
        if (warningMessage != null) {
            AriadnaStatusBanner(
                text = warningMessage,
                mode = AriadnaAnnouncementMode.Assertive,
                isWarning = true,
            )
        }
        AriadnaPrimaryButton(text = primaryActionLabel, onClick = onPrimaryAction)
        if (detailsTitle != null && onToggleDetails != null && detailsContent != null) {
            AriadnaCollapsibleSection(
                title = detailsTitle,
                expanded = detailsExpanded,
                onToggle = onToggleDetails,
                expandedStateDescription = expandedStateDescription,
                collapsedStateDescription = collapsedStateDescription,
                content = detailsContent,
            )
        }
    }
}
