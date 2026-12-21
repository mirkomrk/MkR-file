package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.CustomizationRepository
import com.example.data.LocalFileRepository
import com.example.data.SettingsRepository
import com.example.data.ThemePresets
import com.example.data.local.AppDatabase
import com.example.model.DialogStyleOption
import com.example.model.FolderCustomization
import com.example.model.FolderIconChoice
import com.example.model.FolderIconShape
import com.example.model.FolderStyleOption
import com.example.model.MenuStyleOption
import com.example.model.SidePosition
import com.example.model.ThemeColorRole
import com.example.model.ThemeMode
import com.example.model.ThemePreset
import com.example.model.UiDensity
import com.example.model.ViewMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SettingsAndThemePersistenceTest {

    private lateinit var context: Context
    private lateinit var settingsRepo: SettingsRepository
    private lateinit var db: AppDatabase
    private lateinit var customizationRepo: CustomizationRepository
    private lateinit var tempRoot: File

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        settingsRepo = SettingsRepository(context)
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        customizationRepo = CustomizationRepository(
            dao = db.customizationDao(),
            settingsRepo = settingsRepo,
        )
        tempRoot = File(context.cacheDir, "mrkfile_persist_test_${System.nanoTime()}").apply {
            mkdirs()
        }
    }

    @After
    fun tearDown() {
        db.close()
        tempRoot.deleteRecursively()
    }

    @Test
    fun `theme styles colors and preferences auto-save and reload across fresh repository instance`() = runTest {
        settingsRepo.selectPreset(ThemePreset.AMOLED_BLACK)
        settingsRepo.setThemeMode(ThemeMode.DARK)
        settingsRepo.setGradientEnabled(false)
        settingsRepo.setCornerRadius(24)
        settingsRepo.setFontScale(1.15f)
        settingsRepo.setUiDensity(UiDensity.RELAXED)
        settingsRepo.setItemSpacing(12)
        settingsRepo.setMenuStyle(MenuStyleOption.TRANSLUCENT)
        settingsRepo.setDialogStyle(DialogStyleOption.GLASS)
        settingsRepo.setFolderStyle(FolderStyleOption.OUTLINED)
        settingsRepo.setFolderIconShape(FolderIconShape.PILL)
        settingsRepo.setDualPaneButtonPosition(SidePosition.LEFT)

        val current = settingsRepo.settingsFlow.first()
        val accentColor = 0xFFFF00AA
        settingsRepo.updateColorTokens(
            current.themeConfig.customColors.withRole(ThemeColorRole.ACCENT, accentColor),
        )
        val savedProfile = settingsRepo.saveCustomThemeProfile("Rosa Fluorescente Pro", current.themeConfig)

        // Simulate reading from a newly created repository instance after app restart
        val reloadedRepo = SettingsRepository(context)
        val reloaded = reloadedRepo.settingsFlow.first()
        assertEquals(ThemePreset.CUSTOM, reloaded.themeConfig.preset)
        assertEquals(accentColor, reloaded.themeConfig.customColors.accent)
        assertFalse(reloaded.themeConfig.gradientEnabled)
        assertEquals(24, reloaded.themeConfig.cornerRadiusDp)
        assertEquals(1.15f, reloaded.themeConfig.fontScale, 0.01f)
        assertEquals(UiDensity.RELAXED, reloaded.themeConfig.density)
        assertEquals(12, reloaded.themeConfig.itemSpacingDp)
        assertEquals(MenuStyleOption.TRANSLUCENT, reloaded.themeConfig.menuStyle)
        assertEquals(DialogStyleOption.GLASS, reloaded.themeConfig.dialogStyle)
        assertEquals(FolderStyleOption.OUTLINED, reloaded.themeConfig.folderStyle)
        assertEquals(FolderIconShape.PILL, reloaded.themeConfig.folderIconShape)
        assertEquals(SidePosition.LEFT, reloaded.dualPaneButtonPosition)

        val profiles = reloadedRepo.customThemesFlow.first()
        assertTrue(profiles.any { it.id == savedProfile.id && it.name == "Rosa Fluorescente Pro" })
    }

    @Test
    fun `folder colors icons shapes categories persist in Room without touching filesystem`() = runTest {
        val dirA = File(tempRoot, "Progetti").apply { mkdirs() }
        val dirB = File(tempRoot, "Musica").apply { mkdirs() }
        val subDirA = File(dirA, "Sub").apply { mkdirs() }

        val workCatId = customizationRepo.createCategory("Lavoro", 0xFF38BDF8)
        val mediaCatId = customizationRepo.createCategory("Media", 0xFFEC4899)
        assertTrue(workCatId > 0)
        assertTrue(mediaCatId > 0)

        customizationRepo.saveFolderCustomization(
            sourceId = FolderCustomization.SOURCE_LOCAL,
            folderPath = dirA.absolutePath,
            customLabel = "Lavoro Principale",
            colorArgb = 0xFF22C55E,
            iconKey = FolderIconChoice.WORK.key,
            iconShape = FolderIconShape.CIRCLE,
            categoryId = workCatId,
            preferredViewMode = ViewMode.GRID,
            isFavorite = true,
        )
        customizationRepo.saveFolderCustomization(
            sourceId = FolderCustomization.SOURCE_LOCAL,
            folderPath = dirB.absolutePath,
            customLabel = null,
            colorArgb = 0xFFF59E0B,
            iconKey = FolderIconChoice.MUSIC.key,
            iconShape = FolderIconShape.SQUARE,
            categoryId = mediaCatId,
            preferredViewMode = ViewMode.LIST,
            isFavorite = false,
        )
        // Same folder name/path on a remote server connection must remain completely isolated from local
        customizationRepo.saveFolderCustomization(
            sourceId = "debian_smb_1",
            folderPath = "/srv/condivisi/Progetti",
            customLabel = "Progetti Server Debian",
            colorArgb = 0xFFA855F7,
            iconKey = FolderIconChoice.TERMINAL.key,
            iconShape = FolderIconShape.PILL,
            categoryId = workCatId,
            preferredViewMode = null,
            isFavorite = true,
        )
        customizationRepo.saveFolderCustomization(
            sourceId = FolderCustomization.SOURCE_LOCAL,
            folderPath = subDirA.absolutePath,
            customLabel = "Sottocartella",
            colorArgb = 0xFF06B6D4,
            iconKey = null,
            iconShape = null,
            categoryId = null,
            preferredViewMode = null,
            isFavorite = false,
        )

        val all = customizationRepo.folderCustomizationsFlow.first()
        assertEquals(4, all.size)

        // Verify zero hidden files, config files, or name modifications were made on disk!
        assertEquals(listOf("Sub"), dirA.list()?.toList())
        assertTrue(dirB.list()?.isEmpty() == true)
        assertTrue(subDirA.list()?.isEmpty() == true)

        // Verify favorites reorder & label rename
        customizationRepo.moveFavorite("debian_smb_1", "/srv/condivisi/Progetti", -1)
        val favsReordered = customizationRepo.favoriteFoldersFlow.first()
        assertEquals("/srv/condivisi/Progetti", favsReordered.first().folderPath)

        // Rename directory on disk and propagate inside app Room DB
        val fileRepo = LocalFileRepository(context)
        val renameRes = fileRepo.renameItem(dirA.absolutePath, "Progetti_2026")
        assertTrue(renameRes is com.example.data.FileOpResult.Success)
        val renamedPath = (renameRes as com.example.data.FileOpResult.Success).data.path
        customizationRepo.onPathRenamedOrMoved(FolderCustomization.SOURCE_LOCAL, dirA.absolutePath, renamedPath)

        val updatedAll = customizationRepo.folderCustomizationsFlow.first()
        val updatedParent = updatedAll.firstOrNull { it.folderPath == renamedPath }
        val updatedChild = updatedAll.firstOrNull { it.folderPath == "$renamedPath/Sub" }
        assertNotNull(updatedParent)
        assertNotNull(updatedChild)
        assertEquals(0xFF22C55E, updatedParent?.colorArgb)
        assertEquals(FolderIconShape.CIRCLE, updatedParent?.iconShape)
        assertEquals("Sottocartella", updatedChild?.customLabel)

        // Unavailable folder path is NOT auto-deleted; relinking restores its binding
        File(renamedPath).deleteRecursively()
        val stillPresentAfterDelete = customizationRepo.folderCustomizationsFlow.first()
        assertTrue(stillPresentAfterDelete.any { it.folderPath == renamedPath })

        val newTarget = File(tempRoot, "Progetti_Ripristinati").apply { mkdirs() }
        customizationRepo.relinkFolderPath(updatedParent!!.id, newTarget.absolutePath)
        val relinked = customizationRepo.folderCustomizationsFlow.first().firstOrNull { it.id == updatedParent.id }
        assertEquals(newTarget.absolutePath, relinked?.folderPath)
        assertEquals(0xFF22C55E, relinked?.colorArgb)
    }

    @Test
    fun `granular resets and JSON backup export import preserve or restore data properly`() = runTest {
        val dir = File(tempRoot, "Archivio").apply { mkdirs() }
        val catId = customizationRepo.createCategory("Importante", 0xFFEF4444)
        customizationRepo.saveFolderCustomization(
            sourceId = FolderCustomization.SOURCE_LOCAL,
            folderPath = dir.absolutePath,
            customLabel = "Archivio Personale",
            colorArgb = 0xFFEC4899,
            iconKey = FolderIconChoice.ARCHIVE.key,
            iconShape = FolderIconShape.CIRCLE,
            categoryId = catId,
            preferredViewMode = ViewMode.GRID,
            isFavorite = true,
        )
        settingsRepo.setMenuStyle(MenuStyleOption.AIRY)
        settingsRepo.setDialogStyle(DialogStyleOption.MINIMAL)
        settingsRepo.setFolderStyle(FolderStyleOption.GLASS)
        settingsRepo.selectPreset(ThemePreset.DARK_MINIMAL)

        // Export JSON backup before resets
        val backupJson = customizationRepo.exportBackupJson()
        assertTrue(backupJson.contains("Archivio Personale"))
        assertTrue(backupJson.contains("Importante"))

        // 1. Reset theme to default -> keeps favorites & categories!
        settingsRepo.resetThemeToDefault()
        var settings = settingsRepo.settingsFlow.first()
        assertEquals(ThemePreset.NEON_PINK, settings.themeConfig.preset)
        assertEquals(ThemePresets.NeonPink.primary, settings.themeConfig.customColors.primary)
        assertEquals(1, customizationRepo.favoriteFoldersFlow.first().size)
        assertEquals(1, customizationRepo.categoriesFlow.first().size)

        // 2. Reset menu & dialog styles -> preserves theme & favorites
        settingsRepo.resetMenuAndDialogStyles()
        settings = settingsRepo.settingsFlow.first()
        assertEquals(MenuStyleOption.COMPACT, settings.themeConfig.menuStyle)
        assertEquals(DialogStyleOption.BORDERED, settings.themeConfig.dialogStyle)

        // 3. Reset folder visual styles keeping favorites
        customizationRepo.resetFolderVisualStylesKeepFavorites()
        val favAfterFolderReset = customizationRepo.favoriteFoldersFlow.first().first()
        assertNull(favAfterFolderReset.colorArgb)
        assertNull(favAfterFolderReset.iconKey)
        assertNull(favAfterFolderReset.iconShape)
        assertTrue(favAfterFolderReset.isFavorite)

        // 4. Reset all INCLUDING favorites & categories
        customizationRepo.resetAllCustomizations(includeFavoritesAndCategories = true)
        assertTrue(customizationRepo.folderCustomizationsFlow.first().isEmpty())
        assertTrue(customizationRepo.categoriesFlow.first().isEmpty())

        // 5. Import backup JSON -> restores theme preset, styles, categories, folder styles, and favorites!
        val importRes = customizationRepo.importBackupJson(backupJson)
        assertEquals(1, importRes.categoriesImported)
        assertEquals(1, importRes.foldersImported)

        val restoredSettings = settingsRepo.settingsFlow.first()
        assertEquals(ThemePreset.DARK_MINIMAL, restoredSettings.themeConfig.preset)
        assertEquals(MenuStyleOption.AIRY, restoredSettings.themeConfig.menuStyle)
        assertEquals(DialogStyleOption.MINIMAL, restoredSettings.themeConfig.dialogStyle)
        assertEquals(FolderStyleOption.GLASS, restoredSettings.themeConfig.folderStyle)

        val restoredCategories = customizationRepo.categoriesFlow.first()
        assertEquals("Importante", restoredCategories.single().name)

        val restoredFolder = customizationRepo.folderCustomizationsFlow.first().single()
        assertEquals("Archivio Personale", restoredFolder.customLabel)
        assertEquals(0xFFEC4899, restoredFolder.colorArgb)
        assertEquals(FolderIconChoice.ARCHIVE.key, restoredFolder.iconKey)
        assertEquals(FolderIconShape.CIRCLE, restoredFolder.iconShape)
        assertEquals(ViewMode.GRID, restoredFolder.preferredViewMode)
        assertTrue(restoredFolder.isFavorite)
    }
}
