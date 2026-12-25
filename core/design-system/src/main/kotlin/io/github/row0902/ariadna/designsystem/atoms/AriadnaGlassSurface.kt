package io.github.row0902.ariadna.designsystem.atoms

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import io.github.row0902.ariadna.designsystem.theme.AriadnaTheme
import io.github.row0902.ariadna.designsystem.tokens.AriadnaColorScheme

/** Frosted floating capsule with automatic solid fallback for accessibility modes. */
@Composable
fun AriadnaGlassSurface(
    modifier: Modifier = Modifier,
    reduceTransparency: Boolean = false,
    highContrast: Boolean = false,
    shape: Shape = AriadnaTheme.shapes.large,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = AriadnaTheme.colors
    val useOpaque = reduceTransparency || highContrast
    val backgroundColor = resolveGlassBackgroundColor(colors, reduceTransparency, highContrast)
    val borderColor = if (useOpaque) colors.inkSecondary else colors.primary.copy(alpha = 0.45f)
    val blurModifier = if (!useOpaque && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(12.dp)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clip(shape)
            .border(width = 1.dp, color = borderColor, shape = shape),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .then(blurModifier)
                .background(backgroundColor, shape),
        )
        Box(content = content)
    }
}

internal fun resolveGlassBackgroundColor(
    colors: AriadnaColorScheme,
    reduceTransparency: Boolean,
    highContrast: Boolean,
): Color = if (reduceTransparency || highContrast) {
    colors.surfaceCard
} else {
    colors.canvas.copy(alpha = 0.82f)
}
