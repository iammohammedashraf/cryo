// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo.domain

/** Personal edition: the amount that counts towards the budget alert when an expense is saved. It is the saved amount (with the fee), never the typed one. */
object AlertAmount {
    /** What this save adds to the category: the saved amount minus what the edited expense already had in the same category. */
    fun added(saved: Long, previous: Long?): Long = saved - (previous ?: 0L)

    /** A new card purchase in installments only adds the first installment to the month. */
    fun firstInstallment(saved: Long, installments: Int): Long = CardMath.split(saved, installments).first()
}
