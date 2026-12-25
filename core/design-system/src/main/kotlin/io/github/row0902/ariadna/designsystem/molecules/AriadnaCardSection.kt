package io.github.row0902.ariadna.designsystem.molecules

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.row0902.ariadna.designsystem.theme.AriadnaTheme

/** Visual card container that groups related content without stealing focus. */
@Composable
fun AriadnaCardSection(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = AriadnaTheme.colors
    Surface(
        shape = AriadnaTheme.shapes.large,
        color = colors.surfaceCard,
        border = BorderStroke(width = 1.dp, color = colors.switchTrackOff.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(AriadnaTheme.spacing.md),
            content = content,
        )
    }
}
