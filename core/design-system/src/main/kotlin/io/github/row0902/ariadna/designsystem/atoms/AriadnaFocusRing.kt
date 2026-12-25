package io.github.row0902.ariadna.designsystem.atoms

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import io.github.row0902.ariadna.designsystem.theme.AriadnaTheme

/** Draws a WCAG 2.4.13 focus ring separated from the target bounds by a clear gap. */
@Composable
fun Modifier.ariadnaFocusRing(
    shape: Shape = AriadnaTheme.shapes.medium,
    color: Color = AriadnaTheme.colors.accentFocus,
    strokeWidth: Dp = AriadnaTheme.spacing.focusRingWidth,
    gap: Dp = AriadnaTheme.spacing.focusRingGap,
): Modifier {
    var isFocused by remember { mutableStateOf(false) }
    return this
        .onFocusChanged { isFocused = it.isFocused }
        .drawWithContent {
            drawContent()
            if (!isFocused) return@drawWithContent
            val strokePx = strokeWidth.toPx()
            val outsetPx = gap.toPx() + strokePx / 2f
            val expanded = Size(size.width + outsetPx * 2f, size.height + outsetPx * 2f)
            val outline = shape.createOutline(expanded, layoutDirection, this)
            translate(left = -outsetPx, top = -outsetPx) {
                drawOutline(outline = outline, color = color, style = Stroke(width = strokePx))
            }
        }
}
