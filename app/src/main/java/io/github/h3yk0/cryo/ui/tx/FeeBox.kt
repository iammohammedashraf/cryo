// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo.ui.tx

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.ui.components.AmountField

/**
 * Personal edition: "Extra fees?" tick box on a new transaction. When ticked, a fee field appears.
 * Expense: the fee is added to the amount. Income: the fee is taken off the amount received.
 * Transfer: the fee is saved as a separate expense on the source account. English-only for now (docs/PERSONAL_EDITION.md).
 */
@Composable
fun FeeBox(d: TxDraft) {
    if (d.original != null || d.type !in listOf(TxType.EXPENSE, TxType.INCOME, TxType.TRANSFER)) return
    var on by rememberSaveable { mutableStateOf(d.fee > 0L) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = on, onCheckedChange = { on = it; if (!it) d.fee = 0L })
        Text("Extra fees?")
    }
    if (on) AmountField(d.fee, { d.fee = it }, label = "Fee amount")
}
