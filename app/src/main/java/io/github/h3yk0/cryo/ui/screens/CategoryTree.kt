// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.data.db.Category
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Money
import java.time.YearMonth

/** Personal edition: this month's activity of one category (and its sub-categories), for the tree view. */
data class CategoryMonth(val count: Int, val total: Long)

private fun isThisMonth(t: Tx, l: Ledger): Boolean = YearMonth.from(t.date) == YearMonth.from(l.today)

fun categoryMonth(l: Ledger, ids: Set<Long>): CategoryMonth {
    val txs = l.s.txs.filter { it.categoryId in ids && isThisMonth(it, l) && it.type != io.github.h3yk0.cryo.data.db.TxType.CARD_PAYMENT }
    return CategoryMonth(txs.size, txs.sumOf { it.amount })
}

/** Share of [part] in [whole], as a whole percent (0 when the whole is zero). */
fun percentOf(part: Long, whole: Long): Int = if (whole <= 0) 0 else ((part * 100.0) / whole).toInt()

@Composable
fun TagChip(text: String, tint: Color) {
    Text(
        text, style = MaterialTheme.typography.labelSmall, color = tint,
        modifier = Modifier.clip(RoundedCornerShape(50)).background(tint.copy(alpha = 0.16f)).padding(horizontal = 8.dp, vertical = 2.dp),
    )
}

/** Name plus small chips: transactions this month and, for a sub-category, its share of the parent. */
@Composable
fun CategoryHeadline(l: Ledger, cat: Category) {
    val tint = Color(cat.color)
    val parent = cat.parentId?.let { l.category[it] }
    val family = if (parent == null) l.s.categories.filter { it.parentId == cat.id }.map { it.id }.toSet() + cat.id else setOf(cat.id)
    val mine = categoryMonth(l, family)
    val whole = if (parent != null) categoryMonth(l, l.s.categories.filter { it.parentId == parent.id }.map { it.id }.toSet() + parent.id).total else mine.total
    Column {
        Text(cat.name)
        Row(Modifier.padding(top = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TagChip(if (mine.count == 1) "1 transaction" else "${mine.count} transactions", tint)
            if (mine.total > 0) TagChip(Money.format(mine.total), tint)
            if (parent != null && whole > 0) TagChip("${percentOf(mine.total, whole)}% of ${parent.name}", tint)
        }
    }
}
