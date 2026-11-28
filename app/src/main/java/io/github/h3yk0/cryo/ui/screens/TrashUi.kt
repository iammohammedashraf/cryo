// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Delete

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.data.db.TrashItem
import io.github.h3yk0.cryo.ui.components.CryoSheet
import io.github.h3yk0.cryo.ui.components.LocalContainer
import java.text.DateFormat
import java.util.Date

/** Personal edition: how long deleted items stay in the trash. 0 means never delete them automatically. */
object TrashPrefs {
    val CHOICES = listOf(7, 14, 30, 0)
    const val DEFAULT = 14
    private const val FILE = "koshari_prefs"
    private const val KEY = "trash_days"

    fun days(context: Context): Int =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getInt(KEY, DEFAULT).takeIf { it in CHOICES } ?: DEFAULT

    fun setDays(context: Context, days: Int) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putInt(KEY, days).apply()
    }

    fun name(days: Int) = if (days == 0) "Never" else "$days days"
}

/** Personal edition: the Trash row in Settings and its sheet. English-only for now (docs/PERSONAL_EDITION.md). */
@Composable
fun TrashRow() {
    var open by rememberSaveable { mutableStateOf(false) }
    SettingLink(
        Icons.Rounded.Delete, "Trash",
        "Deleted entries and debts wait here so you can bring them back",
    ) { open = true }
    if (open) TrashSheet { open = false }
}

/** Koshari 5.0: the Trash entry in the Activity top bar. */
@Composable
fun TrashAction() {
    var open by rememberSaveable { mutableStateOf(false) }
    androidx.compose.material3.IconButton(onClick = { open = true }) { androidx.compose.material3.Icon(Icons.Rounded.Delete, "Trash") }
    if (open) TrashSheet { open = false }
}

/** Set by the navigation host: opens the new-account editor. Null in isolated previews and tests. */
val LocalAddAccount = androidx.compose.runtime.staticCompositionLocalOf<(() -> Unit)?> { null }

/** A visible "Add account" button, shown under every account chip list so an account can be created from there. */
@Composable
fun AddAccountLink() {
    val go = LocalAddAccount.current ?: return
    androidx.compose.material3.TextButton(onClick = go) {
        // (plain text button, no icon)
        androidx.compose.material3.Text("Add account")
    }
}

/** Personal edition: a way to add an account from Settings, in case the Home block is hidden. */
@Composable
fun AddAccountRow() {
    val nav = io.github.h3yk0.cryo.ui.LocalNav.current
    SettingLink(
        Icons.Rounded.AccountBalance, "Add account",
        "Create a new account to log entries on",
    ) { nav.go(io.github.h3yk0.cryo.ui.Routes.accountEdit()) }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun TrashSheet(onClose: () -> Unit) {
    val c = LocalContainer.current
    val context = LocalContext.current
    var days by remember { mutableIntStateOf(TrashPrefs.days(context)) }
    var tick by remember { mutableIntStateOf(0) }
    var items by remember { mutableStateOf(emptyList<TrashItem>()) }
    var note by remember { mutableStateOf("") }
    LaunchedEffect(tick, days) {
        c.repo.purgeTrash(days)
        items = c.repo.trashOnce()
    }
    CryoSheet(onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp).verticalScroll(rememberScrollState())) {
            Text("Trash", style = MaterialTheme.typography.titleLarge)
            Text("Delete automatically after", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 12.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TrashPrefs.CHOICES.forEach { d ->
                    FilterChip(days == d, { days = d; TrashPrefs.setDays(context, d) }, label = { Text(TrashPrefs.name(d)) })
                }
            }
            if (note.isNotEmpty()) Text(note, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
            if (items.isEmpty()) {
                Text("The trash is empty.", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 16.dp))
            } else {
                TextButton(onClick = { c.launch { c.repo.emptyTrash(); tick++ } }) { Text("Empty trash") }
                items.forEach { it0 ->
                    ListItem(
                        headlineContent = { Text((if (it0.kind == "DEBT") "Debt: " else "") + it0.label) },
                        supportingContent = { Text("Deleted " + DateFormat.getDateInstance().format(Date(it0.deletedAt))) },
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = {
                            c.launch {
                                note = if (c.repo.restoreTrash(it0)) "" else "Could not restore this item."
                                tick++
                            }
                        }) { Text("Restore") }
                        TextButton(onClick = { c.launch { c.repo.deleteTrashItem(it0.id); tick++ } }) { Text("Delete forever") }
                    }
                }
            }
        }
    }
}
