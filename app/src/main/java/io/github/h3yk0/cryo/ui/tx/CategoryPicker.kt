// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.tx

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.data.db.Category
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.ui.components.CryoSheet
import io.github.h3yk0.cryo.ui.components.IconBadge
import io.github.h3yk0.cryo.ui.components.categoryIcon
import io.github.h3yk0.cryo.domain.Res

/** Koshari 5.0: as categorias que a pessoa mais usou nos últimos lançamentos do mesmo tipo (as mais recentes primeiro). */
internal fun recentCategories(l: Ledger, kind: CategoryKind, limit: Int = 5): List<Category> {
    val type = if (kind == CategoryKind.INCOME) TxType.INCOME else TxType.EXPENSE
    val valid = l.categories(kind).associateBy { it.id }
    val ids = LinkedHashSet<Long>()
    for (t in l.s.txs.asReversed()) {
        if (ids.size >= limit) break
        val id = t.categoryId ?: continue
        if (t.type == type && id in valid) ids.add(id)
    }
    return ids.mapNotNull { valid[it] }
}

/** O caminho "Pai > Filha" da categoria escolhida (só o nome quando ela não tem pai). */
internal fun categoryPath(l: Ledger, c: Category): String {
    val p = c.parentId?.let { l.category[it] }
    return if (p != null) p.name + " \u203A " + c.name else c.name
}

/** Escolha de categoria: recentes de um toque e "Mais" que abre a lista com busca e pais que expandem. */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun CategoryPicker(l: Ledger, kind: CategoryKind, selectedId: Long?, onSelect: (Category) -> Unit) {
    val recents = remember(l, kind) { recentCategories(l, kind) }
    val sel = selectedId?.let { l.category[it] }
    var sheet by rememberSaveable { mutableStateOf(false) }
    val shown = if (sel != null && recents.none { it.id == sel.id }) listOf(sel) + recents.take(4) else recents
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        shown.forEach { c ->
            FilterChip(
                selected = c.id == selectedId, onClick = { onSelect(c) }, label = { Text(c.name, maxLines = 1) },
                leadingIcon = { Box(Modifier.size(10.dp).clip(CircleShape).background(Color(c.color))) },
            )
        }
        FilterChip(selected = false, onClick = { sheet = true }, label = { Text(Res.s(R.string.cat_more)) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, Modifier.size(18.dp)) })
    }
    if (sel != null && sel.parentId != null) {
        Text(categoryPath(l, sel), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
    }
    if (sheet) {
        CryoSheet(onDismissRequest = { sheet = false }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
            CategorySheetBody(l, kind, selectedId, recents) { sheet = false; onSelect(it) }
            val nav = io.github.h3yk0.cryo.ui.LocalNav.current
            TextButton(onClick = { sheet = false; nav.go(io.github.h3yk0.cryo.ui.Routes.CATEGORIES) }, modifier = Modifier.padding(horizontal = 12.dp)) { Text(Res.s(R.string.cat_manage)) }
            Spacer(Modifier.size(16.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategorySheetBody(l: Ledger, kind: CategoryKind, selectedId: Long?, recents: List<Category>, onPick: (Category) -> Unit) {
    val all = remember(l, kind) { l.categories(kind) }
    val ids = remember(all) { all.map { it.id }.toSet() }
    val tops = remember(all) { all.filter { val p = it.parentId; p == null || p !in ids } }
    val subs = remember(all) { all.filter { val p = it.parentId; p != null && p in ids }.groupBy { it.parentId ?: 0L } }
    var query by rememberSaveable { mutableStateOf("") }
    var open by rememberSaveable { mutableStateOf(all.firstOrNull { it.id == selectedId }?.parentId) }
    val q = query.trim().lowercase()
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        OutlinedTextField(
            value = query, onValueChange = { query = it }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(Res.s(R.string.txs_buscar)) },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            keyboardOptions = KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Search),
        )
        if (q.isEmpty() && recents.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 10.dp)) {
                recents.forEach { c ->
                    FilterChip(selected = c.id == selectedId, onClick = { onPick(c) }, label = { Text(c.name, maxLines = 1) },
                        leadingIcon = { Box(Modifier.size(10.dp).clip(CircleShape).background(Color(c.color))) })
                }
            }
        }
        LazyColumn(Modifier.fillMaxWidth().heightIn(max = 480.dp).padding(top = 8.dp)) {
            if (q.isNotEmpty()) {
                items(all.filter { it.name.lowercase().contains(q) }, key = { it.id }) { c ->
                    CatRow(c, c.id == selectedId, l.category[c.parentId ?: -1L]?.name, null) { onPick(c) }
                }
            } else {
                tops.forEach { p ->
                    val kids = subs[p.id].orEmpty()
                    item(key = p.id) {
                        CatRow(p, p.id == selectedId, null, if (kids.isEmpty()) null else open == p.id) {
                            if (kids.isEmpty()) onPick(p) else open = if (open == p.id) null else p.id
                        }
                    }
                    if (open == p.id) {
                        item(key = -p.id - 1) { CatRow(p, p.id == selectedId, null, null, indent = true) { onPick(p) } }
                        items(kids, key = { it.id }) { c -> CatRow(c, c.id == selectedId, null, null, indent = true) { onPick(c) } }
                    }
                }
            }
        }
        Spacer(Modifier.size(24.dp))
    }
}

@Composable
private fun CatRow(c: Category, selected: Boolean, parentName: String?, expanded: Boolean?, indent: Boolean = false, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 52.dp).clip(MaterialTheme.shapes.medium).clickable(onClick = onClick)
            .padding(start = if (indent) 28.dp else 4.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (indent) Box(Modifier.size(10.dp).clip(CircleShape).background(Color(c.color))) else IconBadge(categoryIcon(c.icon), Color(c.color), 36.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(c.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
            if (parentName != null) Text(parentName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
        if (selected) Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.primary)
        if (expanded != null) Icon(if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
