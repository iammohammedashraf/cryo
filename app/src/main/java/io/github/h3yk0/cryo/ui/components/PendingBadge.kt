// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.Ledger

/**
 * Personal edition: a tappable "Pending" badge on a future-dated income or expense. Tapping it marks the entry as paid
 * (or collected): its date moves to today, so it counts in the balance from now on. Until then it stays out of the
 * balance (the ledger ignores entries dated after today). English-only for now (docs/PERSONAL_EDITION.md).
 */
@Composable
fun PendingBadge(t: Tx, l: Ledger) {
    if (t.cardId != null || t.accountId == null || (t.type != TxType.EXPENSE && t.type != TxType.INCOME)) return
    val c = LocalContainer.current
    val label = if (t.type == TxType.INCOME) "Pending, tap to collect" else "Pending, tap to pay"
    Surface(
        onClick = { c.launch { c.repo.saveTx(t.copy(date = l.today)) } },
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        modifier = Modifier.padding(top = 4.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
    }
}
