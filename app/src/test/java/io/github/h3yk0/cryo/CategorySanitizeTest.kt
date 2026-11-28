// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.data.db.Category
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.domain.CategoryTree
import org.junit.Assert.assertEquals
import org.junit.Test

class CategorySanitizeTest {
    private fun cat(id: Long, parent: Long? = null, kind: CategoryKind = CategoryKind.EXPENSE) =
        Category(id = id, name = "c$id", kind = kind, icon = "star", color = 0, parentId = parent)

    private fun parents(l: List<Category>) = CategoryTree.sanitize(l).map { it.parentId }

    @Test fun validParentIsKept() = assertEquals(listOf(null, 1L), parents(listOf(cat(1), cat(2, 1))))
    @Test fun missingParentBecomesTopLevel() = assertEquals(listOf(null), parents(listOf(cat(1, 99))))
    @Test fun selfParentBecomesTopLevel() = assertEquals(listOf(null), parents(listOf(cat(1, 1))))
    @Test fun loopBecomesTopLevel() = assertEquals(listOf(null, null), parents(listOf(cat(1, 2), cat(2, 1))))
    @Test fun grandchildBecomesTopLevel() = assertEquals(listOf(null, 1L, null), parents(listOf(cat(1), cat(2, 1), cat(3, 2))))
    @Test fun mixedKindBecomesTopLevel() =
        assertEquals(listOf(null, null), parents(listOf(cat(1), cat(2, 1, CategoryKind.INCOME))))
    @Test fun flattenKeepsEveryCategoryAfterSanitizing() {
        val all = CategoryTree.sanitize(listOf(cat(1, 2), cat(2, 1), cat(3)))
        assertEquals(3, CategoryTree.flatten(all).size)
    }
}
