package io.github.row0902.ariadna.designsystem.organisms

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.row0902.ariadna.designsystem.molecules.AriadnaTopBar
import io.github.row0902.ariadna.designsystem.theme.AriadnaTheme

/** Edge-to-edge layout shell propagating safe-drawing insets to screen content. */
@Composable
fun AriadnaScaffold(
    modifier: Modifier = Modifier,
    title: String? = null,
    onNavigateBack: (() -> Unit)? = null,
    backContentDescription: String? = null,
    trailing: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        containerColor = AriadnaTheme.colors.canvas,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            if (title != null) {
                AriadnaTopBar(
                    title = title,
                    onNavigateBack = onNavigateBack,
                    backContentDescription = backContentDescription,
                    trailing = trailing,
                )
            }
        },
        content = content,
    )
}
