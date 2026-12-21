package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "folder_categories")
data class FolderCategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorArgb: Long,
    val orderIndex: Int = 0,
)

@Entity(
    tableName = "folder_customizations",
    indices = [
        Index(value = ["sourceId", "folderPath"], unique = true),
    ],
)
data class FolderCustomizationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceId: String,
    val folderPath: String,
    val customLabel: String? = null,
    val colorArgb: Long? = null,
    val iconKey: String? = null,
    val iconShape: String? = null,
    val categoryId: Long? = null,
    val preferredViewMode: String? = null,
    val isFavorite: Boolean = false,
    val favoriteOrder: Int = 0,
    val updatedAtMillis: Long = System.currentTimeMillis(),
)
