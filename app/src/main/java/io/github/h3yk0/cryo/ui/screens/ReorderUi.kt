// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo.ui.screens

import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.Category
import io.github.h3yk0.cryo.domain.Ledger

/** Personal edition: small up and down arrows to reorder a list. English-only. */
@Composable
fun ReorderArrows(canUp: Boolean, canDown: Boolean, onUp: () -> Unit, onDown: () -> Unit) {
    Row {
        IconButton(onClick = onUp, enabled = canUp) { Icon(Icons.Rounded.KeyboardArrowUp, "Move up") }
        IconButton(onClick = onDown, enabled = canDown) { Icon(Icons.Rounded.KeyboardArrowDown, "Move down") }
    }
}

private fun <T> swapped(list: List<T>, index: Int, up: Boolean): List<T> {
    val j = if (up) index - 1 else index + 1
    if (index !in list.indices || j !in list.indices) return list
    return list.toMutableList().also { val a = it[index]; it[index] = it[j]; it[j] = a }
}

/** Categories next to [cat] under the same parent, in their current order. */
fun categorySiblings(l: Ledger, cat: Category): List<Category> =
    l.s.categories.filter { it.kind == cat.kind && it.parentId == cat.parentId && !it.archived }.sortedWith(compareBy({ it.sortOrder }, { it.id }))

/** The siblings that need saving after moving [cat] one step. Empty when it cannot move. */
fun reorderedCategories(l: Ledger, cat: Category, up: Boolean): List<Category> {
    val sib = categorySiblings(l, cat)
    val i = sib.indexOfFirst { it.id == cat.id }
    val moved = swapped(sib, i, up)
    if (moved === sib) return emptyList()
    return moved.mapIndexed { k, c -> c.copy(sortOrder = k) }
}

fun accountsInOrder(l: Ledger): List<Account> = fun accountsInOrder(l: Ledger): List<Account> = l.activeAccounts.sortedWith(compareBy({ it.sortOrder }, { it.id }))

fun reorderedAccounts(l: Ledger, acc: Account, up: Boolean): List<Account> {
    val all = accountsInOrder(l)
    val i = all.indexOfFirst { it.id == acc.id }
    val moved = swapped(all, i, up)
    if (moved === all) return emptyList()
    return moved.mapIndexed { k, a -> a.copy(sortOrder = k) }
}
