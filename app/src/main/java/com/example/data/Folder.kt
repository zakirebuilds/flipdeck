package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Hierarchical folder inside a [Label].
 * Setting [parentFolderId] to another folder's id enables unlimited nested folders.
 * Deleting a label or parent folder cascades to descendant folders.
 */
@Entity(
    tableName = "folders",
    foreignKeys = [
        ForeignKey(
            entity = Label::class,
            parentColumns = ["id"],
            childColumns = ["labelId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Folder::class,
            parentColumns = ["id"],
            childColumns = ["parentFolderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("labelId"), Index("parentFolderId")]
)
data class Folder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val labelId: Long,
    val parentFolderId: Long? = null,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)
