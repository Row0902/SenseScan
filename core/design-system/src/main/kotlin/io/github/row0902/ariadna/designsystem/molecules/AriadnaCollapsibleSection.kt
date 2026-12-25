package io.github.row0902.ariadna.designsystem.molecules

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import io.github.row0902.ariadna.designsystem.atoms.ariadnaFocusRing
import io.github.row0902.ariadna.designsystem.theme.AriadnaTheme

/** Expandable section announcing expanded or collapsed state to screen readers. */
@Composable
fun AriadnaCollapsibleSection(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    expandedStateDescription: String,
    collapsedStateDescription: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = AriadnaTheme.spacing
    val stateLabel = if (expanded) expandedStateDescription else collapsedStateDescription
    AriadnaCardSection(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = spacing.minTouchTarget)
                .ariadnaFocusRing(shape = AriadnaTheme.shapes.small)
                .semantics { stateDescription = stateLabel }
                .clickable(role = Role.Button, onClick = onToggle),
        ) {
            Text(
                text = title,
                style = AriadnaTheme.typography.sectionHeading,
                color = AriadnaTheme.colors.inkPrimary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = if (expanded) "\u2212" else "+",
                style = AriadnaTheme.typography.toolbarTitle,
                color = AriadnaTheme.colors.primary,
            )
        }
        if (expanded) {
            Column(
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
                modifier = Modifier.padding(top = spacing.sm),
                content = content,
            )
        }
    }
}
