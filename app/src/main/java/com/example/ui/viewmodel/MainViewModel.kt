package com.example.ui.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CustomizationRepository
import com.example.data.FileOpResult
import com.example.data.LocalFileRepository
import com.example.data.PdfThumbnailCache
import com.example.data.SettingsRepository
import com.example.data.ThemePresets
import com.example.data.local.AppDatabase
import com.example.model.AppSettings
import com.example.model.ButtonStyleConfig
import com.example.model.ClipboardMode
import com.example.model.ClipboardState
import com.example.model.ConflictPolicyPref
import com.example.model.ConflictResolution
import com.example.model.CustomThemeProfile
import com.example.model.DialogStyleOption
import com.example.model.ExplorerContentState
import com.example.model.FavoriteSource
import com.example.model.FileCategory
import com.example.model.FileItem
import com.example.model.FolderCategory
import com.example.model.FolderCustomization
import com.example.model.FolderIconShape
import com.example.model.FolderStyleOption
import com.example.model.IconSizeOption
import com.example.model.MenuStyleOption
import com.example.model.SidePosition
import com.example.model.SortField
import com.example.model.SortOrder
import com.example.model.StorageVolumeInfo
import com.example.model.ThemeColorRole
import com.example.model.ThemeColorTokens
import com.example.model.ThemeConfig
import com.example.model.ThemeMode
import com.example.model.ThemePreset
import com.example.model.UiDensity
import com.example.model.ViewMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

sealed interface ActiveDialog {
    data object NewFolder : ActiveDialog
    data object NewFile : ActiveDialog
    data class Rename(val item: FileItem) : ActiveDialog
    data class DeleteConfirm(val items: List<FileItem>) : ActiveDialog
    data class Info(val item: FileItem) : ActiveDialog
    data object SortPicker : ActiveDialog
    data class RenameFavorite(val sourceId: String, val folderPath: String, val currentLabel: String) : ActiveDialog
    data class AddFavoritePicker(val defaultPath: String) : ActiveDialog
    data class CustomizeFolder(val sourceId: String, val folderPath: String, val defaultName: String) : ActiveDialog
    data class RelinkFolder(val customization: FolderCustomization) : ActiveDialog
    data object ManageCategories : ActiveDialog
    data object ResetAllConfirm : ActiveDialog
    data class ConflictPrompt(
        val conflictingNames: List<String>,
        val destinationDir: String,
        val sourcePathsOverride: List<String>? = null,
        val isMoveOverride: Boolean? = null,
    ) : ActiveDialog
}

sealed interface PreviewModalState {
    data class Image(val item: FileItem) : PreviewModalState
    data class Pdf(val item: FileItem) : PreviewModalState
    data class Text(
        val item: FileItem,
        val isLoading: Boolean = true,
        val content: String = "",
        val error: String? = null,
    ) : PreviewModalState
    data class Unsupported(val item: FileItem) : PreviewModalState
}

enum class SearchScope(val label: String) {
    CURRENT_LOCATION("Posizione corrente"),
    ALL_LOCATIONS("Tutte le posizioni"),
}

data class SearchUiState(
    val query: String = "",
    val scope: SearchScope = SearchScope.CURRENT_LOCATION,
    val sortField: SortField = SortField.NAME,
    val sortOrder: SortOrder = SortOrder.ASC,
    val isLoading: Boolean = false,
    val results: List<FileItem> = emptyList(),
    val error: String? = null,
)

data class FavoriteCardModel(
    val customization: FolderCustomization,
    val displayLabel: String,
    val category: FolderCategory?,
    val exists: Boolean,
    val isDirectory: Boolean,
    val childCount: Int?,
    val locationLabel: String,
    val source: FavoriteSource,
)

