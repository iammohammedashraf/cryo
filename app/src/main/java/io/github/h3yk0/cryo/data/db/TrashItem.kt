// SPDX-License-Identifier: AGPL-3.0-or-later
package io.github.h3yk0.cryo.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Personal edition: a deleted transaction or debt, kept until it is restored, emptied or too old. */
@Entity(tableName = "trash")
data class TrashItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** "TX" or "DEBT". */
    val kind: String,
    val label: String,
    /** The deleted records as backup JSON (the same format as a backup file). */
    val payload: String,
    /** For "TX": the sorted ids joined by commas, so the app's own Undo can drop the matching entry. */
    val ref: String,
    val deletedAt: Long,
)
