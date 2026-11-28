// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreHoriz
import io.github.h3yk0.cryo.data.CashewCategories
import io.github.h3yk0.cryo.ui.components.categoryIcon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CashewCategoriesTest {
    private val specs = CashewCategories.specs

    @Test fun namesAreUniquePerKind() {
        val keys = specs.map { it.income to it.name }
        assertEquals(keys.size, keys.toSet().size)
    }

    @Test fun parentsComeFirstAndStayOneLevel() {
        val seen = HashMap<Pair<Boolean, String>, Boolean>()
        specs.forEach { s ->
            if (s.parent != null) {
                val isTop = seen[s.income to s.parent]
                assertTrue("parent ${s.parent} of ${s.name}", isTop == true)
            }
            seen[s.income to s.name] = s.parent == null
        }
    }

    @Test fun everyIconKeyHasAnIcon() {
        specs.forEach { assertNotEquals(it.name, Icons.Rounded.MoreHoriz, categoryIcon(it.icon)) }
    }

    @Test fun debtCategoryKeepsTheDebtIcon() {
        assertEquals("debt", specs.single { it.name == "Loans, Debts & Repayments" }.icon)
    }
}
