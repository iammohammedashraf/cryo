// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo.ui.screens

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Personal edition: pure black background in the dark theme. Saved on the phone, not in backups. English-only. */
object BlackLook {
    var on by mutableStateOf(false)
    private const val FILE = "koshari_prefs"

    fun load(ctx: Context) { on = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).getBoolean("black_look", false) }

    fun set(ctx: Context, v: Boolean) {
        on = v
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putBoolean("black_look", v).apply()
    }
}

/** Dark colors with a pure black background and near-black cards, when the option is on. */
fun blackened(scheme: ColorScheme, dark: Boolean): ColorScheme =
    if (!dark || !BlackLook.on) scheme else scheme.copy(
        background = Color.Black, surface = Color.Black,
        surfaceContainerLowest = Color.Black, surfaceContainerLow = Color(0xFF0B0B0B),
        surfaceContainer = Color(0xFF111111), surfaceContainerHigh = Color(0xFF181818), surfaceContainerHighest = Color(0xFF202020),
    )

@Composable
fun BlackLookSwitch() {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Pure black background", style = MaterialTheme.typography.bodyLarge)
            Text("Used when the theme is dark.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = BlackLook.on, onCheckedChange = { BlackLook.set(ctx, it) })
    }
}
