// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.data.db.Category
import io.github.h3yk0.cryo.domain.CategoryTree
import io.github.h3yk0.cryo.ui.components.FieldLabel

/** Personal edition: pick the parent of a sub-category. English-only for now (docs/PERSONAL_EDITION.md). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParentPicker(all: List<Category>, self: Category?, selected: Long?, onSelect: (Long?) -> Unit) {
    val choices = CategoryTree.parentChoices(all, self)
    if (choices.isEmpty()) return
    FieldLabel("Parent category")
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected == null, { onSelect(null) }, label = { Text("None") })
        choices.forEach { c -> FilterChip(selected == c.id, { onSelect(c.id) }, label = { Text(c.name) }) }
    }
}
