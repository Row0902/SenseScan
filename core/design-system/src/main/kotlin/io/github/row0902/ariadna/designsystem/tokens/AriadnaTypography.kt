package io.github.row0902.ariadna.designsystem.tokens

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Scalable sp-based type scale with no forced all-caps styling. */
@Immutable
data class AriadnaTypography(
    val displayTitle: TextStyle,
    val toolbarTitle: TextStyle,
    val primaryAction: TextStyle,
    val sectionHeading: TextStyle,
    val body: TextStyle,
    val controlLabel: TextStyle,
    val caption: TextStyle,
) {
    companion object {
        val Default = AriadnaTypography(
            displayTitle = TextStyle(fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold),
            toolbarTitle = TextStyle(fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
            primaryAction = TextStyle(fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold),
            sectionHeading = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold),
            body = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal),
            controlLabel = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium),
            caption = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
        )
    }
}
