// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo.domain

/**
 * Personal edition: how "credit used" on a card is worked out.
 * All installments (default): every purchase counts, including installments that are not billed yet.
 * Billed only: installments dated after today do not count yet.
 * The adjustment is a manual amount (can be negative) added on top, per card.
 */
/** The "credit used" choices, as saved in a backup: one global switch and a manual adjustment (cents, can be negative) per card. */
data class CreditSettings(val billedOnly: Boolean = false, val adjust: Map<Long, Long> = emptyMap())

object CreditUsed {
    /** Set by the UI layer: for a card id, (billedOnly, adjustment in cents). */
    @Volatile var provider: (Long) -> Pair<Boolean, Long> = { false to 0L }

    /** Set by the UI layer: the settings as they are now (written into backups). */
    @Volatile var current: () -> CreditSettings = { CreditSettings() }

    /** Set by the UI layer: stores restored settings. */
    @Volatile var applier: (CreditSettings) -> Unit = {}

    /** Called after a backup is restored. Old backups carry no settings and leave the current ones alone. */
    fun restore(s: CreditSettings?) { if (s != null) applier(s) }

    fun compute(all: Long, billed: Long, billedOnly: Boolean, adjustment: Long): Long =
        (if (billedOnly) billed else all) + adjustment
}
