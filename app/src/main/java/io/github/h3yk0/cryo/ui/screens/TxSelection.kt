// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.ui.components.LocalContainer
import java.time.LocalDate

/** Personal edition: the bar that shows while transactions are selected (long press a row to start). English-only. */
@Composable
fun TxSelectionBar(shown: List<Tx>, selected: Set<Long>, today: LocalDate, onSelected: (Set<Long>) -> Unit) {
    val c = LocalContainer.current
    val chosen = shown.filter { it.id in selected }
    val pending = chosen.filter { it.date.isAfter(today) }
    Surface(tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text("${chosen.size} selected", style = MaterialTheme.typography.titleSmall)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = { onSelected(shown.map { it.id }.toSet()) }) { Text("Select all") }
                if (pending.isNotEmpty()) {
                    TextButton(onClick = {
                        val before = pending
                        onSelected(emptySet())
                        c.launch {
                            before.forEach { c.repo.saveTx(it.copy(date = today)) }
                            c.message("Marked ${before.size} as paid", "Undo") { before.forEach { c.repo.saveTx(it) } }
                        }
                    }) { Text("Mark paid") }
                }
                TextButton(onClick = {
                    val gone = chosen
                    onSelected(emptySet())
                    c.launch {
                        c.repo.trashTxs(gone)
                        gone.forEach { c.repo.deleteTx(it) }
                        c.message("Moved ${gone.size} to trash", "Undo") { c.repo.restore(gone) }
                    }
                }) { Text("Delete") }
                TextButton(onClick = { onSelected(emptySet()) }) { Text("Cancel") }
            }
        }
    }
}
