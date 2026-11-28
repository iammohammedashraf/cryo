// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.ui.theme.CryoTheme

/** Personal edition: the rounded, tinted icon tile used for categories, accounts and cards. */
@Composable
fun TintedTile(icon: ImageVector, color: Color, size: Dp = 40.dp, contentDescription: String? = null) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.3f))
            .background(color.copy(alpha = if (CryoTheme.colors.isDark) 0.20f else 0.14f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription, tint = color.forBadge(), modifier = Modifier.size(size * 0.55f))
    }
}

