// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo.ui.screens

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.ui.Navigator
import io.github.h3yk0.cryo.ui.Routes
import io.github.h3yk0.cryo.ui.components.CryoSheet
import io.github.h3yk0.cryo.ui.components.ShortcutItem
import io.github.h3yk0.cryo.ui.components.Shortcuts

/** One place the app can take you to. Every feature can be a shortcut on Home. */
class Feature(val id: String, val label: String, val icon: ImageVector, val onClick: () -> Unit)

/** Personal edition: which shortcuts show on Home, and in what order (saved on this phone). */
object ShortcutPrefs {
    val DEFAULT = listOf("transfer", "import", "invoice", "bills", "goals", "budgets", "debts", "loans", "gam3ya")
    private const val FILE = "koshari_prefs"
    private const val KEY = "home_shortcuts"

    fun ids(context: Context): List<String> {
        val raw = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY, null) ?: return DEFAULT
        return raw.split(',').filter { it.isNotBlank() }
    }

    fun save(context: Context, ids: List<String>) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putString(KEY, ids.joinToString(",")).apply()
    }

    /** Moves the item at [index] by [delta] places, never past either end. */
    fun move(ids: List<String>, index: Int, delta: Int): List<String> {
        val to = index + delta
        if (index !in ids.indices || to !in ids.indices) return ids
        val out = ids.toMutableList()
        val item = out.removeAt(index)
        out.add(to, item)
        return out
    }
}

/** Personal edition: everything the app can open, in one list. English-only for now (docs/PERSONAL_EDITION.md). */
fun features(l: Ledger, nav: Navigator, onShopping: (() -> Unit)?): List<Feature> = listOfNotNull(
    Feature("new", Res.s(R.string.home_shortcut_new), Icons.Rounded.Add) { nav.go(Routes.txNew()) },
    Feature("import", Res.s(R.string.home_shortcut_import), Icons.Rounded.UploadFile) { nav.go(Routes.import()) },
    Feature("transfer", Res.s(R.string.home_shortcut_transfer), Icons.Rounded.SwapHoriz) { nav.go(Routes.txNew(TxType.TRANSFER)) },
    onShopping?.let { Feature("shopping", Res.s(R.string.home_shortcut_shopping), Icons.Rounded.ShoppingCart, it) },
    l.activeCards.takeIf { it.isNotEmpty() }?.let { cards ->
        Feature("invoice", Res.s(R.string.home_shortcut_invoice), Icons.Rounded.CreditCard) {
            if (cards.size == 1) nav.go(Routes.card(cards.single().id)) else nav.go(Routes.WALLET)
        }
    },
    Feature("bills", Res.s(R.string.home_shortcut_bills), Icons.Rounded.EventRepeat) { nav.open(Routes.plan(0)) },
    Feature("goals", Res.s(R.string.home_shortcut_goals), Icons.Rounded.Savings) { nav.open(Routes.plan(2)) },
    Feature("budgets", Res.s(R.string.home_shortcut_budgets), Icons.Rounded.PieChart) { nav.open(Routes.plan(1)) },
    Feature("debts", Res.s(R.string.home_shortcut_debts), Icons.Rounded.RequestQuote) { nav.go(Routes.DEBTS) },
    Feature("loans", "Loans", Icons.Rounded.Payments) { nav.go(Routes.DEBTS) },
    Feature("gam3ya", "Gam3ya", Icons.Rounded.Groups) { nav.open(Routes.plan(3)) },
    Feature("txs", "All transactions", Icons.Rounded.Payments) { nav.go(Routes.txs()) },
    Feature("wallet", "Wallet", Icons.Rounded.AccountBalanceWallet) { nav.open(Routes.WALLET) },
    Feature("insights", "Insights", Icons.Rounded.Insights) { nav.open(Routes.INSIGHTS) },
    Feature("recurring", "Recurring", Icons.Rounded.Autorenew) { nav.go(Routes.RECURRING) },
    Feature("debtplan", "Debt payoff plan", Icons.Rounded.RequestQuote) { nav.go(Routes.DEBT_PLAN) },
    Feature("categories", "Categories", Icons.Rounded.Category) { nav.go(Routes.CATEGORIES) },
    Feature("alerts", "Alerts", Icons.Rounded.Notifications) { nav.go(Routes.ALERT_SETTINGS) },
    Feature("backup", "Backup", Icons.Rounded.Backup) { nav.go(Routes.AUTO_BACKUP) },
    Feature("settings", "Settings and trash", Icons.Rounded.Settings) { nav.go(Routes.SETTINGS) },
)

/** The Home shortcut row: your chosen shortcuts, then a More tile that opens the Features sheet. */
@Composable
fun HomeShortcutRow(l: Ledger, nav: Navigator, onShopping: (() -> Unit)?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var ids by remember { mutableStateOf(ShortcutPrefs.ids(context)) }
    var showAll by rememberSaveable { mutableStateOf(false) }
    val all = features(l, nav, onShopping).filter { it.id != "new" }
    val byId = all.associateBy { it.id }
    val items = ids.filter { it != "new" }.mapNotNull { byId[it] }.take(3).map { ShortcutItem(it.label, it.icon, it.onClick) } +
        ShortcutItem("More", Icons.Rounded.MoreHoriz) { showAll = true }
    Shortcuts(items, modifier)
    if (showAll) {
        FeaturesSheet(all, ids, { ids = it; ShortcutPrefs.save(context, it) }) { showAll = false }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FeaturesSheet(all: List<Feature>, ids: List<String>, onIds: (List<String>) -> Unit, onClose: () -> Unit) {
    var edit by rememberSaveable { mutableStateOf(false) }
    val byId = all.associateBy { it.id }
    CryoSheet(onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.padding(horizontal = 12.dp).padding(bottom = 24.dp).verticalScroll(rememberScrollState())) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (edit) "Edit shortcuts" else "Features", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = { edit = !edit }) { Text(if (edit) "Done" else "Edit shortcuts") }
            }
            if (!edit) {
                all.forEach { f ->
                    ListItem(
                        headlineContent = { Text(f.label) },
                        leadingContent = { Icon(f.icon, null, tint = MaterialTheme.colorScheme.primary) },
                        modifier = Modifier.clickable { onClose(); f.onClick() },
                    )
                }
            } else {
                Text("On Home, in this order", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(start = 8.dp, top = 8.dp))
                ids.forEachIndexed { i, id ->
                    val f = byId[id] ?: return@forEachIndexed
                    ListItem(
                        headlineContent = { Text(f.label) },
                        leadingContent = { Icon(f.icon, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingContent = {
                            Row {
                                TextButton(onClick = { onIds(ShortcutPrefs.move(ids, i, -1)) }, enabled = i > 0) { Text("Up") }
                                TextButton(onClick = { onIds(ShortcutPrefs.move(ids, i, 1)) }, enabled = i < ids.size - 1) { Text("Down") }
                                TextButton(onClick = { onIds(ids.filterIndexed { j, _ -> j != i }) }) { Text("Remove") }
                            }
                        },
                    )
                }
                Text("Not on Home", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(start = 8.dp, top = 12.dp))
                all.filter { it.id !in ids }.forEach { f ->
                    ListItem(
                        headlineContent = { Text(f.label) },
                        leadingContent = { Icon(f.icon, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingContent = { TextButton(onClick = { onIds(ids + f.id) }) { Text("Add") } },
                    )
                }
            }
        }
    }
}
