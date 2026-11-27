// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo.domain

/**
 * Personal edition: balance correction. The current balance is opening balance plus all transactions, so the
 * correction moves the opening balance by the difference. No transaction is created and reports stay untouched.
 */
object BalanceFix {
    fun newInitialBalance(initial: Long, current: Long, target: Long): Long = initial + (target - current)
}
