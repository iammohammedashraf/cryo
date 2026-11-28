// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo.ui.tx

import android.app.TimePickerDialog
import android.text.format.DateFormat
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/** Personal edition: for a card purchase in installments, how many were already paid before (no transactions are made for them). */
@Composable
fun TxPaidBeforeRow(d: TxDraft) {
    if (d.isEditing || d.installments <= 1 || d.source !is io.github.h3yk0.cryo.ui.components.Source.Card) return
    androidx.compose.foundation.layout.Row(
        Modifier.padding(top = 8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
    ) {
        Text("Already paid before:")
        androidx.compose.material3.TextButton(onClick = { d.paidBefore = (d.paidBefore - 1).coerceAtLeast(0) }) { Text("-") }
        Text(d.paidBefore.toString())
        androidx.compose.material3.TextButton(onClick = { d.paidBefore = (d.paidBefore + 1).coerceAtMost(d.installments - 1) }) { Text("+") }
        Text("of " + d.installments + ", no transaction made")
    }
}

/** Personal edition: the time of the entry, next to the date. New entries start at the current time. English-only. */
@Composable
fun TxTimeChip(d: TxDraft) {
    val context = LocalContext.current
    val is24 = DateFormat.is24HourFormat(context)
    val shown = d.time.format(DateTimeFormatter.ofPattern(if (is24) "HH:mm" else "h:mm a"))
    FilterChip(
        selected = d.timeTouched,
        onClick = {
            TimePickerDialog(context, { _, h, m -> d.time = LocalTime.of(h, m); d.timeTouched = true }, d.time.hour, d.time.minute, is24).show()
        },
        label = { Text("Time $shown") },
        leadingIcon = { Icon(Icons.Rounded.Schedule, null, Modifier.size(18.dp)) },
    )
}
