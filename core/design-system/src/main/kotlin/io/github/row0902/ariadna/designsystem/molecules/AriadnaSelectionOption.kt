package io.github.row0902.ariadna.designsystem.molecules

/** Domain-agnostic selectable item rendered by AriadnaSelectionList. */
data class AriadnaSelectionOption(
    val id: String,
    val label: String,
    val supportingText: String? = null,
    val selected: Boolean = false,
)
