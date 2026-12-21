package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DriveFileMove
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Palette
import com.example.R
import com.example.model.AppSettings
import com.example.model.ClipboardMode
import com.example.model.ExplorerContentState
import com.example.model.FileCategory
import com.example.model.FileItem
import com.example.model.FolderCategory
import com.example.model.FolderCustomization
import com.example.model.SidePosition
import com.example.model.StorageVolumeInfo
import com.example.model.ViewMode
import com.example.ui.components.BottomDualCommandRow
import com.example.ui.components.CircularCommandButton
import com.example.ui.components.FileContextAction
import com.example.ui.components.FileGridCard
import com.example.ui.components.FileListRow
import com.example.ui.components.FileTypeBadge
import com.example.ui.components.MinimalTopBar
import com.example.ui.components.StorageSelectorAndBreadcrumbs
import com.example.ui.theme.LocalAppDesignTokens
import com.example.ui.viewmodel.ActiveDialog
import com.example.ui.viewmodel.ExplorerUiState
import java.io.File

@Composable
fun ExplorerScreen(
    primaryPane: ExplorerUiState,
    secondaryPane: ExplorerUiState,
    dualPaneEnabled: Boolean,
    activePaneIndex: Int,
    settings: AppSettings,
    folderCustomizations: List<FolderCustomization>,
    categories: List<FolderCategory>,
    favoritePaths: Set<String>,
    onBackToHome: () -> Unit,
    onSetActivePane: (Int) -> Unit,
    onToggleDualPane: () -> Unit,
    onSwapPanes: () -> Unit,
    onTransferToOtherPane: (Boolean) -> Unit,
    onSelectVolume: (StorageVolumeInfo, Int) -> Unit,
    onNavigateToPath: (String, Int) -> Unit,
    onNavigateUp: (Int) -> Boolean,
    onRefresh: () -> Unit,
    onRequestStoragePermission: () -> Unit,
    onToggleViewMode: (ViewMode) -> Unit,
    onToggleSelection: (String, Int) -> Unit,
    onSelectAll: (Int) -> Unit,
    onClearSelection: (Int) -> Unit,
    onOpenItem: (FileItem, Int) -> Unit,
    onPreviewItem: (FileItem) -> Unit,
    onOpenExternal: (FileItem) -> Unit,
    onShareItems: (List<FileItem>) -> Unit,
    onStageClipboard: (ClipboardMode, List<FileItem>, Int) -> Unit,
    onPasteClipboard: (Int) -> Unit,
    onPasteIntoDirectory: (String) -> Unit,
    onClearClipboard: () -> Unit,
    onRequestDelete: (List<FileItem>) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onShowDialog: (ActiveDialog) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    getSelectedItems: (Int) -> List<FileItem>,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAppDesignTokens.current
    val activePane = if (dualPaneEnabled && activePaneIndex == 1) secondaryPane else primaryPane
    val selectionMode = activePane.selectedPaths.isNotEmpty()
    val canGoUp = activePane.activeVolume != null &&
        activePane.currentPath.isNotEmpty() &&
        activePane.currentPath != activePane.activeVolume.rootPath

    BackHandler {
        when {
            selectionMode -> onClearSelection(activePaneIndex)
            canGoUp -> onNavigateUp(activePaneIndex)
            else -> onBackToHome()
        }
    }

    var overflowExpanded by remember { mutableStateOf(false) }
    var addMenuExpanded by remember { mutableStateOf(false) }

    val customizationsByPath = remember(folderCustomizations) {
        folderCustomizations
            .filter { it.sourceId == FolderCustomization.SOURCE_LOCAL }
            .associateBy { it.folderPath.trimEnd('/').ifEmpty { "/" } }
    }
    val categoriesById = remember(categories) { categories.associateBy { it.id } }

    val normalizedCurrentPath = activePane.currentPath.trimEnd('/').ifEmpty { "/" }
    val currentFolderCustom = customizationsByPath[normalizedCurrentPath]
    val currentFolderCat = currentFolderCustom?.categoryId?.let { categoriesById[it] }

    val titleText = when {
        selectionMode -> "${activePane.selectedPaths.size} selezionati"
        canGoUp -> currentFolderCustom?.customLabel?.takeIf { it.isNotBlank() }
            ?: File(activePane.currentPath).name.ifEmpty { stringResource(R.string.nav_local_files) }
        else -> currentFolderCustom?.customLabel?.takeIf { it.isNotBlank() }
            ?: activePane.activeVolume?.label
            ?: stringResource(R.string.nav_local_files)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.background),
    ) {
        MinimalTopBar(
            title = titleText,
            subtitle = if (dualPaneEnabled) {
                "Doppio pannello • Pannello ${activePaneIndex + 1} attivo"
            } else {
                activePane.currentPath.takeIf { it.isNotBlank() }
            },
            leadingBadge = if (!selectionMode && currentFolderCustom != null) {
                {
                    FileTypeBadge(
                        category = FileCategory.FOLDER,
                        containerSize = 40.dp,
                        iconSize = 22.dp,
                        customColorArgb = currentFolderCustom.colorArgb ?: currentFolderCat?.colorArgb,
                        customIconKey = currentFolderCustom.iconKey,
                        customIconShape = currentFolderCustom.iconShape,
                        modifier = Modifier.testTag("topbar_folder_badge"),
                    )
                }
            } else null,
            showBack = true,
            onBack = {
                when {
                    selectionMode -> onClearSelection(activePaneIndex)
                    canGoUp -> onNavigateUp(activePaneIndex)
                    else -> onBackToHome()
                }
            },
            onSearchClick = onOpenSearch,
            onSettingsClick = onOpenSettings,
            extraActions = {
                if (settings.dualPaneButtonPosition == SidePosition.LEFT) {
                    CircularCommandButton(
                        icon = Icons.Rounded.ViewColumn,
                        contentDescription = "Attiva o disattiva doppio pannello",
                        onClick = onToggleDualPane,
                        active = dualPaneEnabled,
                        sizeOverride = 48.dp,
                        modifier = Modifier.testTag("toggle_dual_pane_button"),
                    )
                }
                if (!selectionMode) {
                    if (settings.dualPaneButtonPosition == SidePosition.RIGHT) {
                        CircularCommandButton(
                            icon = Icons.Rounded.ViewColumn,
                            contentDescription = "Attiva o disattiva doppio pannello",
                            onClick = onToggleDualPane,
                            active = dualPaneEnabled,
                            sizeOverride = 48.dp,
                            modifier = Modifier.testTag("toggle_dual_pane_button"),
                        )
                    }
                    Box {
                        CircularCommandButton(
                            icon = Icons.Rounded.MoreVert,
                            contentDescription = "Menu operazioni",
                            onClick = { overflowExpanded = true },
                            sizeOverride = 48.dp,
                            modifier = Modifier.testTag("explorer_overflow_button"),
                        )
                        DropdownMenu(
                            expanded = overflowExpanded,
                            onDismissRequest = { overflowExpanded = false },
                            containerColor = tokens.surfaceElevated,
                            shape = RoundedCornerShape(tokens.cornerRadius),
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (dualPaneEnabled) "Disattiva doppio pannello" else "Attiva doppio pannello",
                                        color = tokens.textPrimary,
                                    )
                                },
                                leadingIcon = { Icon(Icons.Rounded.ViewColumn, contentDescription = null, tint = tokens.primary) },
                                onClick = {
                                    overflowExpanded = false
                                    onToggleDualPane()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.action_sort), color = tokens.textPrimary) },
                                leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = null, tint = tokens.icon) },
                                onClick = {
                                    overflowExpanded = false
                                    onShowDialog(ActiveDialog.SortPicker)
                                },
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (settings.viewMode == ViewMode.LIST) "Vista griglia" else "Vista elenco",
                                        color = tokens.textPrimary,
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        if (settings.viewMode == ViewMode.LIST) Icons.Rounded.GridView else Icons.AutoMirrored.Rounded.ViewList,
                                        contentDescription = null,
                                        tint = tokens.icon,
                                    )
                                },
                                onClick = {
                                    overflowExpanded = false
                                    val next = if (settings.viewMode == ViewMode.LIST) ViewMode.GRID else ViewMode.LIST
                                    onToggleViewMode(next)
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Categorie e stili cartelle", color = tokens.textPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.Category, contentDescription = null, tint = tokens.primary) },
                                onClick = {
                                    overflowExpanded = false
                                    onShowDialog(ActiveDialog.ManageCategories)
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.action_refresh), color = tokens.textPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.Refresh, contentDescription = null, tint = tokens.icon) },
                                onClick = {
                                    overflowExpanded = false
                                    onRefresh()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Torna alla Home", color = tokens.textPrimary) },
                                leadingIcon = { Icon(Icons.Rounded.Home, contentDescription = null, tint = tokens.icon) },
                                onClick = {
                                    overflowExpanded = false
                                    onBackToHome()
                                },
                            )
                        }
                    }
                }
            },
        )

        if (primaryPane.isOperationBusy || secondaryPane.isOperationBusy) {
            LinearProgressIndicator(
                color = tokens.primary,
                trackColor = tokens.surface,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // Contextual selection bar
        AnimatedVisibility(visible = selectionMode) {
            Surface(
                color = tokens.selection,
                shape = RoundedCornerShape(tokens.cornerRadius),
                border = BorderStroke(1.dp, tokens.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row {
                        CircularCommandButton(
                            icon = Icons.Rounded.SelectAll,
                            contentDescription = stringResource(R.string.action_select_all),
                            onClick = { onSelectAll(activePaneIndex) },
                            sizeOverride = 48.dp,
                            modifier = Modifier.testTag("select_all_button"),
                        )
                        CircularCommandButton(
                            icon = Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.action_copy),
                            onClick = { onStageClipboard(ClipboardMode.COPY, getSelectedItems(activePaneIndex), activePaneIndex) },
                            sizeOverride = 48.dp,
                            modifier = Modifier.testTag("multi_copy_button"),
                        )
                        CircularCommandButton(
                            icon = Icons.Rounded.ContentCut,
                            contentDescription = stringResource(R.string.action_cut),
                            onClick = { onStageClipboard(ClipboardMode.CUT, getSelectedItems(activePaneIndex), activePaneIndex) },
                            sizeOverride = 48.dp,
                            modifier = Modifier.testTag("multi_cut_button"),
                        )
                        CircularCommandButton(
                            icon = Icons.Rounded.Share,
                            contentDescription = stringResource(R.string.action_share),
                            onClick = { onShareItems(getSelectedItems(activePaneIndex)) },
                            sizeOverride = 48.dp,
                            modifier = Modifier.testTag("multi_share_button"),
                        )
                        CircularCommandButton(
                            icon = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.action_delete),
                            onClick = { onRequestDelete(getSelectedItems(activePaneIndex)) },
                            sizeOverride = 48.dp,
                            tintOverride = tokens.error,
                            modifier = Modifier.testTag("multi_delete_button"),
                        )
                    }
                    CircularCommandButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_cancel),
                        onClick = { onClearSelection(activePaneIndex) },
                        sizeOverride = 48.dp,
                        modifier = Modifier.testTag("clear_selection_button"),
                    )
                }
            }
        }

        // Dual pane cross-panel toolbar
        AnimatedVisibility(visible = dualPaneEnabled) {
            Surface(
                color = tokens.surface,
                shape = RoundedCornerShape(tokens.cornerRadius),
                border = BorderStroke(0.9.dp, tokens.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .testTag("dual_pane_toolbar"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TextButton(
                        onClick = onSwapPanes,
                        modifier = Modifier.testTag("swap_panes_button"),
                    ) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Scambia")
                    }
                    OutlinedButton(
                        onClick = { onTransferToOtherPane(false) },
                        enabled = activePane.selectedPaths.isNotEmpty(),
                        modifier = Modifier.testTag("dual_pane_copy_button"),
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copia →")
                    }
                    OutlinedButton(
                        onClick = { onTransferToOtherPane(true) },
                        enabled = activePane.selectedPaths.isNotEmpty(),
                        modifier = Modifier.testTag("dual_pane_move_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.DriveFileMove, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sposta →")
                    }
                }
            }
        }

        // Clipboard bar
        AnimatedVisibility(visible = activePane.clipboard != null) {
            val clip = activePane.clipboard
            if (clip != null) {
                Surface(
                    color = tokens.selection,
                    shape = RoundedCornerShape(tokens.cornerRadius),
                    border = BorderStroke(1.dp, tokens.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentPaste,
                            contentDescription = null,
                            tint = tokens.primary,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "${clip.items.size} (${if (clip.mode == ClipboardMode.COPY) "Copia" else "Sposta"})",
                            style = MaterialTheme.typography.labelLarge,
                            color = tokens.textPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(
                            onClick = onClearClipboard,
                            modifier = Modifier.testTag("clipboard_cancel_button"),
                        ) {
                            Text(stringResource(R.string.action_cancel), color = tokens.textSecondary)
                        }
                        Button(
                            onClick = { onPasteClipboard(activePaneIndex) },
                            modifier = Modifier.testTag("clipboard_paste_button"),
                        ) {
                            Text(stringResource(R.string.action_paste))
                        }
                    }
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            val sideBySide = dualPaneEnabled && maxWidth >= 540.dp
            if (!dualPaneEnabled) {
                ExplorerPaneBody(
                    paneIndex = 0,
                    uiState = primaryPane,
                    isActivePane = true,
                    showPaneHeader = false,
                    compact = false,
                    settings = settings,
                    customizationsByPath = customizationsByPath,
                    categoriesById = categoriesById,
                    favoritePaths = favoritePaths,
                    onActivatePane = { onSetActivePane(0) },
                    onSelectVolume = { onSelectVolume(it, 0) },
                    onNavigateToPath = { onNavigateToPath(it, 0) },
                    onRefresh = onRefresh,
                    onRequestStoragePermission = onRequestStoragePermission,
                    onToggleSelection = { onToggleSelection(it, 0) },
                    onOpenItem = { onOpenItem(it, 0) },
                    onPreviewItem = onPreviewItem,
                    onOpenExternal = onOpenExternal,
                    onShareItems = onShareItems,
                    onStageClipboard = { mode, items -> onStageClipboard(mode, items, 0) },
                    onPasteIntoDirectory = onPasteIntoDirectory,
                    onShowDialog = onShowDialog,
                    onRequestDelete = onRequestDelete,
                    onToggleFavorite = onToggleFavorite,
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (sideBySide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ExplorerPaneBody(
                        paneIndex = 0,
                        uiState = primaryPane,
                        isActivePane = activePaneIndex == 0,
                        showPaneHeader = true,
                        compact = true,
                        settings = settings,
                        customizationsByPath = customizationsByPath,
                        categoriesById = categoriesById,
                        favoritePaths = favoritePaths,
                        onActivatePane = { onSetActivePane(0) },
                        onSelectVolume = { onSelectVolume(it, 0) },
                        onNavigateToPath = { onNavigateToPath(it, 0) },
                        onRefresh = onRefresh,
                        onRequestStoragePermission = onRequestStoragePermission,
                        onToggleSelection = { onToggleSelection(it, 0) },
                        onOpenItem = { onOpenItem(it, 0) },
                        onPreviewItem = onPreviewItem,
                        onOpenExternal = onOpenExternal,
                        onShareItems = onShareItems,
                        onStageClipboard = { mode, items -> onStageClipboard(mode, items, 0) },
                        onPasteIntoDirectory = onPasteIntoDirectory,
                        onShowDialog = onShowDialog,
                        onRequestDelete = onRequestDelete,
                        onToggleFavorite = onToggleFavorite,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                    ExplorerPaneBody(
                        paneIndex = 1,
                        uiState = secondaryPane,
                        isActivePane = activePaneIndex == 1,
                        showPaneHeader = true,
                        compact = true,
                        settings = settings,
                        customizationsByPath = customizationsByPath,
                        categoriesById = categoriesById,
                        favoritePaths = favoritePaths,
                        onActivatePane = { onSetActivePane(1) },
                        onSelectVolume = { onSelectVolume(it, 1) },
                        onNavigateToPath = { onNavigateToPath(it, 1) },
                        onRefresh = onRefresh,
                        onRequestStoragePermission = onRequestStoragePermission,
                        onToggleSelection = { onToggleSelection(it, 1) },
                        onOpenItem = { onOpenItem(it, 1) },
                        onPreviewItem = onPreviewItem,
                        onOpenExternal = onOpenExternal,
                        onShareItems = onShareItems,
                        onStageClipboard = { mode, items -> onStageClipboard(mode, items, 1) },
                        onPasteIntoDirectory = onPasteIntoDirectory,
                        onShowDialog = onShowDialog,
                        onRequestDelete = onRequestDelete,
                        onToggleFavorite = onToggleFavorite,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ExplorerPaneBody(
                        paneIndex = 0,
                        uiState = primaryPane,
                        isActivePane = activePaneIndex == 0,
                        showPaneHeader = true,
                        compact = true,
                        settings = settings,
                        customizationsByPath = customizationsByPath,
                        categoriesById = categoriesById,
                        favoritePaths = favoritePaths,
                        onActivatePane = { onSetActivePane(0) },
                        onSelectVolume = { onSelectVolume(it, 0) },
                        onNavigateToPath = { onNavigateToPath(it, 0) },
                        onRefresh = onRefresh,
                        onRequestStoragePermission = onRequestStoragePermission,
                        onToggleSelection = { onToggleSelection(it, 0) },
                        onOpenItem = { onOpenItem(it, 0) },
                        onPreviewItem = onPreviewItem,
                        onOpenExternal = onOpenExternal,
                        onShareItems = onShareItems,
                        onStageClipboard = { mode, items -> onStageClipboard(mode, items, 0) },
                        onPasteIntoDirectory = onPasteIntoDirectory,
                        onShowDialog = onShowDialog,
                        onRequestDelete = onRequestDelete,
                        onToggleFavorite = onToggleFavorite,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    )
                    ExplorerPaneBody(
                        paneIndex = 1,
                        uiState = secondaryPane,
                        isActivePane = activePaneIndex == 1,
                        showPaneHeader = true,
                        compact = true,
                        settings = settings,
                        customizationsByPath = customizationsByPath,
                        categoriesById = categoriesById,
                        favoritePaths = favoritePaths,
                        onActivatePane = { onSetActivePane(1) },
                        onSelectVolume = { onSelectVolume(it, 1) },
                        onNavigateToPath = { onNavigateToPath(it, 1) },
                        onRefresh = onRefresh,
                        onRequestStoragePermission = onRequestStoragePermission,
                        onToggleSelection = { onToggleSelection(it, 1) },
                        onOpenItem = { onOpenItem(it, 1) },
                        onPreviewItem = onPreviewItem,
                        onOpenExternal = onOpenExternal,
                        onShareItems = onShareItems,
                        onStageClipboard = { mode, items -> onStageClipboard(mode, items, 1) },
                        onPasteIntoDirectory = onPasteIntoDirectory,
                        onShowDialog = onShowDialog,
                        onRequestDelete = onRequestDelete,
                        onToggleFavorite = onToggleFavorite,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    )
                }
            }
        }

        BottomDualCommandRow(
            onAddClick = { addMenuExpanded = true },
            addContent = {
                DropdownMenu(
                    expanded = addMenuExpanded,
                    onDismissRequest = { addMenuExpanded = false },
                    containerColor = tokens.surfaceElevated,
                    shape = RoundedCornerShape(tokens.cornerRadius),
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_new_folder), color = tokens.textPrimary) },
                        leadingIcon = { Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, tint = tokens.primary) },
                        onClick = {
                            addMenuExpanded = false
                            onShowDialog(ActiveDialog.NewFolder)
                        },
                        modifier = Modifier.testTag("fab_new_folder"),
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_new_file), color = tokens.textPrimary) },
                        leadingIcon = { Icon(Icons.Rounded.NoteAdd, contentDescription = null, tint = tokens.icon) },
                        onClick = {
                            addMenuExpanded = false
                            onShowDialog(ActiveDialog.NewFile)
                        },
                        modifier = Modifier.testTag("fab_new_file"),
                    )
                    if (activePane.currentPath.isNotBlank()) {
                        HorizontalDivider(color = tokens.border.copy(alpha = 0.5f))
                        DropdownMenuItem(
                            text = { Text("Personalizza questa cartella", color = tokens.textPrimary) },
                            leadingIcon = { Icon(Icons.Rounded.Palette, contentDescription = null, tint = tokens.primary) },
                            onClick = {
                                addMenuExpanded = false
                                onShowDialog(
                                    ActiveDialog.CustomizeFolder(
                                        sourceId = FolderCustomization.SOURCE_LOCAL,
                                        folderPath = activePane.currentPath,
                                        defaultName = File(activePane.currentPath).name.ifEmpty { activePane.currentPath },
                                    ),
                                )
                            },
                        )
                        DropdownMenuItem(
                            text = { Text("Aggiungi cartella ai preferiti", color = tokens.textPrimary) },
                            leadingIcon = { Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, tint = tokens.primary) },
                            onClick = {
                                addMenuExpanded = false
                                onToggleFavorite(activePane.currentPath)
                            },
                        )
                    }
                }
            },
        )
    }
}