data class ExplorerUiState(
    val volumes: List<StorageVolumeInfo> = emptyList(),
    val activeVolume: StorageVolumeInfo? = null,
    val currentPath: String = "",
    val hasStoragePermission: Boolean = false,
    val contentState: ExplorerContentState = ExplorerContentState.Loading,
    val selectedPaths: Set<String> = emptySet(),
    val sortField: SortField = SortField.NAME,
    val sortOrder: SortOrder = SortOrder.ASC,
    val clipboard: ClipboardState? = null,
    val isOperationBusy: Boolean = false,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val fileRepo = LocalFileRepository(application)
    private val settingsRepo = SettingsRepository(application)
    private val customizationRepo = CustomizationRepository(
        dao = AppDatabase.getInstance(application).customizationDao(),
        settingsRepo = settingsRepo,
    )

    val settings: StateFlow<AppSettings> = settingsRepo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppSettings(themeConfig = ThemeConfig(customColors = ThemePresets.NeonPink)),
    )

    val folderCustomizations: StateFlow<List<FolderCustomization>> =
        customizationRepo.folderCustomizationsFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val categories: StateFlow<List<FolderCategory>> =
        customizationRepo.categoriesFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val customThemes: StateFlow<List<CustomThemeProfile>> = settingsRepo.customThemesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    private val _primaryPane = MutableStateFlow(ExplorerUiState())
    val primaryPane: StateFlow<ExplorerUiState> = _primaryPane.asStateFlow()

    private val _secondaryPane = MutableStateFlow(ExplorerUiState())
    val secondaryPane: StateFlow<ExplorerUiState> = _secondaryPane.asStateFlow()

    private val _dualPaneEnabled = MutableStateFlow(false)
    val dualPaneEnabled: StateFlow<Boolean> = _dualPaneEnabled.asStateFlow()

    private val _activePaneIndex = MutableStateFlow(0)
    val activePaneIndex: StateFlow<Int> = _activePaneIndex.asStateFlow()

    private val _searchState = MutableStateFlow(SearchUiState())
    val searchState: StateFlow<SearchUiState> = _searchState.asStateFlow()

    private val _activeDialog = MutableStateFlow<ActiveDialog?>(null)
    val activeDialog: StateFlow<ActiveDialog?> = _activeDialog.asStateFlow()

    private val _previewState = MutableStateFlow<PreviewModalState?>(null)
    val previewState: StateFlow<PreviewModalState?> = _previewState.asStateFlow()

    private val _cacheSizeBytes = MutableStateFlow(0L)
    val cacheSizeBytes: StateFlow<Long> = _cacheSizeBytes.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>()
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    val favoriteCards: StateFlow<List<FavoriteCardModel>> = combine(
        customizationRepo.favoriteFoldersFlow,
        categories,
        _primaryPane,
    ) { favs, cats, pane ->
        withContext(Dispatchers.IO) {
            val catsById = cats.associateBy { it.id }
            favs.map { fav ->
                val f = File(fav.folderPath)
                val exists = f.exists()
                val isDir = f.isDirectory
                val count = if (exists && isDir && f.canRead()) f.list()?.size else null
                val volLabel = pane.volumes.firstOrNull {
                    fav.folderPath == it.rootPath || fav.folderPath.startsWith("${it.rootPath}/")
                }?.label ?: if (fav.sourceId == FolderCustomization.SOURCE_LOCAL) "Memoria locale" else "Server"
                val label = fav.customLabel?.takeIf { it.isNotBlank() }
                    ?: f.name.ifBlank { fav.folderPath }
                FavoriteCardModel(
                    customization = fav,
                    displayLabel = label,
                    category = fav.categoryId?.let { catsById[it] },
                    exists = exists,
                    isDirectory = isDir,
                    childCount = count,
                    locationLabel = volLabel,
                    source = if (fav.sourceId == FolderCustomization.SOURCE_LOCAL) {
                        FavoriteSource.LOCAL
                    } else {
                        FavoriteSource.SERVER
                    },
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    private var listJobs = arrayOfNulls<Job>(2)
    private var searchJob: Job? = null
    private var initialized = false

    init {
        viewModelScope.launch {
            customizationRepo.ensureLegacyFavoritesMigrated()
        }
        viewModelScope.launch {
            settingsRepo.settingsFlow.collect { s ->
                if (!initialized) {
                    initialized = true
                    _dualPaneEnabled.value = s.dualPaneDefaultEnabled
                    _primaryPane.update {
                        it.copy(sortField = s.defaultSortField, sortOrder = s.defaultSortOrder)
                    }
                    _secondaryPane.update {
                        it.copy(sortField = s.defaultSortField, sortOrder = s.defaultSortOrder)
                    }
                    refreshVolumesAndDirectories(initialLoad = true)
                } else {
                    loadPaneDirectory(0)
                    if (_dualPaneEnabled.value) loadPaneDirectory(1)
                }
            }
        }
        refreshCacheSize()
    }

    private fun paneFlow(index: Int): MutableStateFlow<ExplorerUiState> =
        if (index == 0) _primaryPane else _secondaryPane

    fun activePaneState(): ExplorerUiState = paneFlow(_activePaneIndex.value).value

    fun setActivePane(index: Int) {
        if (index in 0..1) _activePaneIndex.value = index
    }

    fun toggleDualPane() {
        val next = !_dualPaneEnabled.value
        _dualPaneEnabled.value = next
        if (next) {
            val sec = _secondaryPane.value
            if (sec.currentPath.isEmpty()) {
                val prim = _primaryPane.value
                _secondaryPane.update {
                    it.copy(
                        volumes = prim.volumes,
                        activeVolume = prim.activeVolume,
                        currentPath = prim.currentPath,
                        hasStoragePermission = prim.hasStoragePermission,
                    )
                }
            }
            loadPaneDirectory(1)
        } else {
            _activePaneIndex.value = 0
        }
    }

    fun swapPanes() {
        if (!_dualPaneEnabled.value) return
        val left = _primaryPane.value
        val right = _secondaryPane.value
        _primaryPane.value = right.copy(clipboard = left.clipboard)
        _secondaryPane.value = left.copy(clipboard = left.clipboard)
        loadPaneDirectory(0)
        loadPaneDirectory(1)
    }

    fun refreshPermissionAndVolumes() {
        refreshVolumesAndDirectories(initialLoad = false)
    }

    private fun refreshVolumesAndDirectories(initialLoad: Boolean) {
        viewModelScope.launch {
            val hasAccess = fileRepo.hasAllFilesAccess()
            val volumes = fileRepo.getStorageVolumes()
            listOf(0, 1).forEach { idx ->
                val flow = paneFlow(idx)
                val current = flow.value
                val chosenVolume = if (initialLoad || current.activeVolume == null) {
                    volumes.firstOrNull { it.isPrimary } ?: volumes.firstOrNull()
                } else {
                    volumes.firstOrNull { it.rootPath == current.activeVolume.rootPath } ?: volumes.firstOrNull()
                }
                val targetPath = if (current.currentPath.isNotEmpty() && File(current.currentPath).exists()) {
                    current.currentPath
                } else {
                    chosenVolume?.rootPath ?: ""
                }
                flow.update {
                    it.copy(
                        volumes = volumes,
                        activeVolume = chosenVolume,
                        currentPath = targetPath,
                        hasStoragePermission = hasAccess,
                    )
                }
            }
            loadPaneDirectory(0)
            if (_dualPaneEnabled.value) loadPaneDirectory(1)
        }
    }

    fun selectVolume(volume: StorageVolumeInfo, paneIndex: Int = _activePaneIndex.value) {
        _activePaneIndex.value = paneIndex
        paneFlow(paneIndex).update {
            it.copy(
                activeVolume = volume,
                currentPath = volume.rootPath,
                selectedPaths = emptySet(),
            )
        }
        loadPaneDirectory(paneIndex)
    }

    fun navigateTo(path: String, paneIndex: Int = _activePaneIndex.value) {
        _activePaneIndex.value = paneIndex
        val flow = paneFlow(paneIndex)
        val matchedVolume = flow.value.volumes.firstOrNull {
            path == it.rootPath || path.startsWith("${it.rootPath}/")
        }
        flow.update {
            it.copy(
                activeVolume = matchedVolume ?: it.activeVolume,
                currentPath = path,
                selectedPaths = emptySet(),
            )
        }
        loadPaneDirectory(paneIndex)
    }

    fun navigateUp(paneIndex: Int = _activePaneIndex.value): Boolean {
        val state = paneFlow(paneIndex).value
        val rootPath = state.activeVolume?.rootPath ?: return false
        if (state.currentPath == rootPath || state.currentPath.isEmpty()) return false
        val parent = File(state.currentPath).parentFile?.absolutePath ?: return false
        if (!parent.startsWith(rootPath)) {
            navigateTo(rootPath, paneIndex)
        } else {
            navigateTo(parent, paneIndex)
        }
        return true
    }

    fun loadPaneDirectory(paneIndex: Int = _activePaneIndex.value) {
        val flow = paneFlow(paneIndex)
        val state = flow.value
        val path = state.currentPath
        if (path.isEmpty()) return

        val hasAccess = fileRepo.hasAllFilesAccess()
        val isSandbox = fileRepo.isPathInsideAppSandbox(path)
        flow.update { it.copy(hasStoragePermission = hasAccess) }

        if (!hasAccess && !isSandbox) {
            flow.update { it.copy(contentState = ExplorerContentState.PermissionRequired) }
            return
        }

        listJobs[paneIndex]?.cancel()
        listJobs[paneIndex] = viewModelScope.launch {
            flow.update { it.copy(contentState = ExplorerContentState.Loading) }
            val currentSettings = settings.value
            val result = fileRepo.listDirectory(
                path = path,
                showHidden = currentSettings.showHiddenFiles,
                sortField = state.sortField,
                sortOrder = state.sortOrder,
            )
            when (result) {
                is FileOpResult.Success -> flow.update {
                    it.copy(contentState = ExplorerContentState.Ready(result.data))
                }
                is FileOpResult.Error -> flow.update {
                    it.copy(contentState = ExplorerContentState.Error(result.message))
                }
                is FileOpResult.Conflict -> Unit
            }
        }
    }

    fun refreshAllPanes() {
        loadPaneDirectory(0)
        if (_dualPaneEnabled.value) loadPaneDirectory(1)
    }

    fun setSort(field: SortField, order: SortOrder, paneIndex: Int = _activePaneIndex.value) {
        paneFlow(paneIndex).update { it.copy(sortField = field, sortOrder = order) }
        _activeDialog.value = null
        loadPaneDirectory(paneIndex)
    }

    fun toggleSelection(path: String, paneIndex: Int = _activePaneIndex.value) {
        _activePaneIndex.value = paneIndex
        paneFlow(paneIndex).update { state ->
            val updated = state.selectedPaths.toMutableSet()
            if (!updated.add(path)) updated.remove(path)
            state.copy(selectedPaths = updated)
        }
    }

    fun selectAllVisible(paneIndex: Int = _activePaneIndex.value) {
        val ready = paneFlow(paneIndex).value.contentState as? ExplorerContentState.Ready ?: return
        paneFlow(paneIndex).update {
            it.copy(selectedPaths = ready.items.map { item -> item.path }.toSet())
        }
    }

    fun clearSelection(paneIndex: Int = _activePaneIndex.value) {
        paneFlow(paneIndex).update { it.copy(selectedPaths = emptySet()) }
    }

    fun getSelectedItems(paneIndex: Int = _activePaneIndex.value): List<FileItem> {
        val pane = paneFlow(paneIndex).value
        val ready = pane.contentState as? ExplorerContentState.Ready ?: return emptyList()
        return ready.items.filter { it.path in pane.selectedPaths }
    }

    fun openItem(item: FileItem, paneIndex: Int = _activePaneIndex.value) {
        if (item.isDirectory) {
            navigateTo(item.path, paneIndex)
        } else {
            previewItem(item)
        }
    }

    fun previewItem(item: FileItem) {
        when (item.category) {
            FileCategory.IMAGE -> _previewState.value = PreviewModalState.Image(item)
            FileCategory.PDF -> _previewState.value = PreviewModalState.Pdf(item)
            FileCategory.TEXT, FileCategory.CODE -> {
                _previewState.value = PreviewModalState.Text(item, isLoading = true)
                viewModelScope.launch {
                    when (val res = fileRepo.readTextPreview(item.path)) {
                        is FileOpResult.Success -> _previewState.value =
                            PreviewModalState.Text(item, isLoading = false, content = res.data)
                        is FileOpResult.Error -> _previewState.value =
                            PreviewModalState.Text(item, isLoading = false, error = res.message)
                        is FileOpResult.Conflict -> Unit
                    }
                }
            }
            else -> _previewState.value = PreviewModalState.Unsupported(item)
        }
    }

    fun dismissPreview() {
        _previewState.value = null
    }

    fun openWithExternalApp(item: FileItem) {
        val app = getApplication<Application>()
        try {
            val file = File(item.path)
            val uri = FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, item.mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(intent, item.name).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            app.startActivity(chooser)
        } catch (_: Exception) {
            emitMessage("Nessuna app compatibile trovata")
        }
    }

    fun shareItems(items: List<FileItem>) {
        val files = items.filter { !it.isDirectory }.map { File(it.path) }
        if (files.isEmpty()) {
            emitMessage("Seleziona almeno un file da condividere")
            return
        }
        val app = getApplication<Application>()
        try {
            val uris = ArrayList(
                files.map { FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", it) },
            )
            val intent = if (uris.size == 1) {
                Intent(Intent.ACTION_SEND).apply {
                    type = items.first { !it.isDirectory }.mimeType
                    putExtra(Intent.EXTRA_STREAM, uris.first())
                }
            } else {
                Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                    type = "*/*"
                    putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
                }
            }
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            val chooser = Intent.createChooser(intent, "Condividi").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            app.startActivity(chooser)
        } catch (_: Exception) {
            emitMessage("Impossibile condividere gli elementi selezionati")
        }
    }

    fun showDialog(dialog: ActiveDialog) {
        _activeDialog.value = dialog
    }

    fun dismissDialog() {
        _activeDialog.value = null
    }

    fun createFolder(name: String) {
        val paneIdx = _activePaneIndex.value
        val parent = paneFlow(paneIdx).value.currentPath
        viewModelScope.launch {
            paneFlow(paneIdx).update { it.copy(isOperationBusy = true) }
            when (val res = fileRepo.createFolder(parent, name)) {
                is FileOpResult.Success -> {
                    _activeDialog.value = null
                    emitMessage("Cartella \"${res.data.name}\" creata")
                    refreshAllPanes()
                }
                is FileOpResult.Error -> emitMessage(res.message)
                is FileOpResult.Conflict -> Unit
            }
            paneFlow(paneIdx).update { it.copy(isOperationBusy = false) }
        }
    }

    fun createEmptyFile(name: String) {
        val paneIdx = _activePaneIndex.value
        val parent = paneFlow(paneIdx).value.currentPath
        viewModelScope.launch {
            paneFlow(paneIdx).update { it.copy(isOperationBusy = true) }
            when (val res = fileRepo.createEmptyFile(parent, name)) {
                is FileOpResult.Success -> {
                    _activeDialog.value = null
                    emitMessage("File \"${res.data.name}\" creato")
                    refreshAllPanes()
                }
                is FileOpResult.Error -> emitMessage(res.message)
                is FileOpResult.Conflict -> Unit
            }
            paneFlow(paneIdx).update { it.copy(isOperationBusy = false) }
        }
    }

    fun renameItem(item: FileItem, newName: String) {
        val paneIdx = _activePaneIndex.value
        viewModelScope.launch {
            paneFlow(paneIdx).update { it.copy(isOperationBusy = true) }
            when (val res = fileRepo.renameItem(item.path, newName)) {
                is FileOpResult.Success -> {
                    if (item.isDirectory) {
                        customizationRepo.onPathRenamedOrMoved(
                            sourceId = FolderCustomization.SOURCE_LOCAL,
                            oldPath = item.path,
                            newPath = res.data.path,
                        )
                    }
                    _activeDialog.value = null
                    emitMessage("Rinominato in \"${res.data.name}\"")
                    refreshAllPanes()
                }
                is FileOpResult.Error -> emitMessage(res.message)
                is FileOpResult.Conflict -> Unit
            }
            paneFlow(paneIdx).update { it.copy(isOperationBusy = false) }
        }
    }

    fun requestDelete(items: List<FileItem>) {
        if (items.isEmpty()) return
        if (settings.value.confirmDelete) {
            _activeDialog.value = ActiveDialog.DeleteConfirm(items)
        } else {
            executeDelete(items)
        }
    }

    fun executeDelete(items: List<FileItem>) {
        val paneIdx = _activePaneIndex.value
        viewModelScope.launch {
            _activeDialog.value = null
            paneFlow(paneIdx).update { it.copy(isOperationBusy = true) }
            when (val res = fileRepo.deleteItems(items.map { it.path })) {
                is FileOpResult.Success -> {
                    _primaryPane.update { it.copy(selectedPaths = emptySet()) }
                    _secondaryPane.update { it.copy(selectedPaths = emptySet()) }
                    emitMessage("${res.data} elemento/i eliminati")
                    refreshVolumesAndDirectories(initialLoad = false)
                }
                is FileOpResult.Error -> emitMessage(res.message)
                is FileOpResult.Conflict -> Unit
            }
            paneFlow(paneIdx).update { it.copy(isOperationBusy = false) }
        }
    }

    fun stageClipboard(mode: ClipboardMode, items: List<FileItem>, paneIndex: Int = _activePaneIndex.value) {
        if (items.isEmpty()) return
        val sourceDir = paneFlow(paneIndex).value.currentPath
        val clip = ClipboardState(mode = mode, items = items, sourceDirectory = sourceDir)
        _primaryPane.update { it.copy(clipboard = clip, selectedPaths = emptySet()) }
        _secondaryPane.update { it.copy(clipboard = clip, selectedPaths = emptySet()) }
        val label = if (mode == ClipboardMode.COPY) "pronti per la copia" else "pronti per lo spostamento"
        emitMessage("${items.size} elemento/i $label")
    }

    fun clearClipboard() {
        _primaryPane.update { it.copy(clipboard = null) }
        _secondaryPane.update { it.copy(clipboard = null) }
    }

    fun pasteClipboard(
        conflictResolution: ConflictResolution? = null,
        paneIndex: Int = _activePaneIndex.value,
    ) {
        val clipboard = paneFlow(paneIndex).value.clipboard ?: return
        val destDir = paneFlow(paneIndex).value.currentPath
        if (destDir.isEmpty()) return
        executeCopyOrMove(
            sourcePaths = clipboard.items.map { it.path },
            destDir = destDir,
            isMove = clipboard.mode == ClipboardMode.CUT,
            conflictResolution = conflictResolution,
            clearClipboardOnSuccess = true,
            isOverride = false,
        )
    }

    fun transferActiveSelectionToOtherPane(isMove: Boolean) {
        if (!_dualPaneEnabled.value) return
        val srcIdx = _activePaneIndex.value
        val dstIdx = if (srcIdx == 0) 1 else 0
        val selected = getSelectedItems(srcIdx)
        if (selected.isEmpty()) {
            emitMessage("Seleziona almeno un elemento nel pannello attivo")
            return
        }
        val destDir = paneFlow(dstIdx).value.currentPath
        if (destDir.isEmpty()) return
        executeCopyOrMove(
            sourcePaths = selected.map { it.path },
            destDir = destDir,
            isMove = isMove,
            conflictResolution = null,
            clearClipboardOnSuccess = false,
            isOverride = true,
        )
    }

    fun resolveConflictDialog(resolution: ConflictResolution) {
        val prompt = _activeDialog.value as? ActiveDialog.ConflictPrompt ?: return
        val overridePaths = prompt.sourcePathsOverride
        val overrideMove = prompt.isMoveOverride
        if (overridePaths != null && overrideMove != null) {
            executeCopyOrMove(
                sourcePaths = overridePaths,
                destDir = prompt.destinationDir,
                isMove = overrideMove,
                conflictResolution = resolution,
                clearClipboardOnSuccess = false,
                isOverride = true,
            )
        } else {
            pasteClipboard(conflictResolution = resolution)
        }
    }

    private fun executeCopyOrMove(
        sourcePaths: List<String>,
        destDir: String,
        isMove: Boolean,
        conflictResolution: ConflictResolution?,
        clearClipboardOnSuccess: Boolean,
        isOverride: Boolean,
    ) {
        val effectiveResolution = conflictResolution ?: when (settings.value.defaultConflictPolicy) {
            ConflictPolicyPref.ASK -> null
            ConflictPolicyPref.AUTO_RENAME -> ConflictResolution.AUTO_RENAME
            ConflictPolicyPref.OVERWRITE -> ConflictResolution.OVERWRITE
            ConflictPolicyPref.SKIP -> ConflictResolution.SKIP
        }
        viewModelScope.launch {
            _activeDialog.value = null
            _primaryPane.update { it.copy(isOperationBusy = true) }
            val res = fileRepo.copyOrMoveItems(
                sourcePaths = sourcePaths,
                destinationDirPath = destDir,
                isMove = isMove,
                conflictResolution = effectiveResolution,
            )
            when (res) {
                is FileOpResult.Success -> {
                    if (isMove) {
                        sourcePaths.forEach { oldPath ->
                            val movedFile = File(destDir, File(oldPath).name)
                            if (movedFile.exists() && movedFile.isDirectory) {
                                customizationRepo.onPathRenamedOrMoved(
                                    sourceId = FolderCustomization.SOURCE_LOCAL,
                                    oldPath = oldPath,
                                    newPath = movedFile.absolutePath,
                                )
                            }
                        }
                    }
                    if (clearClipboardOnSuccess) clearClipboard()
                    _primaryPane.update { it.copy(selectedPaths = emptySet()) }
                    _secondaryPane.update { it.copy(selectedPaths = emptySet()) }
                    val verb = if (isMove) "spostati" else "copiati"
                    val msg = if (res.data.skippedCount > 0) {
                        "${res.data.processedCount} $verb, ${res.data.skippedCount} saltati"
                    } else {
                        "${res.data.processedCount} elemento/i $verb"
                    }
                    emitMessage(msg)
                    refreshVolumesAndDirectories(initialLoad = false)
                }
                is FileOpResult.Conflict -> {
                    _activeDialog.value = ActiveDialog.ConflictPrompt(
                        conflictingNames = res.conflictingNames,
                        destinationDir = destDir,
                        sourcePathsOverride = if (isOverride) sourcePaths else null,
                        isMoveOverride = if (isOverride) isMove else null,
                    )
                }
                is FileOpResult.Error -> emitMessage(res.message)
            }
            _primaryPane.update { it.copy(isOperationBusy = false) }
        }
    }

    // Search screen actions
    fun updateSearchQuery(query: String) {
        _searchState.update { it.copy(query = query) }
        runSearch()
    }

    fun setSearchScope(scope: SearchScope) {
        _searchState.update { it.copy(scope = scope) }
        runSearch()
    }

    fun setSearchSort(field: SortField, order: SortOrder) {
        _searchState.update { it.copy(sortField = field, sortOrder = order) }
        runSearch()
    }

    fun runSearch() {
        val state = _searchState.value
        val query = state.query.trim()
        if (query.isEmpty()) {
            _searchState.update { it.copy(results = emptyList(), isLoading = false, error = null) }
            return
        }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _searchState.update { it.copy(isLoading = true, error = null) }
            val currentSettings = settings.value
            val res = when (state.scope) {
                SearchScope.CURRENT_LOCATION -> {
                    val path = activePaneState().currentPath
                    fileRepo.searchDirectory(
                        rootPath = path,
                        query = query,
                        showHidden = currentSettings.showHiddenFiles,
                        sortField = state.sortField,
                        sortOrder = state.sortOrder,
                    )
                }
                SearchScope.ALL_LOCATIONS -> {
                    fileRepo.searchAcrossVolumes(
                        volumes = _primaryPane.value.volumes,
                        query = query,
                        showHidden = currentSettings.showHiddenFiles,
                        sortField = state.sortField,
                        sortOrder = state.sortOrder,
                    )
                }
            }
            when (res) {
                is FileOpResult.Success -> _searchState.update {
                    it.copy(isLoading = false, results = res.data, error = null)
                }
                is FileOpResult.Error -> _searchState.update {
                    it.copy(isLoading = false, error = res.message)
                }
                is FileOpResult.Conflict -> Unit
            }
        }
    }

    // Room-backed Favorites & Folder Customizations & Categories
    fun toggleFavorite(
        path: String,
        sourceId: String = FolderCustomization.SOURCE_LOCAL,
        customLabel: String? = null,
    ) {
        viewModelScope.launch {
            val added = customizationRepo.toggleFavorite(sourceId, path, customLabel)
            emitMessage(if (added) "Aggiunto ai preferiti" else "Rimosso dai preferiti")
        }
    }

    fun addFavorite(
        path: String,
        label: String? = null,
        sourceId: String = FolderCustomization.SOURCE_LOCAL,
    ) {
        viewModelScope.launch {
            customizationRepo.addFavorite(sourceId, path, label)
            emitMessage("Cartella aggiunta alla Home")
        }
    }

    fun renameFavorite(
        sourceId: String,
        folderPath: String,
        newLabel: String,
    ) {
        viewModelScope.launch {
            customizationRepo.renameFavorite(sourceId, folderPath, newLabel)
            _activeDialog.value = null
            emitMessage("Nome preferito aggiornato")
        }
    }

    fun moveFavorite(sourceId: String, folderPath: String, delta: Int) {
        viewModelScope.launch { customizationRepo.moveFavorite(sourceId, folderPath, delta) }
    }

    fun removeFavorite(sourceId: String, folderPath: String) {
        viewModelScope.launch {
            customizationRepo.removeFavorite(sourceId, folderPath)
            emitMessage("Rimosso dai preferiti")
        }
    }

    fun saveFolderCustomization(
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
        viewModelScope.launch {
            customizationRepo.saveFolderCustomization(
                sourceId = sourceId,
                folderPath = folderPath,
                customLabel = customLabel,
                colorArgb = colorArgb,
                iconKey = iconKey,
                iconShape = iconShape,
                categoryId = categoryId,
                preferredViewMode = preferredViewMode,
                isFavorite = isFavorite,
            )
            _activeDialog.value = null
            emitMessage("Stile cartella salvato localmente")
        }
    }

    fun relinkFolderCustomization(customizationId: Long, newPath: String) {
        viewModelScope.launch {
            customizationRepo.relinkFolderPath(customizationId, newPath)
            _activeDialog.value = null
            emitMessage("Percorso cartella aggiornato")
        }
    }

    fun deleteFolderCustomization(id: Long) {
        viewModelScope.launch {
            customizationRepo.deleteCustomizationById(id)
            _activeDialog.value = null
            emitMessage("Personalizzazione cartella rimossa")
        }
    }

    fun createCategory(name: String, colorArgb: Long) {
        viewModelScope.launch {
            val id = customizationRepo.createCategory(name, colorArgb)
            if (id > 0) emitMessage("Categoria \"$name\" creata")
        }
    }

    fun updateCategory(category: FolderCategory) {
        viewModelScope.launch {
            customizationRepo.updateCategory(category)
            emitMessage("Categoria aggiornata")
        }
    }

    fun deleteCategory(categoryId: Long) {
        viewModelScope.launch {
            customizationRepo.deleteCategory(categoryId)
            emitMessage("Categoria eliminata")
        }
    }

    // Auto-saved Theme & Style actions (DataStore)
    fun selectThemePreset(preset: ThemePreset) {
        viewModelScope.launch { settingsRepo.selectPreset(preset) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepo.setThemeMode(mode) }
    }

    fun updateThemeColor(role: ThemeColorRole, argb: Long) {
        val updated = settings.value.themeConfig.customColors.withRole(role, argb)
        viewModelScope.launch { settingsRepo.updateColorTokens(updated) }
    }

    fun setColorIntensity(intensity: Float) {
        viewModelScope.launch { settingsRepo.setColorIntensity(intensity) }
    }

    fun setSurfaceAlpha(alpha: Float) {
        viewModelScope.launch { settingsRepo.setSurfaceAlpha(alpha) }
    }

    fun setGradientEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setGradientEnabled(enabled) }
    }

    fun setCornerRadius(dp: Int) {
        viewModelScope.launch { settingsRepo.setCornerRadius(dp) }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { settingsRepo.setFontScale(scale) }
    }

    fun setUiDensity(density: UiDensity) {
        viewModelScope.launch { settingsRepo.setUiDensity(density) }
    }

    fun setItemSpacing(dp: Int) {
        viewModelScope.launch { settingsRepo.setItemSpacing(dp) }
    }

    fun setMenuStyle(style: MenuStyleOption) {
        viewModelScope.launch { settingsRepo.setMenuStyle(style) }
    }

    fun setDialogStyle(style: DialogStyleOption) {
        viewModelScope.launch { settingsRepo.setDialogStyle(style) }
    }

    fun setFolderStyle(style: FolderStyleOption) {
        viewModelScope.launch { settingsRepo.setFolderStyle(style) }
    }

    fun setFolderIconShape(shape: FolderIconShape) {
        viewModelScope.launch { settingsRepo.setFolderIconShape(shape) }
    }

    fun updateButtonStyle(style: ButtonStyleConfig) {
        viewModelScope.launch { settingsRepo.updateButtonStyle(style) }
    }

    // Granular Resets (Section 5)
    fun resetThemeToDefault() {
        viewModelScope.launch {
            settingsRepo.resetThemeToDefault()
            emitMessage("Tema predefinito ripristinato (preferiti e categorie conservati)")
        }
    }

    fun resetColorsOnly() {
        viewModelScope.launch {
            settingsRepo.resetColorsOnly()
            emitMessage("Colori ripristinati")
        }
    }

    fun resetFolderStyles(clearIndividualFolders: Boolean) {
        viewModelScope.launch {
            if (clearIndividualFolders) {
                customizationRepo.resetFolderVisualStylesKeepFavorites()
            } else {
                settingsRepo.resetFolderStylePrefs()
            }
            emitMessage("Stile cartelle ripristinato (preferiti conservati)")
        }
    }

    fun resetMenuAndDialogStyles() {
        viewModelScope.launch {
            settingsRepo.resetMenuAndDialogStyles()
            emitMessage("Stile menu e dialoghi ripristinato")
        }
    }

    fun resetAllCustomizations(includeFavoritesAndCategories: Boolean) {
        viewModelScope.launch {
            customizationRepo.resetAllCustomizations(includeFavoritesAndCategories)
            _activeDialog.value = null
            emitMessage(
                if (includeFavoritesAndCategories) "Tutte le personalizzazioni ripristinate"
                else "Tema e impostazioni ripristinati (preferiti e categorie mantenuti)",
            )
        }
    }

    fun saveCustomThemeProfile(name: String) {
        val cfg = settings.value.themeConfig
        viewModelScope.launch {
            val saved = settingsRepo.saveCustomThemeProfile(name, cfg)
            emitMessage("Tema \"${saved.name}\" salvato")
        }
    }

    fun applyCustomThemeProfile(profile: CustomThemeProfile) {
        viewModelScope.launch {
            settingsRepo.applyCustomThemeProfile(profile)
            emitMessage("Tema \"${profile.name}\" applicato")
        }
    }

    fun deleteCustomThemeProfile(profileId: String) {
        viewModelScope.launch {
            settingsRepo.deleteCustomThemeProfile(profileId)
            emitMessage("Tema eliminato")
        }
    }

    // Backup Export / Import (Section 6)
    fun exportBackupToUri(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val json = customizationRepo.exportBackupJson()
                    getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Impossibile aprire il file di destinazione")
                }
            }
            result.onSuccess { emitMessage("Backup personalizzazioni esportato") }
                .onFailure { emitMessage("Errore esportazione: ${it.localizedMessage}") }
        }
    }

    fun importBackupFromUri(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val json = getApplication<Application>().contentResolver.openInputStream(uri)?.use { inp ->
                        inp.readBytes().toString(Charsets.UTF_8)
                    } ?: error("Impossibile leggere il file selezionato")
                    customizationRepo.importBackupJson(json)
                }
            }
            result.onSuccess { summary ->
                emitMessage(
                    "Backup importato: ${summary.categoriesImported} categorie, ${summary.foldersImported} cartelle",
                )
            }.onFailure {
                emitMessage("Errore importazione backup: ${it.localizedMessage}")
            }
        }
    }

    fun setViewMode(mode: ViewMode) {
        viewModelScope.launch { settingsRepo.setViewMode(mode) }
    }

    fun setIconSize(size: IconSizeOption) {
        viewModelScope.launch { settingsRepo.setIconSize(size) }
    }

    fun setDefaultSort(field: SortField, order: SortOrder) {
        viewModelScope.launch { settingsRepo.setDefaultSort(field, order) }
    }

    fun setShowHiddenFiles(show: Boolean) {
        viewModelScope.launch { settingsRepo.setShowHiddenFiles(show) }
    }

    fun setShowFileDetails(show: Boolean) {
        viewModelScope.launch { settingsRepo.setShowFileDetails(show) }
    }

    fun setConfirmDelete(confirm: Boolean) {
        viewModelScope.launch { settingsRepo.setConfirmDelete(confirm) }
    }

    fun setHomeGridColumns(cols: Int) {
        viewModelScope.launch { settingsRepo.setHomeGridColumns(cols) }
    }

    fun setDualPaneDefaultEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setDualPaneDefaultEnabled(enabled) }
    }

    fun setDualPaneButtonPosition(pos: SidePosition) {
        viewModelScope.launch { settingsRepo.setDualPaneButtonPosition(pos) }
    }

    fun setDefaultConflictPolicy(policy: ConflictPolicyPref) {
        viewModelScope.launch { settingsRepo.setDefaultConflictPolicy(policy) }
    }

    fun refreshCacheSize() {
        viewModelScope.launch {
            _cacheSizeBytes.value = settingsRepo.calculateCacheSizeBytes()
        }
    }

    fun clearAppCache() {
        viewModelScope.launch {
            PdfThumbnailCache.clearMemoryCache()
            _cacheSizeBytes.value = settingsRepo.clearAppCache()
            emitMessage("Cache temporanea svuotata")
        }
    }

    private fun emitMessage(message: String) {
        viewModelScope.launch { _snackbarMessages.emit(message) }
    }
}
