package com.example.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.ui.components.ExplorerDialogsHost
import com.example.ui.components.FilePreviewModal
import com.example.ui.screens.ExplorerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ThemeCustomizationScreen
import com.example.ui.theme.ArkFileTheme
import com.example.ui.theme.LocalAppDesignTokens
import com.example.ui.viewmodel.ActiveDialog
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import java.io.File

const val ROUTE_HOME = "home"
const val ROUTE_EXPLORER = "explorer"
const val ROUTE_SEARCH = "search"
const val ROUTE_SETTINGS = "settings"
const val ROUTE_THEME_STUDIO = "theme_studio"

@Composable
fun ArkFileApp(
    viewModel: MainViewModel = viewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val primaryPane by viewModel.primaryPane.collectAsStateWithLifecycle()
    val secondaryPane by viewModel.secondaryPane.collectAsStateWithLifecycle()
    val dualPaneEnabled by viewModel.dualPaneEnabled.collectAsStateWithLifecycle()
    val activePaneIndex by viewModel.activePaneIndex.collectAsStateWithLifecycle()
    val favoriteCards by viewModel.favoriteCards.collectAsStateWithLifecycle()
    val folderCustomizations by viewModel.folderCustomizations.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val customThemes by viewModel.customThemes.collectAsStateWithLifecycle()
    val searchState by viewModel.searchState.collectAsStateWithLifecycle()
    val activeDialog by viewModel.activeDialog.collectAsStateWithLifecycle()
    val previewState by viewModel.previewState.collectAsStateWithLifecycle()
    val cacheSizeBytes by viewModel.cacheSizeBytes.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()

    val legacyPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        viewModel.refreshPermissionAndVolumes()
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        uri?.let(viewModel::exportBackupToUri)
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        uri?.let(viewModel::importBackupFromUri)
    }

    val requestStoragePermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val intent = Intent(
                Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                Uri.parse("package:${context.packageName}"),
            )
            runCatching { context.startActivity(intent) }
                .onFailure {
                    context.startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
                }
        } else {
            val perms = if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
                arrayOf(
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                )
            } else {
                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
            legacyPermissionLauncher.launch(perms)
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshPermissionAndVolumes()
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val activePane = if (dualPaneEnabled && activePaneIndex == 1) secondaryPane else primaryPane
    val favoritePathSet = remember(favoriteCards) {
        favoriteCards.map { it.customization.folderPath }.toSet()
    }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val drawerScope = rememberCoroutineScope()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val canSwipeDrawer = currentRoute == ROUTE_HOME || currentRoute == ROUTE_EXPLORER || currentRoute == null

    BackHandler(enabled = drawerState.isOpen) {
        drawerScope.launch { drawerState.close() }
    }

    ArkFileTheme(themeConfig = settings.themeConfig) {
        val tokens = LocalAppDesignTokens.current
        val drawerItemColors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = tokens.selection,
            unselectedContainerColor = androidx.compose.ui.graphics.Color.Transparent,
            selectedIconColor = tokens.primary,
            unselectedIconColor = tokens.icon,
            selectedTextColor = tokens.primary,
            unselectedTextColor = tokens.textPrimary,
        )

        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = canSwipeDrawer,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = tokens.surfaceElevated,
                    drawerContentColor = tokens.textPrimary,
                    drawerShape = RoundedCornerShape(topEnd = tokens.cornerRadius, bottomEnd = tokens.cornerRadius),
                    modifier = Modifier
                        .width(304.dp)
                        .testTag("swipe_navigation_drawer"),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 16.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.home_brand_avatar),
                                contentDescription = stringResource(R.string.app_name),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, tokens.primary.copy(alpha = 0.7f), CircleShape),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = tokens.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "Menu rapido • Swipe da sinistra",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = tokens.border.copy(alpha = 0.55f))
                        Spacer(modifier = Modifier.height(10.dp))

                        NavigationDrawerItem(
                            label = { Text("Home (Preferiti)") },
                            selected = currentRoute == ROUTE_HOME,
                            icon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                            colors = drawerItemColors,
                            shape = RoundedCornerShape(tokens.cornerRadius),
                            onClick = {
                                drawerScope.launch { drawerState.close() }
                                navController.popBackStack(ROUTE_HOME, false)
                            },
                            modifier = Modifier.testTag("drawer_home_item"),
                        )

                        NavigationDrawerItem(
                            label = { Text(stringResource(R.string.nav_local_files)) },
                            selected = currentRoute == ROUTE_EXPLORER,
                            icon = { Icon(Icons.Rounded.FolderOpen, contentDescription = null) },
                            colors = drawerItemColors,
                            shape = RoundedCornerShape(tokens.cornerRadius),
                            onClick = {
                                drawerScope.launch { drawerState.close() }
                                navController.navigate(ROUTE_EXPLORER) {
                                    launchSingleTop = true
                                }
                            },
                            modifier = Modifier.testTag("drawer_local_files_item"),
                        )

                        if (primaryPane.volumes.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = tokens.border.copy(alpha = 0.45f))
                            Text(
                                text = "Archiviazione",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            )
                            primaryPane.volumes.forEach { volume ->
                                val isCurrentVol = currentRoute == ROUTE_EXPLORER &&
                                    activePane.activeVolume?.id == volume.id
                                val volIcon = when {
                                    volume.isRemovable -> Icons.Rounded.SdStorage
                                    volume.id == "internal" -> Icons.Rounded.PhoneAndroid
                                    else -> Icons.Rounded.Folder
                                }
                                NavigationDrawerItem(
                                    label = {
                                        Text(
                                            text = volume.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    selected = isCurrentVol,
                                    icon = { Icon(volIcon, contentDescription = null) },
                                    colors = drawerItemColors,
                                    shape = RoundedCornerShape(tokens.cornerRadius),
                                    onClick = {
                                        drawerScope.launch { drawerState.close() }
                                        viewModel.selectVolume(volume, activePaneIndex)
                                        navController.navigate(ROUTE_EXPLORER) {
                                            launchSingleTop = true
                                        }
                                    },
                                    modifier = Modifier.testTag("drawer_volume_${volume.id}"),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = tokens.border.copy(alpha = 0.45f))
                        Spacer(modifier = Modifier.height(8.dp))

                        NavigationDrawerItem(
                            label = { Text(stringResource(R.string.action_search)) },
                            selected = currentRoute == ROUTE_SEARCH,
                            icon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            colors = drawerItemColors,
                            shape = RoundedCornerShape(tokens.cornerRadius),
                            onClick = {
                                drawerScope.launch { drawerState.close() }
                                navController.navigate(ROUTE_SEARCH) {
                                    launchSingleTop = true
                                }
                            },
                            modifier = Modifier.testTag("drawer_search_item"),
                        )

                        NavigationDrawerItem(
                            label = { Text("Categorie e stili cartelle") },
                            selected = false,
                            icon = { Icon(Icons.Rounded.Category, contentDescription = null) },
                            colors = drawerItemColors,
                            shape = RoundedCornerShape(tokens.cornerRadius),
                            onClick = {
                                drawerScope.launch { drawerState.close() }
                                viewModel.showDialog(ActiveDialog.ManageCategories)
                            },
                            modifier = Modifier.testTag("drawer_categories_item"),
                        )

                        NavigationDrawerItem(
                            label = { Text("Personalizzazione e tema") },
                            selected = currentRoute == ROUTE_THEME_STUDIO,
                            icon = { Icon(Icons.Rounded.Palette, contentDescription = null) },
                            colors = drawerItemColors,
                            shape = RoundedCornerShape(tokens.cornerRadius),
                            onClick = {
                                drawerScope.launch { drawerState.close() }
                                navController.navigate(ROUTE_THEME_STUDIO) {
                                    launchSingleTop = true
                                }
                            },
                            modifier = Modifier.testTag("drawer_theme_item"),
                        )

                        NavigationDrawerItem(
                            label = { Text(stringResource(R.string.nav_settings)) },
                            selected = currentRoute == ROUTE_SETTINGS,
                            icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                            colors = drawerItemColors,
                            shape = RoundedCornerShape(tokens.cornerRadius),
                            onClick = {
                                drawerScope.launch { drawerState.close() }
                                navController.navigate(ROUTE_SETTINGS) {
                                    launchSingleTop = true
                                }
                            },
                            modifier = Modifier.testTag("drawer_settings_item"),
                        )
                    }
                }
            },
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                NavHost(
                    navController = navController,
                    startDestination = ROUTE_HOME,
                    modifier = Modifier.fillMaxSize(),
                ) {
                composable(ROUTE_HOME) {
                    HomeScreen(
                        favoriteCards = favoriteCards,
                        gridColumns = settings.homeGridColumns,
                        onToggleGridColumns = {
                            val next = if (settings.homeGridColumns == 2) 3 else 2
                            viewModel.setHomeGridColumns(next)
                        },
                        onOpenFavorite = { path ->
                            val target = File(path)
                            if (target.isDirectory) {
                                viewModel.navigateTo(path, 0)
                                navController.navigate(ROUTE_EXPLORER)
                            } else if (target.exists()) {
                                target.parentFile?.absolutePath?.let { viewModel.navigateTo(it, 0) }
                                navController.navigate(ROUTE_EXPLORER)
                            }
                        },
                        onCustomizeFavorite = { card ->
                            viewModel.showDialog(
                                ActiveDialog.CustomizeFolder(
                                    sourceId = card.customization.sourceId,
                                    folderPath = card.customization.folderPath,
                                    defaultName = File(card.customization.folderPath).name.ifEmpty { card.displayLabel },
                                ),
                            )
                        },
                        onRelinkFavorite = { card ->
                            viewModel.showDialog(ActiveDialog.RelinkFolder(card.customization))
                        },
                        onRenameFavorite = { card ->
                            viewModel.showDialog(
                                ActiveDialog.RenameFavorite(
                                    sourceId = card.customization.sourceId,
                                    folderPath = card.customization.folderPath,
                                    currentLabel = card.displayLabel,
                                ),
                            )
                        },
                        onMoveFavorite = viewModel::moveFavorite,
                        onRemoveFavorite = viewModel::removeFavorite,
                        onManageCategoriesClick = { viewModel.showDialog(ActiveDialog.ManageCategories) },
                        onAddFavoriteClick = {
                            val defaultPath = primaryPane.currentPath.ifBlank {
                                primaryPane.volumes.firstOrNull()?.rootPath ?: ""
                            }
                            viewModel.showDialog(ActiveDialog.AddFavoritePicker(defaultPath))
                        },
                        onCreateFolderClick = {
                            viewModel.setActivePane(0)
                            viewModel.showDialog(ActiveDialog.NewFolder)
                        },
                        onOpenLocalFiles = {
                            navController.navigate(ROUTE_EXPLORER) {
                                launchSingleTop = true
                            }
                        },
                        onOpenSearch = {
                            navController.navigate(ROUTE_SEARCH) {
                                launchSingleTop = true
                            }
                        },
                        onOpenSettings = {
                            navController.navigate(ROUTE_SETTINGS) {
                                launchSingleTop = true
                            }
                        },
                    )
                }

                composable(ROUTE_EXPLORER) {
                    ExplorerScreen(
                        primaryPane = primaryPane,
                        secondaryPane = secondaryPane,
                        dualPaneEnabled = dualPaneEnabled,
                        activePaneIndex = activePaneIndex,
                        settings = settings,
                        folderCustomizations = folderCustomizations,
                        categories = categories,
                        favoritePaths = favoritePathSet,
                        onBackToHome = { navController.popBackStack(ROUTE_HOME, false) },
                        onSetActivePane = viewModel::setActivePane,
                        onToggleDualPane = viewModel::toggleDualPane,
                        onSwapPanes = viewModel::swapPanes,
                        onTransferToOtherPane = viewModel::transferActiveSelectionToOtherPane,
                        onSelectVolume = viewModel::selectVolume,
                        onNavigateToPath = viewModel::navigateTo,
                        onNavigateUp = viewModel::navigateUp,
                        onRefresh = viewModel::refreshAllPanes,
                        onRequestStoragePermission = requestStoragePermission,
                        onToggleViewMode = viewModel::setViewMode,
                        onToggleSelection = viewModel::toggleSelection,
                        onSelectAll = viewModel::selectAllVisible,
                        onClearSelection = viewModel::clearSelection,
                        onOpenItem = viewModel::openItem,
                        onPreviewItem = viewModel::previewItem,
                        onOpenExternal = viewModel::openWithExternalApp,
                        onShareItems = viewModel::shareItems,
                        onStageClipboard = viewModel::stageClipboard,
                        onPasteClipboard = { idx -> viewModel.pasteClipboard(null, idx) },
                        onPasteIntoDirectory = { dir ->
                            viewModel.navigateTo(dir, activePaneIndex)
                            viewModel.pasteClipboard(null, activePaneIndex)
                        },
                        onClearClipboard = viewModel::clearClipboard,
                        onRequestDelete = viewModel::requestDelete,
                        onToggleFavorite = { path -> viewModel.toggleFavorite(path) },
                        onShowDialog = viewModel::showDialog,
                        onOpenSearch = {
                            navController.navigate(ROUTE_SEARCH) {
                                launchSingleTop = true
                            }
                        },
                        onOpenSettings = {
                            navController.navigate(ROUTE_SETTINGS) {
                                launchSingleTop = true
                            }
                        },
                        getSelectedItems = viewModel::getSelectedItems,
                    )
                }

                composable(ROUTE_SEARCH) {
                    SearchScreen(
                        state = searchState,
                        folderCustomizations = folderCustomizations,
                        categories = categories,
                        onBack = { navController.popBackStack() },
                        onQueryChange = viewModel::updateSearchQuery,
                        onScopeChange = viewModel::setSearchScope,
                        onSortChange = viewModel::setSearchSort,
                        onOpenResult = { item ->
                            if (item.isDirectory) {
                                viewModel.navigateTo(item.path, 0)
                                navController.navigate(ROUTE_EXPLORER) {
                                    popUpTo(ROUTE_HOME)
                                    launchSingleTop = true
                                }
                            } else {
                                viewModel.previewItem(item)
                            }
                        },
                    )
                }

                composable(ROUTE_SETTINGS) {
                    SettingsScreen(
                        settings = settings,
                        hasStoragePermission = primaryPane.hasStoragePermission,
                        cacheSizeBytes = cacheSizeBytes,
                        onBack = { navController.popBackStack() },
                        onOpenThemeStudio = {
                            navController.navigate(ROUTE_THEME_STUDIO) {
                                launchSingleTop = true
                            }
                        },
                        onManageCategories = { viewModel.showDialog(ActiveDialog.ManageCategories) },
                        onExportBackup = { exportBackupLauncher.launch("mrkfile_personalizzazioni.json") },
                        onImportBackup = { importBackupLauncher.launch(arrayOf("application/json", "*/*")) },
                        onRefreshCacheSize = viewModel::refreshCacheSize,
                        onClearCache = viewModel::clearAppCache,
                        onViewModeChange = viewModel::setViewMode,
                        onHomeGridColumnsChange = viewModel::setHomeGridColumns,
                        onDefaultSortChange = viewModel::setDefaultSort,
                        onShowHiddenChange = viewModel::setShowHiddenFiles,
                        onShowFileDetailsChange = viewModel::setShowFileDetails,
                        onConfirmDeleteChange = viewModel::setConfirmDelete,
                        onDualPaneDefaultChange = viewModel::setDualPaneDefaultEnabled,
                        onDualPaneBtnPosChange = viewModel::setDualPaneButtonPosition,
                        onConflictPolicyChange = viewModel::setDefaultConflictPolicy,
                        onRequestStoragePermission = requestStoragePermission,
                    )
                }

                composable(ROUTE_THEME_STUDIO) {
                    ThemeCustomizationScreen(
                        settings = settings,
                        customThemes = customThemes,
                        onBack = { navController.popBackStack() },
                        onSelectPreset = viewModel::selectThemePreset,
                        onSelectMode = viewModel::setThemeMode,
                        onUpdateColor = viewModel::updateThemeColor,
                        onIntensityChange = viewModel::setColorIntensity,
                        onSurfaceAlphaChange = viewModel::setSurfaceAlpha,
                        onGradientEnabledChange = viewModel::setGradientEnabled,
                        onCornerRadiusChange = viewModel::setCornerRadius,
                        onFontScaleChange = viewModel::setFontScale,
                        onIconSizeChange = viewModel::setIconSize,
                        onDensityChange = viewModel::setUiDensity,
                        onItemSpacingChange = viewModel::setItemSpacing,
                        onMenuStyleChange = viewModel::setMenuStyle,
                        onDialogStyleChange = viewModel::setDialogStyle,
                        onFolderStyleChange = viewModel::setFolderStyle,
                        onFolderIconShapeChange = viewModel::setFolderIconShape,
                        onButtonStyleChange = viewModel::updateButtonStyle,
                        onSaveCustomProfile = viewModel::saveCustomThemeProfile,
                        onApplyCustomProfile = viewModel::applyCustomThemeProfile,
                        onDeleteCustomProfile = viewModel::deleteCustomThemeProfile,
                        onManageCategories = { viewModel.showDialog(ActiveDialog.ManageCategories) },
                        onResetThemeToDefault = viewModel::resetThemeToDefault,
                        onResetColorsOnly = viewModel::resetColorsOnly,
                        onResetFolderStyles = viewModel::resetFolderStyles,
                        onResetMenuAndDialogStyles = viewModel::resetMenuAndDialogStyles,
                        onRequestResetAll = { viewModel.showDialog(ActiveDialog.ResetAllConfirm) },
                        onExportBackup = { exportBackupLauncher.launch("mrkfile_personalizzazioni.json") },
                        onImportBackup = { importBackupLauncher.launch(arrayOf("application/json", "*/*")) },
                    )
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 84.dp, start = 16.dp, end = 16.dp),
            )

            activeDialog?.let { dialog ->
                ExplorerDialogsHost(
                    dialog = dialog,
                    volumes = primaryPane.volumes,
                    folderCustomizations = folderCustomizations,
                    categories = categories,
                    currentSortField = activePane.sortField,
                    currentSortOrder = activePane.sortOrder,
                    onDismiss = viewModel::dismissDialog,
                    onCreateFolder = viewModel::createFolder,
                    onCreateFile = viewModel::createEmptyFile,
                    onRename = viewModel::renameItem,
                    onRenameFavorite = viewModel::renameFavorite,
                    onAddFavorite = { path, label -> viewModel.addFavorite(path, label) },
                    onConfirmDelete = viewModel::executeDelete,
                    onSelectSort = { f, o -> viewModel.setSort(f, o, activePaneIndex) },
                    onResolveConflict = viewModel::resolveConflictDialog,
                    onSaveFolderCustomization = viewModel::saveFolderCustomization,
                    onRelinkFolder = viewModel::relinkFolderCustomization,
                    onDeleteFolderCustomization = viewModel::deleteFolderCustomization,
                    onOpenRelinkDialog = { cust -> viewModel.showDialog(ActiveDialog.RelinkFolder(cust)) },
                    onCreateCategory = viewModel::createCategory,
                    onUpdateCategory = viewModel::updateCategory,
                    onDeleteCategory = viewModel::deleteCategory,
                    onResetAllCustomizations = viewModel::resetAllCustomizations,
                )
            }

            previewState?.let { preview ->
                FilePreviewModal(
                    state = preview,
                    onDismiss = viewModel::dismissPreview,
                    onShare = { viewModel.shareItems(listOf(it)) },
                    onOpenExternal = viewModel::openWithExternalApp,
                )
            }
        }
        }
    }
}
