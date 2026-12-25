package io.github.row0902.ariadna.designsystem.atoms

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics

/** Secondary action exposed through screen-reader custom actions. */
data class AriadnaActionItem(
    val label: String,
    val onClick: () -> Unit,
)

fun Modifier.ariadnaCustomActions(actions: List<AriadnaActionItem>): Modifier {
    if (actions.isEmpty()) return this
    return semantics {
        customActions = actions.map { item ->
            CustomAccessibilityAction(label = item.label) {
                item.onClick()
                true
            }
        }
    }
}
