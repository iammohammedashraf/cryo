// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo.domain

import io.github.h3yk0.cryo.data.db.Bill
import io.github.h3yk0.cryo.data.db.CategoryKind

/**
 * Personal edition: a gam3ya (rotating savings circle). Each month the member pays [monthly]; in their turn month they
 * receive monthly times months. It is saved as two ordinary fixed bills, so the planner and forecast pick it up:
 * a monthly expense bill that ends after the last payment, and a one-month income bill in the turn month.
 */
object Gam3ya {
    /** [ym] is year*100+month. */
    fun addMonths(ym: Int, n: Int): Int {
        val total = (ym / 100) * 12 + (ym % 100 - 1) + n
        return (total / 12) * 100 + total % 12 + 1
    }

    fun payout(monthly: Long, months: Int): Long = monthly * months

    fun valid(monthly: Long, months: Int, turn: Int) = monthly > 0 && months >= 2 && turn in 1..months

    fun bills(name: String, monthly: Long, months: Int, turn: Int, startYm: Int, dueDay: Int, paid: Int = 0, group: String? = null): List<Bill> {
        val turnYm = addMonths(startYm, turn - 1)
        // [paid] months were paid before the app: no transaction is made, the bill just starts after them.
        // [group] is the shared id that links the payment bill and the payout bill of one gam3ya.
        return listOfNotNull(
            Bill(name = name, amount = monthly, dueDay = dueDay, kind = CategoryKind.EXPENSE, startYm = addMonths(startYm, paid.coerceAtLeast(0)), endYm = addMonths(startYm, months - 1), gam3yaGroup = group).takeIf { paid < months },
            Bill(name = "$name payout", amount = payout(monthly, months), dueDay = dueDay, kind = CategoryKind.INCOME, startYm = turnYm, endYm = turnYm, gam3yaGroup = group).takeIf { turn > paid },
        )
    }
}
