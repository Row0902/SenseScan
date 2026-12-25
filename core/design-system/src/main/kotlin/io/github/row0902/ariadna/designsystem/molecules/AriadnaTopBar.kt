package io.github.row0902.ariadna.designsystem.molecules

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import io.github.row0902.ariadna.designsystem.atoms.AriadnaHeading
import io.github.row0902.ariadna.designsystem.atoms.AriadnaHeadingLevel
import io.github.row0902.ariadna.designsystem.atoms.ariadnaFocusRing
import io.github.row0902.ariadna.designsystem.theme.AriadnaTheme

/** Top app bar with heading semantics and optional back button. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AriadnaTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    backContentDescription: String? = null,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val colors = AriadnaTheme.colors
    val minTouch = AriadnaTheme.spacing.minTouchTarget
    val shape = AriadnaTheme.shapes.small
    TopAppBar(
        title = {
            AriadnaHeading(text = title, level = AriadnaHeadingLevel.Toolbar)
        },
        navigationIcon = {
            if (onNavigateBack != null) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .sizeIn(minWidth = minTouch, minHeight = minTouch)
                        .ariadnaFocusRing(shape = shape)
                        .semantics {
                            role = Role.Button
                            if (backContentDescription != null) {
                                contentDescription = backContentDescription
                            }
                        },
                ) {
                    Text(
                        text = "\u2190",
                        style = AriadnaTheme.typography.toolbarTitle,
                        color = colors.inkPrimary,
                    )
                }
            }
        },
        actions = trailing,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colors.canvas,
            titleContentColor = colors.inkPrimary,
            navigationIconContentColor = colors.inkPrimary,
            actionIconContentColor = colors.inkPrimary,
        ),
        modifier = modifier,
    )
}
