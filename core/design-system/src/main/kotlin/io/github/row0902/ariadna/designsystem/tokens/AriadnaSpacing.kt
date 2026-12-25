package io.github.row0902.ariadna.designsystem.tokens

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Spacing, touch-target, and focus-ring metrics on a 4dp grid. */
@Immutable
data class AriadnaSpacing(
    val xxs: Dp,
    val xs: Dp,
    val sm: Dp,
    val md: Dp,
    val lg: Dp,
    val xl: Dp,
    val minTouchTarget: Dp,
    val primaryTouchTarget: Dp,
    val focusRingWidth: Dp,
    val focusRingGap: Dp,
) {
    companion object {
        val Default = AriadnaSpacing(
            xxs = 4.dp,
            xs = 8.dp,
            sm = 12.dp,
            md = 16.dp,
            lg = 24.dp,
            xl = 32.dp,
            minTouchTarget = 48.dp,
            primaryTouchTarget = 64.dp,
            focusRingWidth = 2.dp,
            focusRingGap = 2.dp,
        )
    }
}
