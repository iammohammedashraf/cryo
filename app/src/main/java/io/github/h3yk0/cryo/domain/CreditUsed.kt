// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo.domain

/**
 * Personal edition: how "credit used" on a card is worked out.
 * All installments (default): every purchase counts, including installments that are not billed yet.
 * Billed only: installments dated after today do not count yet.
 * The adjustment is a manual amount (can be negative) added on top, per card.
 */
object CreditUsed {
    /** Set by the UI layer: for a card id, (billedOnly, adjustment in cents). */
    @Volatile var provider: (Long) -> Pair<Boolean, Long> = { false to 0L }

    fun compute(all: Long, billed: Long, billedOnly: Boolean, adjustment: Long): Long =
        (if (billedOnly) billed else all) + adjustment
}
