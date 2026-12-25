package io.github.row0902.ariadna.designsystem.tokens

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.test.Test
import kotlin.test.assertTrue

class PaletteContractTest {

    @Test
    fun `light scheme meets WCAG 2 2 contrast requirements`() {
        assertPalettePairs(AriadnaColorScheme.Light, checkDialogSurface = false)
    }

    @Test
    fun `dark scheme meets WCAG 2 2 contrast requirements`() {
        assertPalettePairs(AriadnaColorScheme.Dark, checkDialogSurface = true)
    }

    @Test
    fun `spacing tokens enforce minimum touch targets and focus ring`() {
        val spacing = AriadnaSpacing.Default
        assertTrue(spacing.minTouchTarget >= 48.dp)
        assertTrue(spacing.primaryTouchTarget >= 64.dp)
        assertTrue(spacing.focusRingWidth >= 2.dp)
        assertTrue(spacing.focusRingGap >= 2.dp)
    }

    @Test
    fun `typography tokens stay scalable and readable`() {
        val type = AriadnaTypography.Default
        assertTrue(type.body.fontSize >= 16.sp)
        assertTrue(type.controlLabel.fontSize >= 16.sp)
        assertTrue(type.caption.fontSize >= 14.sp)
        assertTrue(type.primaryAction.fontSize >= 20.sp)
    }

    private fun assertPalettePairs(scheme: AriadnaColorScheme, checkDialogSurface: Boolean) {
        val pairs = buildList {
            add(Triple("primary/onPrimary", scheme.primary to scheme.onPrimary, 4.5))
            add(Triple("primary/canvas", scheme.primary to scheme.canvas, 4.5))
            add(Triple("primary/surfaceCard", scheme.primary to scheme.surfaceCard, 4.5))
            add(Triple("inkPrimary/canvas", scheme.inkPrimary to scheme.canvas, 4.5))
            add(Triple("inkPrimary/surfaceCard", scheme.inkPrimary to scheme.surfaceCard, 4.5))
            add(Triple("inkSecondary/canvas", scheme.inkSecondary to scheme.canvas, 4.5))
            add(Triple("inkSecondary/surfaceCard", scheme.inkSecondary to scheme.surfaceCard, 4.5))
            add(Triple("accentFocus/canvas", scheme.accentFocus to scheme.canvas, 4.5))
            add(Triple("accentFocus/surfaceCard", scheme.accentFocus to scheme.surfaceCard, 4.5))
            add(Triple("switchTrackOff/canvas", scheme.switchTrackOff to scheme.canvas, 3.0))
            add(Triple("switchThumb/switchTrackOff", scheme.switchThumb to scheme.switchTrackOff, 3.0))
            val statusSurface = if (checkDialogSurface) scheme.surfaceDialog else scheme.surfaceCard
            add(Triple("danger/statusSurface", scheme.danger to statusSurface, 4.5))
            add(Triple("success/statusSurface", scheme.success to statusSurface, 4.5))
            if (checkDialogSurface) {
                add(Triple("primary/surfaceDialog", scheme.primary to scheme.surfaceDialog, 4.5))
                add(Triple("accentFocus/surfaceDialog", scheme.accentFocus to scheme.surfaceDialog, 4.5))
            }
        }
        pairs.forEach { (label, colors, minimum) ->
            assertRatio(scheme.isDark, label, colors.first, colors.second, minimum)
        }
    }

    private fun assertRatio(isDark: Boolean, label: String, fg: Color, bg: Color, minimum: Double) {
        val mode = if (isDark) "dark" else "light"
        val ratio = WcagContrast.ratio(fg, bg)
        assertTrue(ratio >= minimum, "[$mode] $label ratio $ratio < $minimum")
    }
}
