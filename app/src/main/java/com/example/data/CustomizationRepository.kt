package com.example.data

import com.example.data.local.CustomizationDao
import com.example.data.local.FolderCategoryEntity
import com.example.data.local.FolderCustomizationEntity
import com.example.model.FolderCategory
import com.example.model.FolderCustomization
import com.example.model.FolderIconShape
import com.example.model.ViewMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class BackupImportResult(
    val categoriesImported: Int,
    val foldersImported: Int,
)

class CustomizationRepository(
    private val dao: CustomizationDao,
    private val settingsRepo: SettingsRepository,
) {
    private fun normalizePath(path: String): String {
        val trimmed = path.trim()
        return if (trimmed == "/") "/" else trimmed.trimEnd('/').ifEmpty { "/" }
    }

    val folderCustomizationsFlow: Flow<List<FolderCustomization>> =
        dao.observeAllFolders().map { list -> list.map { it.toDomain() } }

    val favoriteFoldersFlow: Flow<List<FolderCustomization>> =
        dao.observeFavoriteFolders().map { list -> list.map { it.toDomain() } }

    val categoriesFlow: Flow<List<FolderCategory>> =
        dao.observeCategories().map { list -> list.map { it.toDomain() } }

    suspend fun ensureLegacyFavoritesMigrated() {
        val legacy = settingsRepo.consumeLegacyFavoritesIfNeeded()
        if (legacy.isEmpty()) return
        val existing = dao.getAllFoldersOnce()
        val toInsert = legacy.mapIndexedNotNull { idx, fav ->
            val sourceId = if (fav.source.name == "SERVER") "server" else FolderCustomization.SOURCE_LOCAL
            val already = existing.firstOrNull { it.sourceId == sourceId && it.folderPath == fav.path }
            if (already != null) {
                if (!already.isFavorite) {
                    already.copy(
                        isFavorite = true,
                        favoriteOrder = fav.order,
                        customLabel = already.customLabel ?: fav.customLabel,
                    )
                } else null
            } else {
                FolderCustomizationEntity(
                    sourceId = sourceId,
                    folderPath = fav.path,
                    customLabel = fav.customLabel.takeIf { it != File(fav.path).name },
                    isFavorite = true,
                    favoriteOrder = idx,
                )
            }
        }
        if (toInsert.isNotEmpty()) {
            dao.upsertFolders(toInsert)
        }
    }

    suspend fun saveFolderCustomization(
        sourceId: String,
        folderPath: String,
        customLabel: String?,
        colorArgb: Long?,
        iconKey: String?,
        iconShape: FolderIconShape?,
        categoryId: Long?,
        preferredViewMode: ViewMode?,
        isFavorite: Boolean,
    ) {
        val normalizedPath = normalizePath(folderPath)
        val existing = dao.getFolder(sourceId, normalizedPath) ?: dao.getFolder(sourceId, folderPath)
        val trimmedLabel = customLabel?.trim()?.takeIf { it.isNotEmpty() }
        val hasAnyStyle = trimmedLabel != null ||
            colorArgb != null ||
            iconKey != null ||
            iconShape != null ||
            categoryId != null ||
            preferredViewMode != null

        if (!isFavorite && !hasAnyStyle) {
            if (existing != null) dao.deleteFolderById(existing.id)
            return
        }

        val order = existing?.favoriteOrder ?: if (isFavorite) {
            (dao.getAllFoldersOnce().filter { it.isFavorite }.maxOfOrNull { it.favoriteOrder } ?: -1) + 1
        } else {
            0
        }

        val entity = FolderCustomizationEntity(
            id = existing?.id ?: 0,
            sourceId = sourceId,
            folderPath = normalizedPath,
            customLabel = trimmedLabel,
            colorArgb = colorArgb,
            iconKey = iconKey,
            iconShape = iconShape?.name,
            categoryId = categoryId,
            preferredViewMode = preferredViewMode?.name,
            isFavorite = isFavorite,
            favoriteOrder = order,
            updatedAtMillis = System.currentTimeMillis(),
        )
        dao.upsertFolder(entity)
    }

    suspend fun toggleFavorite(
        sourceId: String,
        folderPath: String,
        customLabel: String? = null,
    ): Boolean {
        val normalizedPath = normalizePath(folderPath)
        val existing = dao.getFolder(sourceId, normalizedPath) ?: dao.getFolder(sourceId, folderPath)
        return if (existing != null) {
            val nextFav = !existing.isFavorite
            val hasStyle = existing.customLabel != null ||
                existing.colorArgb != null ||
                existing.iconKey != null ||
                existing.iconShape != null ||
                existing.categoryId != null ||
                existing.preferredViewMode != null
            if (!nextFav && !hasStyle) {
                dao.deleteFolderById(existing.id)
            } else {
                val nextOrder = if (nextFav) {
                    (dao.getAllFoldersOnce().filter { it.isFavorite }.maxOfOrNull { it.favoriteOrder } ?: -1) + 1
                } else existing.favoriteOrder
                dao.upsertFolder(
                    existing.copy(
                        folderPath = normalizedPath,
                        isFavorite = nextFav,
                        favoriteOrder = nextOrder,
                        customLabel = existing.customLabel ?: customLabel?.trim()?.takeIf { it.isNotEmpty() },
                        updatedAtMillis = System.currentTimeMillis(),
                    ),
                )
            }
            nextFav
        } else {
            val nextOrder = (dao.getAllFoldersOnce().filter { it.isFavorite }.maxOfOrNull { it.favoriteOrder } ?: -1) + 1
            dao.upsertFolder(
                FolderCustomizationEntity(
                    sourceId = sourceId,
                    folderPath = normalizedPath,
                    customLabel = customLabel?.trim()?.takeIf { it.isNotEmpty() && it != File(normalizedPath).name },
                    isFavorite = true,
                    favoriteOrder = nextOrder,
                ),
            )
            true
        }
    }

    suspend fun addFavorite(sourceId: String, folderPath: String, customLabel: String? = null) {
        val normalizedPath = normalizePath(folderPath)
        val existing = dao.getFolder(sourceId, normalizedPath) ?: dao.getFolder(sourceId, folderPath)
        if (existing != null && existing.isFavorite) return
        val nextOrder = (dao.getAllFoldersOnce().filter { it.isFavorite }.maxOfOrNull { it.favoriteOrder } ?: -1) + 1
        val cleanLabel = customLabel?.trim()?.takeIf { it.isNotEmpty() && it != File(normalizedPath).name }
        dao.upsertFolder(
            (existing ?: FolderCustomizationEntity(sourceId = sourceId, folderPath = normalizedPath)).copy(
                folderPath = normalizedPath,
                isFavorite = true,
                favoriteOrder = nextOrder,
                customLabel = cleanLabel ?: existing?.customLabel,
                updatedAtMillis = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun renameFavorite(sourceId: String, folderPath: String, newLabel: String) {
        val normalizedPath = normalizePath(folderPath)
        val existing = dao.getFolder(sourceId, normalizedPath) ?: dao.getFolder(sourceId, folderPath) ?: return
        val trimmed = newLabel.trim()
        if (trimmed.isEmpty()) return
        dao.upsertFolder(
            existing.copy(
                customLabel = trimmed,
                updatedAtMillis = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun moveFavorite(sourceId: String, folderPath: String, delta: Int) {
        val normalizedPath = normalizePath(folderPath)
        val favs = dao.getAllFoldersOnce()
            .filter { it.isFavorite }
            .sortedWith(compareBy<FolderCustomizationEntity> { it.favoriteOrder }.thenBy { it.id })
            .toMutableList()
        val idx = favs.indexOfFirst { it.sourceId == sourceId && normalizePath(it.folderPath) == normalizedPath }
        val target = idx + delta
        if (idx >= 0 && target in favs.indices) {
            val moved = favs.removeAt(idx)
            favs.add(target, moved)
            dao.upsertFolders(
                favs.mapIndexed { i, item -> item.copy(favoriteOrder = i) },
            )
        }
    }

    suspend fun removeFavorite(sourceId: String, folderPath: String) {
        val normalizedPath = normalizePath(folderPath)
        val existing = dao.getFolder(sourceId, normalizedPath) ?: dao.getFolder(sourceId, folderPath) ?: return
        val hasStyle = existing.colorArgb != null ||
            existing.iconKey != null ||
            existing.iconShape != null ||
            existing.categoryId != null ||
            existing.preferredViewMode != null
        if (hasStyle) {
            dao.upsertFolder(existing.copy(isFavorite = false))
        } else {
            dao.deleteFolderById(existing.id)
        }
    }

    suspend fun onPathRenamedOrMoved(sourceId: String, oldPath: String, newPath: String) {
        val normalizedOld = oldPath.trimEnd('/')
        val normalizedNew = newPath.trimEnd('/')
        if (normalizedOld == normalizedNew) return
        val affected = dao.getFoldersAtOrUnderPath(
            sourceId = sourceId,
            path = normalizedOld,
            prefixPattern = "$normalizedOld/%",
        )
        if (affected.isEmpty()) return
        val updated = affected.map { entity ->
            val nextPath = if (entity.folderPath == normalizedOld) {
                normalizedNew
            } else {
                normalizedNew + entity.folderPath.removePrefix(normalizedOld)
            }
            entity.copy(folderPath = nextPath, updatedAtMillis = System.currentTimeMillis())
        }
        dao.upsertFolders(updated)
    }

    suspend fun relinkFolderPath(customizationId: Long, newPath: String) {
        val all = dao.getAllFoldersOnce()
        val current = all.firstOrNull { it.id == customizationId } ?: return
        dao.upsertFolder(
            current.copy(
                folderPath = newPath.trim(),
                updatedAtMillis = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun deleteCustomizationById(id: Long) {
        dao.deleteFolderById(id)
    }

    suspend fun createCategory(name: String, colorArgb: Long): Long {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return -1L
        val nextOrder = (dao.getAllCategoriesOnce().maxOfOrNull { it.orderIndex } ?: -1) + 1
        return dao.insertCategory(
            FolderCategoryEntity(
                name = trimmed,
                colorArgb = colorArgb,
                orderIndex = nextOrder,
            ),
        )
    }

    suspend fun updateCategory(category: FolderCategory) {
        dao.updateCategory(
            FolderCategoryEntity(
                id = category.id,
                name = category.name.trim(),
                colorArgb = category.colorArgb,
                orderIndex = category.orderIndex,
            ),
        )
    }

    suspend fun deleteCategory(categoryId: Long) {
        dao.clearCategoryAssignments(categoryId)
        dao.deleteCategoryById(categoryId)
    }

    suspend fun resetFolderVisualStylesKeepFavorites() {
        settingsRepo.resetFolderStylePrefs()
        dao.resetVisualStylesOnFavorites()
        dao.deleteNonFavoriteCustomizations()
    }

    suspend fun resetAllCustomizations(includeFavoritesAndCategories: Boolean) {
        settingsRepo.resetAllUiPreferences()
        if (includeFavoritesAndCategories) {
            dao.deleteAllFolders()
            dao.deleteAllCategories()
        }
    }

    suspend fun exportBackupJson(): String {
        val settingsObj = settingsRepo.exportSettingsJson()
        val categories = dao.getAllCategoriesOnce()
        val folders = dao.getAllFoldersOnce()
        val categoryNamesById = categories.associate { it.id to it.name }

        val root = JSONObject().apply {
            put("schemaVersion", 1)
            put("app", "MrKfile")
            put("exportedAtMillis", System.currentTimeMillis())
            put("settings", settingsObj)
            put(
                "categories",
                JSONArray().apply {
                    categories.forEach { cat ->
                        put(
                            JSONObject().apply {
                                put("name", cat.name)
                                put("colorArgb", cat.colorArgb)
                                put("orderIndex", cat.orderIndex)
                            },
                        )
                    }
                },
            )
            put(
                "folders",
                JSONArray().apply {
                    folders.forEach { f ->
                        put(
                            JSONObject().apply {
                                put("sourceId", f.sourceId)
                                put("folderPath", f.folderPath)
                                f.customLabel?.let { put("customLabel", it) }
                                f.colorArgb?.let { put("colorArgb", it) }
                                f.iconKey?.let { put("iconKey", it) }
                                f.iconShape?.let { put("iconShape", it) }
                                f.categoryId?.let { categoryNamesById[it] }?.let { put("categoryName", it) }
                                f.preferredViewMode?.let { put("preferredViewMode", it) }
                                put("isFavorite", f.isFavorite)
                                put("favoriteOrder", f.favoriteOrder)
                            },
                        )
                    }
                },
            )
        }
        return root.toString(2)
    }

    suspend fun importBackupJson(rawJson: String): BackupImportResult {
        val root = JSONObject(rawJson)
        root.optJSONObject("settings")?.let { settingsRepo.importSettingsJson(it) }

        val existingCategories = dao.getAllCategoriesOnce().associateBy { it.name.lowercase() }.toMutableMap()
        val catArray = root.optJSONArray("categories") ?: JSONArray()
        var importedCats = 0
        for (i in 0 until catArray.length()) {
            val c = catArray.getJSONObject(i)
            val name = c.optString("name").trim()
            if (name.isEmpty()) continue
            val existing = existingCategories[name.lowercase()]
            if (existing == null) {
                val id = dao.insertCategory(
                    FolderCategoryEntity(
                        name = name,
                        colorArgb = c.optLong("colorArgb", ThemePresets.NeonPink.folder),
                        orderIndex = c.optInt("orderIndex", i),
                    ),
                )
                existingCategories[name.lowercase()] = FolderCategoryEntity(
                    id = id,
                    name = name,
                    colorArgb = c.optLong("colorArgb", ThemePresets.NeonPink.folder),
                    orderIndex = c.optInt("orderIndex", i),
                )
                importedCats++
            }
        }

        val folderArray = root.optJSONArray("folders") ?: JSONArray()
        var importedFolders = 0
        for (i in 0 until folderArray.length()) {
            val f = folderArray.getJSONObject(i)
            val sourceId = f.optString("sourceId", FolderCustomization.SOURCE_LOCAL)
            val folderPath = f.optString("folderPath")
            if (folderPath.isBlank()) continue
            val catName = f.optString("categoryName").takeIf { it.isNotBlank() }
            val catId = catName?.let { existingCategories[it.lowercase()]?.id }
            val existing = dao.getFolder(sourceId, folderPath)
            val entity = FolderCustomizationEntity(
                id = existing?.id ?: 0,
                sourceId = sourceId,
                folderPath = folderPath,
                customLabel = f.optString("customLabel").takeIf { it.isNotBlank() },
                colorArgb = if (f.has("colorArgb")) f.optLong("colorArgb") else null,
                iconKey = f.optString("iconKey").takeIf { it.isNotBlank() },
                iconShape = f.optString("iconShape").takeIf { it.isNotBlank() },
                categoryId = catId,
                preferredViewMode = f.optString("preferredViewMode").takeIf { it.isNotBlank() },
                isFavorite = f.optBoolean("isFavorite", false),
                favoriteOrder = f.optInt("favoriteOrder", i),
                updatedAtMillis = System.currentTimeMillis(),
            )
            dao.upsertFolder(entity)
            importedFolders++
        }

        return BackupImportResult(
            categoriesImported = importedCats,
            foldersImported = importedFolders,
        )
    }

    private fun FolderCategoryEntity.toDomain() = FolderCategory(
        id = id,
        name = name,
        colorArgb = colorArgb,
        orderIndex = orderIndex,
    )

    private fun FolderCustomizationEntity.toDomain() = FolderCustomization(
        id = id,
        sourceId = sourceId,
        folderPath = folderPath,
        customLabel = customLabel,
        colorArgb = colorArgb,
        iconKey = iconKey,
        iconShape = iconShape?.let { runCatching { FolderIconShape.valueOf(it) }.getOrNull() },
        categoryId = categoryId,
        preferredViewMode = preferredViewMode?.let { runCatching { ViewMode.valueOf(it) }.getOrNull() },
        isFavorite = isFavorite,
        favoriteOrder = favoriteOrder,
        updatedAtMillis = updatedAtMillis,
    )
}
