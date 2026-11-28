// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.data.db.CreditCard
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.CreditUsed
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Snapshot
import java.time.LocalDate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

/** Payments and refunds dated after today must not reduce what is owed on the card yet. */
class CardFutureTest {
    private val today = LocalDate.of(2026, 10, 1)
    private val card = CreditCard(id = 1, name = "Visa", limitAmount = 500_000, closingDay = 25, dueDay = 5, color = 0)
    private fun tx(type: TxType, amount: Long, date: LocalDate) = Tx(type = type, amount = amount, date = date, cardId = 1)
    private val txs = listOf(
        tx(TxType.EXPENSE, 100_000, LocalDate.of(2026, 9, 2)),
        tx(TxType.EXPENSE, 50_000, LocalDate.of(2026, 11, 2)),
        tx(TxType.CARD_PAYMENT, 30_000, LocalDate.of(2026, 11, 5)),
        tx(TxType.INCOME, 10_000, LocalDate.of(2026, 11, 6)),
        tx(TxType.CARD_PAYMENT, 20_000, LocalDate.of(2026, 9, 20)),
    )
    private val ledger get() = Ledger(Snapshot(cards = listOf(card), txs = txs), today)

    @After fun reset() { CreditUsed.provider = { false to 0L } }

    @Test fun outstandingIgnoresFuturePaymentsAndRefunds() = assertEquals(130_000L, ledger.cardOutstanding(1))

    @Test fun usedWithAllInstallments() {
        CreditUsed.provider = { false to 0L }
        assertEquals(130_000L, ledger.creditUsed(1))
    }

    @Test fun usedBilledOnly() {
        CreditUsed.provider = { true to 0L }
        assertEquals(80_000L, ledger.creditUsed(1))
    }

    @Test fun pastPaymentsStillCount() {
        val l = Ledger(Snapshot(cards = listOf(card), txs = txs.filter { it.date.isBefore(today) }), today)
        assertEquals(80_000L, l.cardOutstanding(1))
    }
}
