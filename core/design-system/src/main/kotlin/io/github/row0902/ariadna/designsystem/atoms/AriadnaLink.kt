package io.github.row0902.ariadna.designsystem.atoms

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import io.github.row0902.ariadna.designsystem.theme.AriadnaTheme

/** Accessible link using Compose LinkAnnotation for screen-reader link navigation. */
@Composable
fun AriadnaLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val spacing = AriadnaTheme.spacing
    val colors = AriadnaTheme.colors
    val linkColor = if (enabled) colors.primary else colors.inkSecondary
    val annotated = buildAnnotatedString {
        withLink(
            LinkAnnotation.Clickable(
                tag = text,
                styles = TextLinkStyles(
                    style = SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline),
                ),
                linkInteractionListener = { if (enabled) onClick() },
            ),
        ) {
            append(text)
        }
    }
    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = modifier
            .heightIn(min = spacing.minTouchTarget)
            .ariadnaFocusRing(shape = AriadnaTheme.shapes.small)
            .padding(horizontal = spacing.xs, vertical = spacing.xs),
    ) {
        Text(
            text = annotated,
            style = AriadnaTheme.typography.controlLabel,
            color = linkColor,
        )
    }
}
