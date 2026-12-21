package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomizationDao {

    @Query("SELECT * FROM folder_customizations ORDER BY favoriteOrder ASC, updatedAtMillis DESC")
    fun observeAllFolders(): Flow<List<FolderCustomizationEntity>>

    @Query("SELECT * FROM folder_customizations WHERE isFavorite = 1 ORDER BY favoriteOrder ASC, id ASC")
    fun observeFavoriteFolders(): Flow<List<FolderCustomizationEntity>>

    @Query("SELECT * FROM folder_customizations")
    suspend fun getAllFoldersOnce(): List<FolderCustomizationEntity>

    @Query("SELECT * FROM folder_customizations WHERE sourceId = :sourceId AND folderPath = :folderPath LIMIT 1")
    suspend fun getFolder(sourceId: String, folderPath: String): FolderCustomizationEntity?

    @Query("SELECT * FROM folder_customizations WHERE sourceId = :sourceId AND (folderPath = :path OR folderPath LIKE :prefixPattern)")
    suspend fun getFoldersAtOrUnderPath(
        sourceId: String,
        path: String,
        prefixPattern: String,
    ): List<FolderCustomizationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFolder(entity: FolderCustomizationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFolders(entities: List<FolderCustomizationEntity>)

    @Query("DELETE FROM folder_customizations WHERE id = :id")
    suspend fun deleteFolderById(id: Long)

    @Query("DELETE FROM folder_customizations WHERE sourceId = :sourceId AND folderPath = :folderPath")
    suspend fun deleteFolderByPath(sourceId: String, folderPath: String)

    @Query(
        "UPDATE folder_customizations SET colorArgb = NULL, iconKey = NULL, iconShape = NULL, " +
            "categoryId = NULL, preferredViewMode = NULL, customLabel = NULL WHERE isFavorite = 1",
    )
    suspend fun resetVisualStylesOnFavorites()

    @Query("DELETE FROM folder_customizations WHERE isFavorite = 0")
    suspend fun deleteNonFavoriteCustomizations()

    @Query("DELETE FROM folder_customizations")
    suspend fun deleteAllFolders()

    @Query("SELECT * FROM folder_categories ORDER BY orderIndex ASC, id ASC")
    fun observeCategories(): Flow<List<FolderCategoryEntity>>

    @Query("SELECT * FROM folder_categories ORDER BY orderIndex ASC, id ASC")
    suspend fun getAllCategoriesOnce(): List<FolderCategoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: FolderCategoryEntity): Long

    @Update
    suspend fun updateCategory(category: FolderCategoryEntity)

    @Query("UPDATE folder_customizations SET categoryId = NULL WHERE categoryId = :categoryId")
    suspend fun clearCategoryAssignments(categoryId: Long)

    @Query("DELETE FROM folder_categories WHERE id = :categoryId")
    suspend fun deleteCategoryById(categoryId: Long)

    @Query("DELETE FROM folder_categories")
    suspend fun deleteAllCategories()
}
