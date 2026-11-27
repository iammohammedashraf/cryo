// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.data.db.Category
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.domain.CategoryTree
import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryTreeTest {
    private fun cat(id: Long, name: String, parent: Long? = null, kind: CategoryKind = CategoryKind.EXPENSE) =
        Category(id = id, name = name, kind = kind, icon = "star", color = 0, parentId = parent)

    @Test fun subCategoriesFollowTheirParent() {
        val all = listOf(cat(1, "Food"), cat(2, "Transport"), cat(3, "Lunch", 1), cat(4, "Bus", 2), cat(5, "Coffee", 1))
        val flat = CategoryTree.flatten(all).map { it.first.name to it.second }
        assertEquals(listOf("Food" to false, "Lunch" to true, "Coffee" to true, "Transport" to false, "Bus" to true), flat)
    }

    @Test fun missingParentCountsAsTopLevel() {
        val flat = CategoryTree.flatten(listOf(cat(1, "A"), cat(2, "Orphan", 99), cat(3, "Self", 3)))
        assertEquals(listOf("A", "Orphan", "Self"), flat.map { it.first.name })
        assertEquals(listOf(false, false, false), flat.map { it.second })
    }

    @Test fun parentChoicesAreTopLevelSameKindAndNeverItself() {
        val all = listOf(cat(1, "Food"), cat(2, "Salary", kind = CategoryKind.INCOME), cat(3, "Lunch", 1), cat(4, "Bus"))
        val lunch = all[2]
        assertEquals(listOf("Food", "Bus"), CategoryTree.parentChoices(all, lunch).map { it.name })
        assertEquals(emptyList<String>(), CategoryTree.parentChoices(all, all[0]).map { it.name })
        assertEquals(listOf("Food"), CategoryTree.parentChoices(all, all[3]).map { it.name })
    }

    @Test fun labelShowsParent() {
        val all = listOf(cat(1, "Food"), cat(3, "Lunch", 1))
        assertEquals("Food > Lunch", CategoryTree.label(all[1], all))
        assertEquals("Food", CategoryTree.label(all[0], all))
    }
}
