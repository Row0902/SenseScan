package io.github.row0902.ariadna.designsystem.organisms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import io.github.row0902.ariadna.designsystem.atoms.AriadnaActionItem
import io.github.row0902.ariadna.designsystem.atoms.AriadnaAnnouncementMode
import io.github.row0902.ariadna.designsystem.atoms.AriadnaGlassSurface
import io.github.row0902.ariadna.designsystem.atoms.AriadnaStatusBanner
import io.github.row0902.ariadna.designsystem.atoms.ariadnaCustomActions
import io.github.row0902.ariadna.designsystem.theme.AriadnaTheme

/** Full-bleed live viewfinder shell with floating glass chrome and custom actions. */
@Composable
fun AriadnaCameraOverlayTemplate(
    statusText: String,
    viewfinder: @Composable BoxScope.() -> Unit,
    controls: @Composable RowScope.() -> Unit,
    modifier: Modifier = Modifier,
    statusMode: AriadnaAnnouncementMode = AriadnaAnnouncementMode.Polite,
    customActions: List<AriadnaActionItem> = emptyList(),
    reduceTransparency: Boolean = false,
    highContrast: Boolean = false,
) {
    val spacing = AriadnaTheme.spacing
    Box(
        modifier = modifier
            .fillMaxSize()
            .ariadnaCustomActions(customActions),
    ) {
        viewfinder()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(spacing.md),
        ) {
            AriadnaStatusBanner(
                text = statusText,
                mode = statusMode,
                modifier = Modifier.align(Alignment.TopCenter),
            )
            AriadnaGlassSurface(
                reduceTransparency = reduceTransparency,
                highContrast = highContrast,
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(spacing.sm),
                    content = controls,
                )
            }
        }
    }
}
