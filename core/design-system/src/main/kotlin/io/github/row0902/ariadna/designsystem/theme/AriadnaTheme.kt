package io.github.row0902.ariadna.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import io.github.row0902.ariadna.designsystem.tokens.AriadnaColorScheme
import io.github.row0902.ariadna.designsystem.tokens.AriadnaShapes
import io.github.row0902.ariadna.designsystem.tokens.AriadnaSpacing
import io.github.row0902.ariadna.designsystem.tokens.AriadnaTypography

private val LocalAriadnaColors = staticCompositionLocalOf { AriadnaColorScheme.Light }
private val LocalAriadnaTypography = staticCompositionLocalOf { AriadnaTypography.Default }
private val LocalAriadnaSpacing = staticCompositionLocalOf { AriadnaSpacing.Default }
private val LocalAriadnaShapes = staticCompositionLocalOf { AriadnaShapes.Default }

/** Accessor object for active Ariadna Larimar design tokens. */
object AriadnaTheme {
    val colors: AriadnaColorScheme
        @Composable
        @ReadOnlyComposable
        get() = LocalAriadnaColors.current

    val typography: AriadnaTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalAriadnaTypography.current

    val spacing: AriadnaSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalAriadnaSpacing.current

    val shapes: AriadnaShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalAriadnaShapes.current

    @Composable
    operator fun invoke(
        darkTheme: Boolean = isSystemInDarkTheme(),
        content: @Composable () -> Unit,
    ) {
        val colors = if (darkTheme) AriadnaColorScheme.Dark else AriadnaColorScheme.Light
        val typography = AriadnaTypography.Default
        val spacing = AriadnaSpacing.Default
        val shapes = AriadnaShapes.Default

        CompositionLocalProvider(
            LocalAriadnaColors provides colors,
            LocalAriadnaTypography provides typography,
            LocalAriadnaSpacing provides spacing,
            LocalAriadnaShapes provides shapes,
        ) {
            MaterialTheme(
                colorScheme = toMaterialColorScheme(colors),
                typography = toMaterialTypography(typography),
                shapes = toMaterialShapes(shapes),
                content = content,
            )
        }
    }

    private fun toMaterialColorScheme(scheme: AriadnaColorScheme): ColorScheme =
        if (scheme.isDark) {
            darkColorScheme(
                primary = scheme.primary,
                onPrimary = scheme.onPrimary,
                background = scheme.canvas,
                onBackground = scheme.inkPrimary,
                surface = scheme.surfaceCard,
                onSurface = scheme.inkPrimary,
                surfaceVariant = scheme.surfaceDialog,
                onSurfaceVariant = scheme.inkSecondary,
                error = scheme.danger,
                outline = scheme.switchTrackOff,
            )
        } else {
            lightColorScheme(
                primary = scheme.primary,
                onPrimary = scheme.onPrimary,
                background = scheme.canvas,
                onBackground = scheme.inkPrimary,
                surface = scheme.surfaceCard,
                onSurface = scheme.inkPrimary,
                surfaceVariant = scheme.surfaceDialog,
                onSurfaceVariant = scheme.inkSecondary,
                error = scheme.danger,
                outline = scheme.switchTrackOff,
            )
        }

    private fun toMaterialTypography(type: AriadnaTypography): Typography = Typography(
        displaySmall = type.displayTitle,
        titleLarge = type.toolbarTitle,
        titleMedium = type.sectionHeading,
        labelLarge = type.primaryAction,
        bodyLarge = type.body,
        bodyMedium = type.controlLabel,
        labelMedium = type.caption,
    )

    private fun toMaterialShapes(shapes: AriadnaShapes): Shapes = Shapes(
        small = (shapes.small as? CornerBasedShape) ?: RoundedCornerShape(8.dp),
        medium = (shapes.medium as? CornerBasedShape) ?: RoundedCornerShape(12.dp),
        large = (shapes.large as? CornerBasedShape) ?: RoundedCornerShape(16.dp),
    )
}