@Composable
private fun ExplorerPaneBody(
    paneIndex: Int,
    uiState: ExplorerUiState,
    isActivePane: Boolean,
    showPaneHeader: Boolean,
    compact: Boolean,
    settings: AppSettings,
    customizationsByPath: Map<String, FolderCustomization>,
    categoriesById: Map<Long, FolderCategory>,
    favoritePaths: Set<String>,
    onActivatePane: () -> Unit,
    onSelectVolume: (StorageVolumeInfo) -> Unit,
    onNavigateToPath: (String) -> Unit,
    onRefresh: () -> Unit,
    onRequestStoragePermission: () -> Unit,
    onToggleSelection: (String) -> Unit,
    onOpenItem: (FileItem) -> Unit,
    onPreviewItem: (FileItem) -> Unit,
    onOpenExternal: (FileItem) -> Unit,
    onShareItems: (List<FileItem>) -> Unit,
    onStageClipboard: (ClipboardMode, List<FileItem>) -> Unit,
    onPasteIntoDirectory: (String) -> Unit,
    onShowDialog: (ActiveDialog) -> Unit,
    onRequestDelete: (List<FileItem>) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAppDesignTokens.current
    val selectionMode = uiState.selectedPaths.isNotEmpty()
    val paneShape = RoundedCornerShape(tokens.cornerRadius)
    val effectiveViewMode = customizationsByPath[uiState.currentPath.trimEnd('/').ifEmpty { "/" }]?.preferredViewMode
        ?: settings.viewMode

    Surface(
        shape = if (showPaneHeader) paneShape else RoundedCornerShape(0.dp),
        color = tokens.background,
        border = if (showPaneHeader) {
            BorderStroke(
                width = if (isActivePane) 1.6.dp else 0.8.dp,
                color = if (isActivePane) tokens.primary else tokens.border.copy(alpha = 0.6f),
            )
        } else null,
        modifier = modifier
            .then(if (showPaneHeader) Modifier.clickable { onActivatePane() } else Modifier)
            .testTag("explorer_pane_$paneIndex"),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (showPaneHeader) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isActivePane) tokens.selection.copy(alpha = 0.55f) else tokens.surface)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Pannello ${paneIndex + 1} • ${File(uiState.currentPath).name.ifEmpty { uiState.activeVolume?.label ?: "" }}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isActivePane) FontWeight.Bold else FontWeight.Medium,
                        color = if (isActivePane) tokens.primary else tokens.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (isActivePane) {
                        Text(
                            text = "ATTIVO",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.primary,
                        )
                    }
                }
            }

            StorageSelectorAndBreadcrumbs(
                volumes = uiState.volumes,
                activeVolume = uiState.activeVolume,
                currentPath = uiState.currentPath,
                onSelectVolume = {
                    onActivatePane()
                    onSelectVolume(it)
                },
                onNavigateToPath = {
                    onActivatePane()
                    onNavigateToPath(it)
                },
                compact = compact,
            )

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (val content = uiState.contentState) {
                    is ExplorerContentState.Loading -> {
                        CircularProgressIndicator(
                            color = tokens.primary,
                            modifier = Modifier.align(Alignment.Center),
                        )
                    }
                    is ExplorerContentState.PermissionRequired -> {
                        PermissionRequiredCard(
                            onGrantClick = onRequestStoragePermission,
                            onUseAppSandbox = {
                                uiState.volumes.firstOrNull { it.id == "app_private" }?.let(onSelectVolume)
                            },
                            hasAppSandbox = uiState.volumes.any { it.id == "app_private" },
                            modifier = Modifier.align(Alignment.Center),
                        )
                    }
                    is ExplorerContentState.Error -> {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = tokens.error,
                                modifier = Modifier.size(44.dp),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = content.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.textPrimary,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            OutlinedButton(onClick = onRefresh) {
                                Text(stringResource(R.string.action_refresh))
                            }
                        }
                    }
                    is ExplorerContentState.Ready -> {
                        if (content.items.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FolderOff,
                                    contentDescription = null,
                                    tint = tokens.textSecondary.copy(alpha = 0.6f),
                                    modifier = Modifier.size(48.dp),
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = stringResource(R.string.empty_folder_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = tokens.textPrimary,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.empty_folder_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.textSecondary,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        } else if (effectiveViewMode == ViewMode.LIST || compact) {
                            LazyColumn(
                                contentPadding = PaddingValues(top = 6.dp, bottom = 16.dp),
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                items(content.items, key = { "${paneIndex}_${it.path}" }) { item ->
                                    val isSelected = item.path in uiState.selectedPaths
                                    val normalizedPath = item.path.trimEnd('/').ifEmpty { "/" }
                                    val custom = if (item.isDirectory) customizationsByPath[normalizedPath] else null
                                    val cat = custom?.categoryId?.let { categoriesById[it] }
                                    FileListRow(
                                        item = item,
                                        iconSize = settings.iconSize,
                                        showDetails = settings.showFileDetails,
                                        isSelected = isSelected,
                                        selectionMode = selectionMode,
                                        isFavorite = item.path in favoritePaths,
                                        hasClipboard = uiState.clipboard != null,
                                        folderCustomization = custom,
                                        folderCategory = cat,
                                        compact = compact,
                                        onClick = {
                                            onActivatePane()
                                            if (selectionMode) onToggleSelection(item.path)
                                            else onOpenItem(item)
                                        },
                                        onLongClick = {
                                            onActivatePane()
                                            onToggleSelection(item.path)
                                        },
                                        onAction = { action ->
                                            onActivatePane()
                                            handleContextAction(
                                                action = action,
                                                item = item,
                                                onOpenItem = onOpenItem,
                                                onPreviewItem = onPreviewItem,
                                                onOpenExternal = onOpenExternal,
                                                onStageClipboard = onStageClipboard,
                                                onPasteIntoDirectory = onPasteIntoDirectory,
                                                onShowDialog = onShowDialog,
                                                onRequestDelete = onRequestDelete,
                                                onShareItems = onShareItems,
                                                onToggleFavorite = onToggleFavorite,
                                            )
                                        },
                                    )
                                }
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 104.dp),
                                contentPadding = PaddingValues(
                                    start = 10.dp,
                                    end = 10.dp,
                                    top = 6.dp,
                                    bottom = 16.dp,
                                ),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                items(content.items, key = { "${paneIndex}_${it.path}" }) { item ->
                                    val isSelected = item.path in uiState.selectedPaths
                                    val normalizedPath = item.path.trimEnd('/').ifEmpty { "/" }
                                    val custom = if (item.isDirectory) customizationsByPath[normalizedPath] else null
                                    val cat = custom?.categoryId?.let { categoriesById[it] }
                                    FileGridCard(
                                        item = item,
                                        iconSize = settings.iconSize,
                                        showDetails = settings.showFileDetails,
                                        isSelected = isSelected,
                                        selectionMode = selectionMode,
                                        isFavorite = item.path in favoritePaths,
                                        hasClipboard = uiState.clipboard != null,
                                        folderCustomization = custom,
                                        folderCategory = cat,
                                        onClick = {
                                            onActivatePane()
                                            if (selectionMode) onToggleSelection(item.path)
                                            else onOpenItem(item)
                                        },
                                        onLongClick = {
                                            onActivatePane()
                                            onToggleSelection(item.path)
                                        },
                                        onAction = { action ->
                                            onActivatePane()
                                            handleContextAction(
                                                action = action,
                                                item = item,
                                                onOpenItem = onOpenItem,
                                                onPreviewItem = onPreviewItem,
                                                onOpenExternal = onOpenExternal,
                                                onStageClipboard = onStageClipboard,
                                                onPasteIntoDirectory = onPasteIntoDirectory,
                                                onShowDialog = onShowDialog,
                                                onRequestDelete = onRequestDelete,
                                                onShareItems = onShareItems,
                                                onToggleFavorite = onToggleFavorite,
                                            )
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun handleContextAction(
    action: FileContextAction,
    item: FileItem,
    onOpenItem: (FileItem) -> Unit,
    onPreviewItem: (FileItem) -> Unit,
    onOpenExternal: (FileItem) -> Unit,
    onStageClipboard: (ClipboardMode, List<FileItem>) -> Unit,
    onPasteIntoDirectory: (String) -> Unit,
    onShowDialog: (ActiveDialog) -> Unit,
    onRequestDelete: (List<FileItem>) -> Unit,
    onShareItems: (List<FileItem>) -> Unit,
    onToggleFavorite: (String) -> Unit,
) {
    when (action) {
        FileContextAction.OPEN -> onOpenItem(item)
        FileContextAction.PREVIEW -> onPreviewItem(item)
        FileContextAction.OPEN_EXTERNAL -> onOpenExternal(item)
        FileContextAction.COPY -> onStageClipboard(ClipboardMode.COPY, listOf(item))
        FileContextAction.CUT, FileContextAction.MOVE -> onStageClipboard(ClipboardMode.CUT, listOf(item))
        FileContextAction.PASTE_INTO -> if (item.isDirectory) onPasteIntoDirectory(item.path)
        FileContextAction.RENAME -> onShowDialog(ActiveDialog.Rename(item))
        FileContextAction.DELETE -> onRequestDelete(listOf(item))
        FileContextAction.SHARE -> onShareItems(listOf(item))
        FileContextAction.INFO -> onShowDialog(ActiveDialog.Info(item))
        FileContextAction.TOGGLE_FAVORITE -> onToggleFavorite(item.path)
        FileContextAction.CUSTOMIZE_FOLDER -> onShowDialog(
            ActiveDialog.CustomizeFolder(
                sourceId = FolderCustomization.SOURCE_LOCAL,
                folderPath = item.path,
                defaultName = item.name,
            ),
        )
    }
}

@Composable
private fun PermissionRequiredCard(
    onGrantClick: () -> Unit,
    onUseAppSandbox: () -> Unit,
    hasAppSandbox: Boolean,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAppDesignTokens.current
    Surface(
        shape = RoundedCornerShape(tokens.cornerRadius),
        color = tokens.surface,
        border = BorderStroke(1.dp, tokens.border),
        modifier = modifier
            .fillMaxWidth()
            .padding(20.dp),
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Rounded.LockOpen,
                contentDescription = null,
                tint = tokens.primary,
                modifier = Modifier.size(44.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.permission_banner_title),
                style = MaterialTheme.typography.titleMedium,
                color = tokens.textPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.permission_banner_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.textSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onGrantClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("grant_storage_permission_button"),
            ) {
                Text(stringResource(R.string.permission_grant_button))
            }
            if (hasAppSandbox) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onUseAppSandbox,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.storage_app_sandbox))
                }
            }
        }
    }
}
