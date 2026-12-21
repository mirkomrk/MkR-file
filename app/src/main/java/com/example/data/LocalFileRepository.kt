package com.example.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.storage.StorageManager
import android.webkit.MimeTypeMap
import androidx.core.content.ContextCompat
import com.example.model.ConflictResolution
import com.example.model.FileCategory
import com.example.model.FileItem
import com.example.model.SortField
import com.example.model.SortOrder
import com.example.model.StorageVolumeInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface FileOpResult<out T> {
    data class Success<T>(val data: T) : FileOpResult<T>
    data class Conflict(val conflictingNames: List<String>) : FileOpResult<Nothing>
    data class Error(val message: String) : FileOpResult<Nothing>
}

data class TransferSummary(
    val processedCount: Int,
    val skippedCount: Int,
)

class LocalFileRepository(private val context: Context) {

    fun hasAllFilesAccess(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            val readGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_EXTERNAL_STORAGE,
            ) == PackageManager.PERMISSION_GRANTED
            val writeGranted = if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
            readGranted && writeGranted
        }
    }

    suspend fun getStorageVolumes(): List<StorageVolumeInfo> = withContext(Dispatchers.IO) {
        val volumes = mutableListOf<StorageVolumeInfo>()
        val seenPaths = mutableSetOf<String>()

        val primaryDir = Environment.getExternalStorageDirectory()
        if (primaryDir != null) {
            val canonical = primaryDir.absolutePath
            seenPaths.add(canonical)
            val (total, avail) = getSpaceStats(canonical)
            volumes.add(
                StorageVolumeInfo(
                    id = "primary",
                    label = "Memoria interna",
                    rootPath = canonical,
                    isRemovable = false,
                    isPrimary = true,
                    totalBytes = total,
                    availableBytes = avail,
                ),
            )
        }

        val storageManager = context.getSystemService(Context.STORAGE_SERVICE) as? StorageManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && storageManager != null) {
            storageManager.storageVolumes.forEachIndexed { idx, vol ->
                val dir = vol.directory ?: return@forEachIndexed
                val path = dir.absolutePath
                if (seenPaths.add(path) && dir.exists()) {
                    val (total, avail) = getSpaceStats(path)
                    val desc = vol.getDescription(context)?.takeIf { it.isNotBlank() }
                        ?: if (vol.isRemovable) "Scheda SD / USB" else "Archiviazione ${idx + 1}"
                    volumes.add(
                        StorageVolumeInfo(
                            id = vol.uuid ?: "vol_$idx",
                            label = desc,
                            rootPath = path,
                            isRemovable = vol.isRemovable,
                            isPrimary = vol.isPrimary,
                            totalBytes = total,
                            availableBytes = avail,
                        ),
                    )
                }
            }
        } else {
            // Fallback for API 24-29: infer removable roots from externalFilesDirs
            context.getExternalFilesDirs(null).filterNotNull().forEachIndexed { idx, appDir ->
                val abs = appDir.absolutePath
                val marker = "/Android/data/"
                val rootPath = abs.substringBefore(marker)
                if (rootPath != abs && seenPaths.add(rootPath)) {
                    val rootFile = File(rootPath)
                    if (rootFile.exists()) {
                        val (total, avail) = getSpaceStats(rootPath)
                        volumes.add(
                            StorageVolumeInfo(
                                id = "ext_$idx",
                                label = "Scheda SD / Esterna",
                                rootPath = rootPath,
                                isRemovable = true,
                                isPrimary = false,
                                totalBytes = total,
                                availableBytes = avail,
                            ),
                        )
                    }
                }
            }
        }

        // App-local sandbox directory always accessible even without broad storage permission
        val appFilesDir = context.filesDir
        if (seenPaths.add(appFilesDir.absolutePath)) {
            val (total, avail) = getSpaceStats(appFilesDir.absolutePath)
            volumes.add(
                StorageVolumeInfo(
                    id = "app_private",
                    label = "Spazio privato app",
                    rootPath = appFilesDir.absolutePath,
                    isRemovable = false,
                    isPrimary = false,
                    totalBytes = total,
                    availableBytes = avail,
                ),
            )
        }

        volumes
    }

    fun isPathInsideAppSandbox(path: String): Boolean {
        val appFiles = context.filesDir.absolutePath
        return path == appFiles || path.startsWith("$appFiles/")
    }

    suspend fun listDirectory(
        path: String,
        showHidden: Boolean,
        sortField: SortField,
        sortOrder: SortOrder,
    ): FileOpResult<List<FileItem>> = withContext(Dispatchers.IO) {
        val dir = File(path)
        if (!dir.exists()) {
            return@withContext FileOpResult.Error("La cartella non esiste: $path")
        }
        if (!dir.isDirectory) {
            return@withContext FileOpResult.Error("Il percorso non è una cartella")
        }
        if (!dir.canRead()) {
            return@withContext FileOpResult.Error("Permessi insufficienti per leggere la cartella")
        }

        val rawFiles = dir.listFiles()
            ?: return@withContext FileOpResult.Error("Impossibile leggere il contenuto della cartella")

        val items = rawFiles
            .filter { showHidden || !it.name.startsWith(".") }
            .map { fileToItem(it) }

        FileOpResult.Success(sortItems(items, sortField, sortOrder))
    }

    suspend fun searchDirectory(
        rootPath: String,
        query: String,
        showHidden: Boolean,
        sortField: SortField,
        sortOrder: SortOrder,
    ): FileOpResult<List<FileItem>> = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim().lowercase(Locale.getDefault())
        if (cleanQuery.isEmpty()) {
            return@withContext listDirectory(rootPath, showHidden, sortField, sortOrder)
        }
        val root = File(rootPath)
        if (!root.exists() || !root.isDirectory || !root.canRead()) {
            return@withContext FileOpResult.Error("Impossibile eseguire la ricerca in questa posizione")
        }

        val matches = mutableListOf<FileItem>()
        val maxResults = 500
        fun walk(dir: File, depth: Int) {
            if (depth > 8 || matches.size >= maxResults) return
            val children = dir.listFiles() ?: return
            for (child in children) {
                if (matches.size >= maxResults) break
                if (!showHidden && child.name.startsWith(".")) continue
                if (child.name.lowercase(Locale.getDefault()).contains(cleanQuery)) {
                    matches.add(fileToItem(child))
                }
                if (child.isDirectory && child.canRead()) {
                    walk(child, depth + 1)
                }
            }
        }
        walk(root, 0)
        FileOpResult.Success(sortItems(matches, sortField, sortOrder))
    }

    suspend fun searchAcrossVolumes(
        volumes: List<StorageVolumeInfo>,
        query: String,
        showHidden: Boolean,
        sortField: SortField,
        sortOrder: SortOrder,
    ): FileOpResult<List<FileItem>> = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim().lowercase(Locale.getDefault())
        if (cleanQuery.isEmpty()) return@withContext FileOpResult.Success(emptyList())

        val matches = mutableListOf<FileItem>()
        val seenPaths = mutableSetOf<String>()
        val maxResults = 500

        fun walk(dir: File, depth: Int) {
            if (depth > 6 || matches.size >= maxResults) return
            val children = dir.listFiles() ?: return
            for (child in children) {
                if (matches.size >= maxResults) break
                if (!showHidden && child.name.startsWith(".")) continue
                val canonical = child.absolutePath
                if (child.name.lowercase(Locale.getDefault()).contains(cleanQuery) && seenPaths.add(canonical)) {
                    matches.add(fileToItem(child))
                }
                if (child.isDirectory && child.canRead()) {
                    walk(child, depth + 1)
                }
            }
        }

        volumes.forEach { vol ->
            val root = File(vol.rootPath)
            if (root.exists() && root.canRead()) {
                walk(root, 0)
            }
        }
        FileOpResult.Success(sortItems(matches, sortField, sortOrder))
    }

    suspend fun createFolder(parentPath: String, name: String): FileOpResult<FileItem> =
        withContext(Dispatchers.IO) {
            val validationError = validateFileName(name)
            if (validationError != null) return@withContext FileOpResult.Error(validationError)

            val parent = File(parentPath)
            if (!parent.exists() || !parent.isDirectory) {
                return@withContext FileOpResult.Error("Cartella di destinazione non valida")
            }
            if (!parent.canWrite()) {
                return@withContext FileOpResult.Error("Permessi insufficienti per creare la cartella")
            }

            val target = File(parent, name.trim())
            if (target.exists()) {
                return@withContext FileOpResult.Error("Esiste già un elemento con il nome \"${target.name}\"")
            }
            if (!target.mkdir()) {
                return@withContext FileOpResult.Error("Impossibile creare la cartella")
            }
            FileOpResult.Success(fileToItem(target))
        }

    suspend fun createEmptyFile(parentPath: String, name: String): FileOpResult<FileItem> =
        withContext(Dispatchers.IO) {
            val validationError = validateFileName(name)
            if (validationError != null) return@withContext FileOpResult.Error(validationError)

            val parent = File(parentPath)
            if (!parent.exists() || !parent.isDirectory || !parent.canWrite()) {
                return@withContext FileOpResult.Error("Permessi insufficienti per creare il file")
            }
            val target = File(parent, name.trim())
            if (target.exists()) {
                return@withContext FileOpResult.Error("Esiste già un elemento con il nome \"${target.name}\"")
            }
            try {
                if (!target.createNewFile()) {
                    return@withContext FileOpResult.Error("Impossibile creare il file")
                }
                FileOpResult.Success(fileToItem(target))
            } catch (e: IOException) {
                FileOpResult.Error(e.localizedMessage ?: "Errore nella creazione del file")
            }
        }

    suspend fun renameItem(path: String, newName: String): FileOpResult<FileItem> =
        withContext(Dispatchers.IO) {
            val validationError = validateFileName(newName)
            if (validationError != null) return@withContext FileOpResult.Error(validationError)

            val source = File(path)
            if (!source.exists()) {
                return@withContext FileOpResult.Error("L'elemento non esiste più")
            }
            val parent = source.parentFile
                ?: return@withContext FileOpResult.Error("Percorso padre non valido")
            if (!parent.canWrite()) {
                return@withContext FileOpResult.Error("Permessi insufficienti per rinominare")
            }

            val trimmed = newName.trim()
            if (trimmed == source.name) {
                return@withContext FileOpResult.Success(fileToItem(source))
            }
            val target = File(parent, trimmed)
            if (target.exists()) {
                return@withContext FileOpResult.Error("Esiste già un elemento chiamato \"$trimmed\"")
            }
            if (!source.renameTo(target)) {
                return@withContext FileOpResult.Error("Impossibile rinominare l'elemento")
            }
            FileOpResult.Success(fileToItem(target))
        }

    suspend fun deleteItems(paths: List<String>): FileOpResult<Int> = withContext(Dispatchers.IO) {
        var deletedCount = 0
        for (path in paths) {
            val target = File(path)
            if (!target.exists()) continue
            if (!target.canWrite() && target.parentFile?.canWrite() != true) {
                return@withContext FileOpResult.Error("Permessi insufficienti per eliminare \"${target.name}\"")
            }
            val ok = if (target.isDirectory) target.deleteRecursively() else target.delete()
            if (!ok) {
                return@withContext FileOpResult.Error("Impossibile eliminare \"${target.name}\"")
            }
            deletedCount++
        }
        FileOpResult.Success(deletedCount)
    }

    suspend fun copyOrMoveItems(
        sourcePaths: List<String>,
        destinationDirPath: String,
        isMove: Boolean,
        conflictResolution: ConflictResolution? = null,
    ): FileOpResult<TransferSummary> = withContext(Dispatchers.IO) {
        val destDir = File(destinationDirPath)
        if (!destDir.exists() || !destDir.isDirectory) {
            return@withContext FileOpResult.Error("Cartella di destinazione non valida")
        }
        if (!destDir.canWrite()) {
            return@withContext FileOpResult.Error("Permessi insufficienti nella destinazione")
        }

        val sources = sourcePaths.map { File(it) }.filter { it.exists() }
        if (sources.isEmpty()) {
            return@withContext FileOpResult.Error("Nessun elemento valido da elaborare")
        }

        // Prevent copying/moving a folder into itself or a descendant
        val destCanonical = destDir.canonicalPath
        for (src in sources) {
            val srcCanonical = src.canonicalPath
            if (src.isDirectory && (destCanonical == srcCanonical || destCanonical.startsWith("$srcCanonical/"))) {
                return@withContext FileOpResult.Error(
                    "Non puoi ${if (isMove) "spostare" else "copiare"} \"${src.name}\" dentro se stessa",
                )
            }
            if (isMove && src.parentFile?.canonicalPath == destCanonical) {
                return@withContext FileOpResult.Error("\"${src.name}\" si trova già in questa cartella")
            }
        }

        // Check available space before copying (or cross-volume move)
        val requiredBytes = sources.sumOf { calculateSizeRecursive(it) }
        val (_, availableBytes) = getSpaceStats(destDir.absolutePath)
        if (!isMove && availableBytes > 0 && requiredBytes > availableBytes) {
            return@withContext FileOpResult.Error("Spazio insufficiente nella destinazione")
        }

        // Check conflicts when no resolution chosen yet
        if (conflictResolution == null) {
            val conflicts = sources
                .filter { File(destDir, it.name).exists() }
                .map { it.name }
            if (conflicts.isNotEmpty()) {
                return@withContext FileOpResult.Conflict(conflicts)
            }
        }

        var processed = 0
        var skipped = 0

        for (src in sources) {
            var target = File(destDir, src.name)
            if (target.exists()) {
                when (conflictResolution) {
                    ConflictResolution.SKIP -> {
                        skipped++
                        continue
                    }
                    ConflictResolution.AUTO_RENAME, null -> {
                        target = generateUniqueFile(destDir, src.name, src.isDirectory)
                    }
                    ConflictResolution.OVERWRITE -> {
                        if (target.canonicalPath == src.canonicalPath) {
                            target = generateUniqueFile(destDir, src.name, src.isDirectory)
                        } else {
                            if (target.isDirectory) target.deleteRecursively() else target.delete()
                        }
                    }
                }
            }

            try {
                if (isMove) {
                    val renamed = src.renameTo(target)
                    if (!renamed) {
                        copyRecursive(src, target)
                        val deleted = if (src.isDirectory) src.deleteRecursively() else src.delete()
                        if (!deleted) {
                            return@withContext FileOpResult.Error("Copiato \"${src.name}\" ma impossibile rimuovere l'origine")
                        }
                    }
                } else {
                    copyRecursive(src, target)
                }
                processed++
            } catch (e: IOException) {
                return@withContext FileOpResult.Error(
                    e.localizedMessage ?: "Errore durante l'operazione su \"${src.name}\"",
                )
            }
        }

        FileOpResult.Success(TransferSummary(processedCount = processed, skippedCount = skipped))
    }

    suspend fun readTextPreview(path: String, maxBytes: Int = 256 * 1024): FileOpResult<String> =
        withContext(Dispatchers.IO) {
            val file = File(path)
            if (!file.exists() || !file.isFile || !file.canRead()) {
                return@withContext FileOpResult.Error("Impossibile leggere il file")
            }
            try {
                val length = minOf(file.length(), maxBytes.toLong()).toInt()
                val buffer = ByteArray(length)
                file.inputStream().use { input ->
                    var offset = 0
                    while (offset < length) {
                        val read = input.read(buffer, offset, length - offset)
                        if (read == -1) break
                        offset += read
                    }
                    val text = String(buffer, 0, offset, Charsets.UTF_8)
                    val suffix = if (file.length() > maxBytes) "\n\n… (anteprima troncata ai primi 256 KB)" else ""
                    FileOpResult.Success(text + suffix)
                }
            } catch (e: IOException) {
                FileOpResult.Error(e.localizedMessage ?: "Errore lettura file")
            }
        }

    fun getFileItem(path: String): FileItem? {
        val file = File(path)
        return if (file.exists()) fileToItem(file) else null
    }

    fun getSpaceStats(path: String): Pair<Long, Long> {
        return try {
            val stat = StatFs(path)
            stat.totalBytes to stat.availableBytes
        } catch (_: Exception) {
            0L to 0L
        }
    }

    private fun copyRecursive(source: File, target: File) {
        if (source.isDirectory) {
            if (!target.exists() && !target.mkdirs()) {
                throw IOException("Impossibile creare la cartella ${target.name}")
            }
            source.listFiles()?.forEach { child ->
                copyRecursive(child, File(target, child.name))
            }
        } else {
            source.inputStream().use { input ->
                target.outputStream().use { output ->
                    input.copyTo(output, bufferSize = 64 * 1024)
                }
            }
        }
    }

    private fun calculateSizeRecursive(file: File): Long {
        if (!file.exists()) return 0L
        if (file.isFile) return file.length()
        var sum = 0L
        file.listFiles()?.forEach { sum += calculateSizeRecursive(it) }
        return sum
    }

    private fun generateUniqueFile(dir: File, originalName: String, isDir: Boolean): File {
        val base = if (isDir || !originalName.contains('.')) {
            originalName
        } else {
            originalName.substringBeforeLast('.')
        }
        val ext = if (isDir || !originalName.contains('.')) {
            ""
        } else {
            "." + originalName.substringAfterLast('.')
        }
        var index = 1
        while (true) {
            val candidate = File(dir, "$base ($index)$ext")
            if (!candidate.exists()) return candidate
            index++
        }
    }

    private fun validateFileName(name: String): String? {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return "Il nome non può essere vuoto"
        if (trimmed == "." || trimmed == "..") return "Nome non valido"
        if (trimmed.contains('/') || trimmed.contains('\u0000')) {
            return "Il nome contiene caratteri non consentiti"
        }
        return null
    }

    private fun fileToItem(file: File): FileItem {
        val isDir = file.isDirectory
        val ext = if (isDir) "" else file.extension.lowercase(Locale.getDefault())
        val mime = if (isDir) {
            "inode/directory"
        } else {
            MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "application/octet-stream"
        }
        val category = categorize(isDir, ext, mime)
        val childCount = if (isDir && file.canRead()) {
            file.list()?.size
        } else {
            null
        }
        return FileItem(
            name = file.name,
            path = file.absolutePath,
            isDirectory = isDir,
            sizeBytes = if (isDir) 0L else file.length(),
            lastModifiedMillis = file.lastModified(),
            extension = ext,
            mimeType = mime,
            category = category,
            isHidden = file.name.startsWith("."),
            canRead = file.canRead(),
            canWrite = file.canWrite(),
            childCount = childCount,
        )
    }

    private fun categorize(isDir: Boolean, ext: String, mime: String): FileCategory {
        if (isDir) return FileCategory.FOLDER
        return when {
            ext in setOf("jpg", "jpeg", "png", "webp", "gif", "bmp", "heic") || mime.startsWith("image/") ->
                FileCategory.IMAGE
            ext == "pdf" || mime == "application/pdf" -> FileCategory.PDF
            ext in setOf("mp4", "mkv", "avi", "mov", "webm") || mime.startsWith("video/") ->
                FileCategory.VIDEO
            ext in setOf("mp3", "wav", "ogg", "flac", "aac", "m4a") || mime.startsWith("audio/") ->
                FileCategory.AUDIO
            ext in setOf("zip", "tar", "gz", "bz2", "xz", "7z", "rar") ->
                FileCategory.ARCHIVE
            ext == "apk" -> FileCategory.APK
            ext in setOf("kt", "java", "py", "sh", "bash", "json", "xml", "yaml", "yml", "toml", "conf", "ini", "sql", "js", "ts", "html", "css") ->
                FileCategory.CODE
            ext in setOf("txt", "md", "log", "csv", "rtf") || mime.startsWith("text/") ->
                FileCategory.TEXT
            else -> FileCategory.OTHER
        }
    }

    private fun sortItems(
        items: List<FileItem>,
        field: SortField,
        order: SortOrder,
    ): List<FileItem> {
        val comparator = Comparator<FileItem> { a, b ->
            // Folders always appear before files
            if (a.isDirectory != b.isDirectory) {
                return@Comparator if (a.isDirectory) -1 else 1
            }
            val raw = when (field) {
                SortField.NAME -> a.name.lowercase(Locale.getDefault())
                    .compareTo(b.name.lowercase(Locale.getDefault()))
                SortField.DATE -> a.lastModifiedMillis.compareTo(b.lastModifiedMillis)
                SortField.SIZE -> a.sizeBytes.compareTo(b.sizeBytes)
                SortField.TYPE -> a.extension.compareTo(b.extension).let {
                    if (it != 0) it else a.name.lowercase(Locale.getDefault())
                        .compareTo(b.name.lowercase(Locale.getDefault()))
                }
            }
            if (order == SortOrder.ASC) raw else -raw
        }
        return items.sortedWith(comparator)
    }

    companion object {
        fun formatBytes(bytes: Long): String {
            if (bytes < 1024) return "$bytes B"
            val units = arrayOf("KB", "MB", "GB", "TB")
            var value = bytes.toDouble() / 1024.0
            var unitIndex = 0
            while (value >= 1024.0 && unitIndex < units.lastIndex) {
                value /= 1024.0
                unitIndex++
            }
            return String.format(Locale.getDefault(), "%.1f %s", value, units[unitIndex])
        }

        fun formatDate(millis: Long): String {
            if (millis <= 0L) return "—"
            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            return sdf.format(Date(millis))
        }
    }
}
