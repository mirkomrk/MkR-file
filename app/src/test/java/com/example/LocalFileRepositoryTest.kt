package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.FileOpResult
import com.example.data.LocalFileRepository
import com.example.model.ConflictResolution
import com.example.model.SortField
import com.example.model.SortOrder
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LocalFileRepositoryTest {

    private lateinit var context: Context
    private lateinit var repo: LocalFileRepository
    private lateinit var testRoot: File

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        repo = LocalFileRepository(context)
        testRoot = File(context.cacheDir, "repo_test_${System.nanoTime()}").apply { mkdirs() }
    }

    @Test
    fun `create rename copy move and delete local folders and files`() = runTest {
        val folderRes = repo.createFolder(testRoot.absolutePath, "Documenti")
        assertTrue(folderRes is FileOpResult.Success)
        val folderPath = (folderRes as FileOpResult.Success).data.path

        val fileRes = repo.createEmptyFile(folderPath, "note.txt")
        assertTrue(fileRes is FileOpResult.Success)
        val noteFile = File((fileRes as FileOpResult.Success).data.path)
        noteFile.writeText("Contenuto di prova")

        val renameRes = repo.renameItem(noteFile.absolutePath, "appunti.txt")
        assertTrue(renameRes is FileOpResult.Success)
        val renamedPath = (renameRes as FileOpResult.Success).data.path
        assertTrue(File(renamedPath).exists())
        assertFalse(noteFile.exists())

        val destFolderRes = repo.createFolder(testRoot.absolutePath, "Archivio")
        val destPath = (destFolderRes as FileOpResult.Success).data.path

        val copyRes = repo.copyOrMoveItems(
            sourcePaths = listOf(renamedPath),
            destinationDirPath = destPath,
            isMove = false,
            conflictResolution = null,
        )
        assertTrue(copyRes is FileOpResult.Success)
        assertTrue(File(destPath, "appunti.txt").exists())

        // Duplicate conflict detection and AUTO_RENAME resolution
        val conflictRes = repo.copyOrMoveItems(
            sourcePaths = listOf(renamedPath),
            destinationDirPath = destPath,
            isMove = false,
            conflictResolution = null,
        )
        assertTrue(conflictRes is FileOpResult.Conflict)

        val autoRenameRes = repo.copyOrMoveItems(
            sourcePaths = listOf(renamedPath),
            destinationDirPath = destPath,
            isMove = false,
            conflictResolution = ConflictResolution.AUTO_RENAME,
        )
        assertTrue(autoRenameRes is FileOpResult.Success)
        assertTrue(File(destPath, "appunti (1).txt").exists())

        // List & search
        val listed = repo.listDirectory(destPath, showHidden = false, SortField.NAME, SortOrder.ASC)
        assertEquals(2, (listed as FileOpResult.Success).data.size)

        val search = repo.searchDirectory(testRoot.absolutePath, "appunti", false, SortField.NAME, SortOrder.ASC)
        assertEquals(3, (search as FileOpResult.Success).data.size)

        // Delete
        val delRes = repo.deleteItems(listOf(folderPath, destPath))
        assertTrue(delRes is FileOpResult.Success)
        assertFalse(File(folderPath).exists())
        assertFalse(File(destPath).exists())
    }
}
