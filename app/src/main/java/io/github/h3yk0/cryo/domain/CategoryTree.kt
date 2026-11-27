// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo.domain

import io.github.h3yk0.cryo.data.db.Category

/** Personal edition: one level of sub-categories. A category whose parent is missing counts as a top-level one. */
object CategoryTree {
    /** Top-level categories first (in the given order), each followed by its sub-categories. Pair.second is true for a sub-category. */
    fun flatten(all: List<Category>): List<Pair<Category, Boolean>> {
        val ids = all.map { it.id }.toSet()
        val children = all.filter { it.parentId != null && it.parentId in ids && it.parentId != it.id }.groupBy { it.parentId }
        val childIds = children.values.flatten().map { it.id }.toSet()
        val out = ArrayList<Pair<Category, Boolean>>()
        all.filter { it.id !in childIds }.forEach { top ->
            out.add(top to false)
            children[top.id].orEmpty().forEach { out.add(it to true) }
        }
        return out
    }

    /** Categories that may be chosen as the parent of [self]: same kind, top-level, not itself, and only when [self] has no children. */
    fun parentChoices(all: List<Category>, self: Category?): List<Category> {
        if (self != null && all.any { it.parentId == self.id }) return emptyList()
        val kind = self?.kind
        return all.filter { (kind == null || it.kind == kind) && it.id != self?.id && it.parentId == null && !it.archived }
    }

    /** "Parent > Child" for a sub-category, or just the name. */
    fun label(c: Category, all: List<Category>): String {
        val p = c.parentId?.let { pid -> all.firstOrNull { it.id == pid } } ?: return c.name
        return p.name + " > " + c.name
    }
}
