// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.ui.components.CryoButton
import io.github.h3yk0.cryo.ui.components.CryoSheet

/** Pick which installments of the month's bill to pay now; hands back the ticked total. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickInstallmentsButton(items: List<Tx>, modifier: Modifier = Modifier, onPay: (Long) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    var ticked by rememberSaveable { mutableStateOf(setOf<Long>()) }
    val rows = items.filter { it.type == io.github.h3yk0.cryo.data.db.TxType.EXPENSE }.sortedBy { it.date }
    if (rows.isEmpty()) return
    TextButton(onClick = { ticked = emptySet(); open = true }, modifier = modifier) { Text("Pick installments to pay") }
    if (open) {
        val total = rows.filter { it.id in ticked }.sumOf { it.amount }
        CryoSheet(onDismissRequest = { open = false }) {
            Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
                Text("Pick what to pay", style = MaterialTheme.typography.titleLarge)
                Text("Unticked installments stay on this bill and add up with the next one.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 8.dp))
                rows.forEach { x ->
                    Row(Modifier.fillMaxWidth().clickable { ticked = if (x.id in ticked) ticked - x.id else ticked + x.id }, verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material3.Checkbox(checked = x.id in ticked, onCheckedChange = { ticked = if (it) ticked + x.id else ticked - x.id })
                        Text(if (x.installmentGroup != null) "${x.description.ifBlank { "Purchase" }} (${x.installmentNumber}/${x.installmentTotal})" else x.description.ifBlank { "Purchase" }, Modifier.weight(1f))
                        Text(Money.format(x.amount))
                    }
                }
                CryoButton(onClick = { open = false; onPay(total) }, enabled = total > 0, modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) { Text("Pay " + Money.format(total)) }
            }
        }
    }
}
