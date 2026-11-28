// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import io.github.h3yk0.cryo.ui.components.CryoButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.domain.Gam3ya
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.ui.components.AmountField
import io.github.h3yk0.cryo.ui.components.CryoSheet
import io.github.h3yk0.cryo.ui.components.LocalContainer

/** Personal edition: add a gam3ya (savings circle) from the Bills tab. English-only for now (docs/PERSONAL_EDITION.md). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Gam3yaRow(l: Ledger) {
    val c = LocalContainer.current
    var open by rememberSaveable { mutableStateOf(false) }
    TextButton(onClick = { open = true }) { Text("Add a gam3ya (savings circle)") }
    if (open) {
        var name by rememberSaveable { mutableStateOf("Gam3ya") }
        var monthly by rememberSaveable { mutableLongStateOf(0L) }
        var months by rememberSaveable { mutableStateOf("10") }
        var turn by rememberSaveable { mutableStateOf("1") }
        var day by rememberSaveable { mutableStateOf(l.today.dayOfMonth.coerceAtMost(28).toString()) }
        var paid by rememberSaveable { mutableStateOf("0") }
        var pickStart by rememberSaveable { mutableStateOf(false) }
        var startDate by androidx.compose.runtime.remember { mutableStateOf(l.today) }
        val m = months.toIntOrNull() ?: 0
        val t = turn.toIntOrNull() ?: 0
        val d = (day.toIntOrNull() ?: 1).coerceIn(1, 28)
        val p = (paid.toIntOrNull() ?: 0).coerceIn(0, m)
        val ok = Gam3ya.valid(monthly, m, t)
        val number = KeyboardOptions(keyboardType = KeyboardType.Number)
        CryoSheet(onDismissRequest = { open = false }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
            Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
                Text("Add a gam3ya", style = MaterialTheme.typography.titleLarge)
                Text(
                    "You pay the same amount every month and receive the whole pot in your turn month. It is saved as a monthly bill and a one-time income, so the forecast includes both. It starts on the date you pick.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
                )
                OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                AmountField(monthly, { monthly = it }, label = "Monthly amount")
                OutlinedTextField(months, { months = it.filter(Char::isDigit).take(3) }, label = { Text("Number of months") }, singleLine = true, keyboardOptions = number, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(turn, { turn = it.filter(Char::isDigit).take(3) }, label = { Text("Your turn (month number)") }, singleLine = true, keyboardOptions = number, modifier = Modifier.fillMaxWidth())
                TextButton(onClick = { pickStart = true }) { Text("Start: " + startDate.month.name.lowercase().replaceFirstChar { it.uppercase() } + " " + startDate.year) }
                if (pickStart) io.github.h3yk0.cryo.ui.components.DatePickerDialogField(startDate, onDismiss = { pickStart = false }, onPick = { startDate = it; pickStart = false })
                OutlinedTextField(paid, { paid = it.filter(Char::isDigit).take(3) }, label = { Text("Months already paid (no transaction is made)") }, singleLine = true, keyboardOptions = number, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(day, { day = it.filter(Char::isDigit).take(2) }, label = { Text("Payment day of month") }, singleLine = true, keyboardOptions = number, modifier = Modifier.fillMaxWidth())
                if (ok) Text("You receive " + Money.format(Gam3ya.payout(monthly, m)) + " in month " + t, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
                CryoButton(
                    onClick = {
                        val start = startDate.year * 100 + startDate.monthValue
                        val bills = Gam3ya.bills(name.trim().ifEmpty { "Gam3ya" }, monthly, m, t, start, d, p, java.util.UUID.randomUUID().toString())
                        c.launch {
                            if (runCatching { c.repo.saveBills(bills) }.isFailure) c.message("Could not save the gam3ya. Nothing was changed.")
                        }
                        open = false
                    },
                    enabled = ok,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                ) { Text("Save gam3ya") }
            }
        }
    }
}
