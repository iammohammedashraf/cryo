// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo.ui.screens

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.domain.CreditUsed
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.ui.components.AmountField
import io.github.h3yk0.cryo.ui.components.CryoButton
import io.github.h3yk0.cryo.ui.components.CryoSheet
import io.github.h3yk0.cryo.ui.components.txTitle

/** Personal edition: the "credit used" setting, kept in app preferences (not part of backups). English-only. */
object CreditUsedPrefs {
    var billedOnly by mutableStateOf(false)
    val adjust = mutableStateMapOf<Long, Long>()
    private const val FILE = "koshari_prefs"

    private var appCtx: Context? = null

    init {
        CreditUsed.provider = { id -> billedOnly to (adjust[id] ?: 0L) }
        CreditUsed.current = { if (appCtx == null) null else io.github.h3yk0.cryo.domain.CreditSettings(billedOnly, adjust.toMap()) }
        CreditUsed.applier = { s ->
            billedOnly = s.billedOnly
            adjust.clear(); adjust.putAll(s.adjust)
            appCtx?.getSharedPreferences(FILE, Context.MODE_PRIVATE)?.let { p ->
                val e = p.edit()
                p.all.keys.filter { it.startsWith("credit_adj_") }.forEach { e.remove(it) }
                e.putBoolean("credit_billed_only", s.billedOnly)
                s.adjust.forEach { (k, v) -> e.putLong("credit_adj_$k", v) }
                e.apply()
            }
        }
    }

    fun load(ctx: Context) {
        appCtx = ctx.applicationContext
        val p = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        billedOnly = p.getBoolean("credit_billed_only", false)
        p.all.forEach { (k, v) -> if (k.startsWith("credit_adj_") && v is Long) k.removePrefix("credit_adj_").toLongOrNull()?.let { adjust[it] = v } }
    }

    fun setBilledOnly(ctx: Context, v: Boolean) {
        billedOnly = v
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putBoolean("credit_billed_only", v).apply()
    }

    fun setAdjust(ctx: Context, cardId: Long, v: Long) {
        adjust[cardId] = v
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putLong("credit_adj_$cardId", v).apply()
    }
}

/** The installments of the same purchase, oldest first. */
fun installmentsOf(t: Tx, l: Ledger): List<Tx> =
    if (t.installmentGroup == null) listOf(t) else l.s.txs.filter { it.installmentGroup == t.installmentGroup }.sortedBy { it.installmentNumber }

/** Line shown under an installment row: which installment, the purchase total. */
@Composable
fun InstallmentCaption(t: Tx, l: Ledger, modifier: Modifier = Modifier) {
    if (t.installmentGroup == null || t.installmentTotal <= 1) return
    val total = installmentsOf(t, l).sumOf { it.amount }
    Text(
        "Installment ${t.installmentNumber} of ${t.installmentTotal} · purchase total ${Money.format(total)} · tap for all",
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(start = 70.dp, end = 16.dp, bottom = 6.dp),
    )
}

/** Sheet with every installment of one purchase. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PurchaseSheet(t: Tx, l: Ledger, onEdit: (Tx) -> Unit, onDismiss: () -> Unit) {
    val all = installmentsOf(t, l)
    CryoSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
            Text(txTitle(t, l), style = MaterialTheme.typography.titleLarge)
            Text(
                "Purchase total ${Money.format(all.sumOf { it.amount })} in ${t.installmentTotal.coerceAtLeast(1)} installments",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 12.dp),
            )
            all.forEach { x ->
                Row(Modifier.fillMaxWidth().clickable { onEdit(x) }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${x.installmentNumber} of ${x.installmentTotal} · ${x.date}", Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                    Text(Money.format(x.amount), style = MaterialTheme.typography.bodyLarge)
                }
            }
            Text("Tap an installment to edit it.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** How credit used is counted, with a manual adjustment. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreditUsedControl(cardId: Long, modifier: Modifier = Modifier) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var open by rememberSaveable { mutableStateOf(false) }
    Column(modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
        TextButton(onClick = { open = true }) { Text("Credit used: " + (if (CreditUsedPrefs.billedOnly) "billed only" else "all installments") + " (change)") }
    }
    if (open) {
        var sub by rememberSaveable { mutableStateOf((CreditUsedPrefs.adjust[cardId] ?: 0L) < 0) }
        var cents by rememberSaveable { mutableStateOf(kotlin.math.abs(CreditUsedPrefs.adjust[cardId] ?: 0L)) }
        CryoSheet(onDismissRequest = { open = false }) {
            Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Credit used counts", style = MaterialTheme.typography.titleLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !CreditUsedPrefs.billedOnly, onClick = { CreditUsedPrefs.setBilledOnly(ctx, false) }, label = { Text("All installments") })
                    FilterChip(selected = CreditUsedPrefs.billedOnly, onClick = { CreditUsedPrefs.setBilledOnly(ctx, true) }, label = { Text("Billed only") })
                }
                Text(
                    "All installments counts every installment of every purchase, even future ones. Billed only counts installments dated today or earlier. It is saved in backups too.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text("Manual adjustment for this card", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !sub, onClick = { sub = false }, label = { Text("Add") })
                    FilterChip(selected = sub, onClick = { sub = true }, label = { Text("Subtract") })
                }
                AmountField(cents, { cents = it })
                CryoButton(onClick = { CreditUsedPrefs.setAdjust(ctx, cardId, if (sub) -cents else cents); open = false }, modifier = Modifier.fillMaxWidth()) { Text("Save") }
                OutlinedButton(onClick = { CreditUsedPrefs.setAdjust(ctx, cardId, 0L); open = false }, modifier = Modifier.fillMaxWidth()) { Text("Remove adjustment") }
            }
        }
    }
}
