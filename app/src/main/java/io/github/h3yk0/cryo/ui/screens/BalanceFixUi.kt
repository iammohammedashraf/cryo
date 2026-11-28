// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import io.github.h3yk0.cryo.ui.components.CryoButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.domain.BalanceFix
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.ui.components.AmountField
import io.github.h3yk0.cryo.ui.components.CryoSheet
import io.github.h3yk0.cryo.ui.components.LocalContainer

/** Personal edition: easy balance correction on an account page. English-only for now (docs/PERSONAL_EDITION.md). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BalanceFixRow(l: Ledger, a: Account) {
    val c = LocalContainer.current
    var open by rememberSaveable { mutableStateOf(false) }
    TextButton(onClick = { open = true }, modifier = Modifier.padding(horizontal = 8.dp)) { Text("Correct balance") }
    if (open) {
        val current = l.balance(a.id)
        var target by rememberSaveable { mutableLongStateOf(current.coerceAtLeast(0L)) }
        CryoSheet(onDismissRequest = { open = false }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
            Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
                Text("Correct balance", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Type what the account really holds now. Koshari moves the opening balance by the difference, so your income and expense reports stay as they are.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
                )
                AmountField(target, { target = it }, label = "Real balance")
                Text("Difference: " + Money.format(target - current), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
                CryoButton(
                    onClick = {
                        c.launch { c.repo.saveAccount(a.copy(initialBalance = BalanceFix.newInitialBalance(a.initialBalance, current, target))) }
                        open = false
                    },
                    enabled = target != current,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                ) { Text("Save correction") }
            }
        }
    }
}
