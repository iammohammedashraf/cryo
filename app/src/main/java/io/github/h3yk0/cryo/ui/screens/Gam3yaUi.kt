// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.Alignment
import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.ui.components.MoneyText
import io.github.h3yk0.cryo.ui.components.rememberEngine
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

@Composable
private fun CommitLine(title: String, sub: String?, onClick: () -> Unit, value: (@Composable () -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
            if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
        }
        if (value != null) value()
    }
}

/** Koshari 5.0: Plan > Commitments. "I owe" (debts, payoff plan, subscriptions, Gam3ya) and "Owed to me" (receivables). */
@Composable
fun CommitmentsTab(l: Ledger, onOpenUpcoming: () -> Unit) {
    val nav = io.github.h3yk0.cryo.ui.LocalNav.current
    val ov = l.debtOverview
    val ym = java.time.YearMonth.of(l.today.year, l.today.monthValue)
    val receivable = l.billStatuses(ym).filter { it.bill.kind == io.github.h3yk0.cryo.data.db.CategoryKind.INCOME }
    val group = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp).background(MaterialTheme.colorScheme.surfaceContainer, androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text(Res.s(R.string.commit_i_owe), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(group) {
            CommitLine(Res.s(R.string.home_debts), Res.s(R.string.commit_debts_sub, ov.open.size), { nav.go(io.github.h3yk0.cryo.ui.Routes.DEBTS) }) {
                MoneyText(ov.total, style = MaterialTheme.typography.titleMedium)
            }
            HorizontalDivider(Modifier.padding(horizontal = 14.dp))
            CommitLine(Res.s(R.string.commit_payoff), Res.s(R.string.commit_payoff_sub), { nav.go(io.github.h3yk0.cryo.ui.Routes.DEBT_PLAN) })
            HorizontalDivider(Modifier.padding(horizontal = 14.dp))
            CommitLine(Res.s(R.string.commit_recurring), Res.s(R.string.commit_recurring_sub), { nav.go(io.github.h3yk0.cryo.ui.Routes.RECURRING) })
        }
        Text(Res.s(R.string.commit_gam3ya), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(group.padding(horizontal = 14.dp, vertical = 8.dp)) {
            Text(Res.s(R.string.commit_gam3ya_sub), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Gam3yaList(l)
            Gam3yaRow(l)
        }
        Text(Res.s(R.string.commit_owed_to_me), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(group) {
            CommitLine(Res.s(R.string.commit_receivables), Res.s(R.string.commit_receivables_sub, receivable.size), onOpenUpcoming) {
                MoneyText(receivable.sumOf { it.bill.amount }, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

/** Koshari 5.0: the top of Plan > Upcoming: safe to spend, the three-month cash-flow plan and the card statements. */
@Composable
fun UpcomingTop(l: Ledger) {
    val nav = io.github.h3yk0.cryo.ui.LocalNav.current
    val settings = io.github.h3yk0.cryo.ui.components.LocalSettings.current
    val engine = rememberEngine()
    val months = engine?.projection?.cashFlow?.take(3).orEmpty()
    val group = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer, androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (months.isNotEmpty()) {
            val safe = months.first().safeToSpend(settings.minimumCashReserve)
            Column(group.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text(Res.s(R.string.upcoming_safe), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                MoneyText(safe, style = MaterialTheme.typography.headlineMedium, color = if (safe >= 0) MaterialTheme.colorScheme.onSurface else io.github.h3yk0.cryo.ui.theme.CryoTheme.colors.expense)
            }
            ThreeMonthPlanCard(months)
        }
        if (l.activeCards.isNotEmpty()) {
            Text(Res.s(R.string.upcoming_cards), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Column(group) {
                l.activeCards.forEachIndexed { i, card ->
                    if (i > 0) HorizontalDivider(Modifier.padding(horizontal = 14.dp))
                    val inv = l.focusInvoice(card)
                    val st = inv.status(l.today)
                    CommitLine(card.name, invoiceStatusText(st, inv.due, l), { nav.go(io.github.h3yk0.cryo.ui.Routes.card(card.id)) }) {
                        MoneyText(if (st == io.github.h3yk0.cryo.domain.InvoiceStatus.OPEN) inv.total else inv.remaining, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}


/** Koshari 5.0: the Gam3ya management list: each circle with its monthly payment, last month and payout, and a remove action. */
@Composable
private fun Gam3yaList(l: Ledger) {
    val c = LocalContainer.current
    val groups = l.s.bills.filter { it.gam3yaGroup != null }.groupBy { it.gam3yaGroup }
    var removing by rememberSaveable { mutableStateOf<String?>(null) }
    for ((g, list) in groups) {
        val pay = list.firstOrNull { it.kind == io.github.h3yk0.cryo.data.db.CategoryKind.EXPENSE }
        val payout = list.firstOrNull { it.kind == io.github.h3yk0.cryo.data.db.CategoryKind.INCOME }
        val title = pay?.name ?: payout?.name?.removeSuffix(" payout") ?: "Gam3ya"
        val sub = buildString {
            if (pay != null && pay.endYm > 0) append("Ends " + (pay.endYm % 100) + "/" + (pay.endYm / 100))
            if (payout != null) { if (isNotEmpty()) append(" · "); append("Payout " + Money.format(payout.amount) + " on " + (payout.startYm % 100) + "/" + (payout.startYm / 100)) }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
                if (sub.isNotEmpty()) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
            }
            if (pay != null) MoneyText(pay.amount, style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = { removing = g }) { Text("Remove") }
        }
    }
    if (removing != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { removing = null },
            title = { Text("Remove this gam3ya?") },
            text = { Text("Its monthly bill and payout bill are removed. Transactions you already recorded stay.") },
            confirmButton = {
                TextButton(onClick = {
                    val g = removing
                    removing = null
                    c.launch { groups[g]?.forEach { b -> runCatching { c.repo.deleteBill(b) } } }
                }) { Text("Remove") }
            },
            dismissButton = { TextButton(onClick = { removing = null }) { Text("Cancel") } },
        )
    }
}
