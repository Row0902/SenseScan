package io.github.row0902.ariadna.designsystem.molecules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.row0902.ariadna.designsystem.atoms.AriadnaRadioRow
import io.github.row0902.ariadna.designsystem.theme.AriadnaTheme

/** Reusable keyed selection list for options, results, and labels. */
@Composable
fun AriadnaSelectionList(
    options: List<AriadnaSelectionOption>,
    onSelect: (AriadnaSelectionOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    val itemSpacing = AriadnaTheme.spacing.xs
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(itemSpacing),
        modifier = modifier,
    ) {
        items(
            items = options,
            key = { option -> option.id },
            contentType = { "selection_option" },
        ) { option ->
            AriadnaRadioRow(
                label = option.label,
                supportingText = option.supportingText,
                selected = option.selected,
                onSelect = { onSelect(option) },
            )
        }
    }
}
