package io.github.row0902.ariadna.designsystem.atoms

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import io.github.row0902.ariadna.designsystem.theme.AriadnaTheme

/** Accessible heading exposing Compose heading semantics. */
@Composable
fun AriadnaHeading(
    text: String,
    modifier: Modifier = Modifier,
    level: AriadnaHeadingLevel = AriadnaHeadingLevel.Section,
) {
    val style = when (level) {
        AriadnaHeadingLevel.Display -> AriadnaTheme.typography.displayTitle
        AriadnaHeadingLevel.Toolbar -> AriadnaTheme.typography.toolbarTitle
        AriadnaHeadingLevel.Section -> AriadnaTheme.typography.sectionHeading
    }
    Text(
        text = text,
        style = style,
        color = AriadnaTheme.colors.inkPrimary,
        modifier = modifier.semantics { heading() },
    )
}
