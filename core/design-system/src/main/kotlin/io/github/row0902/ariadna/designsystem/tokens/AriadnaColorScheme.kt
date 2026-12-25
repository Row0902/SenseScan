package io.github.row0902.ariadna.designsystem.tokens

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** Semantic color roles mapped to verified WCAG 2.2 Larimar pairs. */
@Immutable
data class AriadnaColorScheme(
    val canvas: Color,
    val surfaceCard: Color,
    val surfaceDialog: Color,
    val primary: Color,
    val onPrimary: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val accentFocus: Color,
    val switchTrackOff: Color,
    val switchThumb: Color,
    val danger: Color,
    val success: Color,
    val isDark: Boolean,
) {
    companion object {
        val Light = AriadnaColorScheme(
            canvas = LarimarPrimitives.LarimarSky50,
            surfaceCard = LarimarPrimitives.LarimarVeinWhite,
            surfaceDialog = LarimarPrimitives.LarimarVeinWhite,
            primary = LarimarPrimitives.LarimarOcean700,
            onPrimary = LarimarPrimitives.LarimarVeinWhite,
            inkPrimary = LarimarPrimitives.Basalt950,
            inkSecondary = LarimarPrimitives.Basalt600,
            accentFocus = LarimarPrimitives.Cuprite700,
            switchTrackOff = LarimarPrimitives.Basalt500,
            switchThumb = LarimarPrimitives.LarimarVeinWhite,
            danger = LarimarPrimitives.CoralDangerLight,
            success = LarimarPrimitives.EmeraldSuccessLight,
            isDark = false,
        )

        val Dark = AriadnaColorScheme(
            canvas = LarimarPrimitives.Basalt900,
            surfaceCard = LarimarPrimitives.Basalt800,
            surfaceDialog = LarimarPrimitives.Basalt700,
            primary = LarimarPrimitives.LarimarTurquoise200,
            onPrimary = LarimarPrimitives.LarimarAbyss950,
            inkPrimary = LarimarPrimitives.Basalt50,
            inkSecondary = LarimarPrimitives.Basalt200,
            accentFocus = LarimarPrimitives.Amber300,
            switchTrackOff = LarimarPrimitives.Basalt400,
            switchThumb = LarimarPrimitives.Basalt900,
            danger = LarimarPrimitives.CoralDangerDark,
            success = LarimarPrimitives.EmeraldSuccessDark,
            isDark = true,
        )
    }
}
