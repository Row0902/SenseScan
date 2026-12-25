package io.github.row0902.ariadna.designsystem.atoms

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.row0902.ariadna.designsystem.theme.AriadnaTheme

/** Visible guidance banner supporting screen-reader live regions. */
@Composable
fun AriadnaStatusBanner(
    text: String,
    modifier: Modifier = Modifier,
    mode: AriadnaAnnouncementMode = AriadnaAnnouncementMode.Polite,
    isWarning: Boolean = false,
) {
    val colors = AriadnaTheme.colors
    val borderColor = if (isWarning) colors.danger else colors.primary
    val textColor = if (isWarning) colors.danger else colors.inkPrimary
    val regionModifier = when (mode) {
        AriadnaAnnouncementMode.Passive -> Modifier.semantics(mergeDescendants = true) {}
        AriadnaAnnouncementMode.Polite -> Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }
        AriadnaAnnouncementMode.Assertive -> Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Assertive }
    }
    Surface(
        shape = AriadnaTheme.shapes.large,
        color = colors.surfaceCard,
        border = BorderStroke(width = 1.dp, color = borderColor),
        modifier = modifier.fillMaxWidth().then(regionModifier),
    ) {
        Text(
            text = text,
            style = AriadnaTheme.typography.body,
            color = textColor,
            modifier = Modifier.padding(AriadnaTheme.spacing.md),
        )
    }
}
