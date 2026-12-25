package io.github.row0902.ariadna.designsystem.tokens

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** Corner shape tokens for chips, buttons, cards, and glass capsules. */
@Immutable
data class AriadnaShapes(
    val small: Shape,
    val medium: Shape,
    val large: Shape,
) {
    companion object {
        val Default = AriadnaShapes(
            small = RoundedCornerShape(8.dp),
            medium = RoundedCornerShape(12.dp),
            large = RoundedCornerShape(16.dp),
        )
    }
}
