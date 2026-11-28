// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.tx

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.PhraseParser
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.ui.components.CryoButton
import io.github.h3yk0.cryo.ui.components.CryoSheet
import io.github.h3yk0.cryo.ui.components.LocalSettings

/** What the bottom bar and the widget can do: open the field to type a phrase such as "lunch 25 debit". */
class PhraseLauncher(val type: () -> Unit)

/**
 * The written-phrase entry: the text field, then the confirmation sheet with what was understood.
 * (Voice input was removed in 3.6.0; this is the only quick entry left.)
 */
@Composable
fun rememberPhraseLauncher(l: Ledger?): PhraseLauncher {
    val c = io.github.h3yk0.cryo.ui.components.LocalContainer.current
    val settings = LocalSettings.current
    var draft by remember { mutableStateOf<TxDraft?>(null) }
    var typing by remember { mutableStateOf(false) }

    fun submit(t: String) {
        if (t.isBlank() || l == null) return
        draft = TxDraft.fromParsed(PhraseParser(l.parseContext(settings)).parse(t))
    }

    if (l != null) {
        draft?.let { d -> QuickConfirmSheet(d, l, onDismiss = { draft = null }, onSaved = { draft = null }) }
        if (typing) TypeSheet(onDismiss = { typing = false }, onSend = { typing = false; c.guideCount(io.github.h3yk0.cryo.domain.GuideCount.PHRASE); submit(it) })
    }
    return PhraseLauncher(type = { typing = true })
}

/** The field to type the phrase, already with the keyboard open. */
@Composable
private fun TypeSheet(onDismiss: () -> Unit, onSend: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    CryoSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.imePadding().padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
            Text(Res.s(R.string.bar_type_title), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = text, onValueChange = { text = it },
                placeholder = { Text(Res.s(R.string.quick_ex_almoco_25_debito)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { if (text.isNotBlank()) onSend(text) }),
                modifier = Modifier.fillMaxWidth().focusRequester(focus),
            )
            Spacer(Modifier.height(12.dp))
            CryoButton(onClick = { onSend(text) }, enabled = text.isNotBlank(), modifier = Modifier.fillMaxWidth().height(54.dp)) {
                Text(Res.s(R.string.debt_registrar))
            }
        }
    }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
}
