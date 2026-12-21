package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.material.icons.rounded.ViewModule
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.LocalFileRepository
import com.example.model.AppSettings
import com.example.model.ConflictPolicyPref
import com.example.model.SidePosition
import com.example.model.SortField
import com.example.model.SortOrder
import com.example.model.ViewMode
import com.example.ui.components.CircularCommandButton
import com.example.ui.theme.LocalAppDesignTokens

@Composable
fun SettingsScreen(
    settings: AppSettings,
    hasStoragePermission: Boolean,
    cacheSizeBytes: Long,
    onBack: () -> Unit,
    onOpenThemeStudio: () -> Unit,
    onManageCategories: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onRefreshCacheSize: () -> Unit,
    onClearCache: () -> Unit,
    onViewModeChange: (ViewMode) -> Unit,
    onHomeGridColumnsChange: (Int) -> Unit,
    onDefaultSortChange: (SortField, SortOrder) -> Unit,
    onShowHiddenChange: (Boolean) -> Unit,
    onShowFileDetailsChange: (Boolean) -> Unit,
    onConfirmDeleteChange: (Boolean) -> Unit,
    onDualPaneDefaultChange: (Boolean) -> Unit,
    onDualPaneBtnPosChange: (SidePosition) -> Unit,
    onConflictPolicyChange: (ConflictPolicyPref) -> Unit,
    onRequestStoragePermission: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAppDesignTokens.current

    LaunchedEffect(Unit) {
        onRefreshCacheSize()
    }

    var showViewModeDialog by remember { mutableStateOf(false) }
    var showSortDialog by remember { mutableStateOf(false) }
    var showDualPanePosDialog by remember { mutableStateOf(false) }
    var showConflictPolicyDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CircularCommandButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.action_close),
                onClick = onBack,
                sizeOverride = 48.dp,
                modifier = Modifier.testTag("settings_back_button"),
            )
            Text(
                text = stringResource(R.string.nav_settings),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = tokens.textPrimary,
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 660.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // 1. Aspetto e personalizzazione
                SettingsSectionCard(title = "1. Aspetto e personalizzazione") {
                    SettingsActionRow(
                        icon = Icons.Rounded.Palette,
                        title = "Personalizzazione e tema",
                        subtitle = "${settings.themeConfig.preset.label} • Colori, pulsanti, menu, cartelle e ripristini",
                        onClick = onOpenThemeStudio,
                        showChevron = true,
                        modifier = Modifier.testTag("open_theme_studio"),
                    )
                    SectionDivider()
                    SettingsActionRow(
                        icon = Icons.Rounded.Category,
                        title = "Categorie e stili cartelle",
                        subtitle = "Gestisci categorie locali e ricollega percorsi mancanti",
                        onClick = onManageCategories,
                        showChevron = true,
                        modifier = Modifier.testTag("settings_manage_categories"),
                    )
                    SectionDivider()
                    SettingsActionRow(
                        icon = Icons.Rounded.Upload,
                        title = "Esporta backup personalizzazioni",
                        subtitle = "Salva tema, colori, categorie e preferiti in JSON locale",
                        onClick = onExportBackup,
                        modifier = Modifier.testTag("settings_export_backup"),
                    )
                    SectionDivider()
                    SettingsActionRow(
                        icon = Icons.Rounded.Download,
                        title = "Importa backup personalizzazioni",
                        subtitle = "Ripristina impostazioni e stili da un file JSON",
                        onClick = onImportBackup,
                        modifier = Modifier.testTag("settings_import_backup"),
                    )
                }

                // 2. Connessioni server
                SettingsSectionCard(title = "2. Connessioni server") {
                    SettingsInfoRow(
                        icon = Icons.Rounded.Dns,
                        title = "Profili server Debian (LAN / Remoto)",
                        subtitle = "Pronto per l'integrazione SMB in LAN e SFTP in sola lettura nelle fasi successive.",
                    )
                }

                // 3. Gestione file
                SettingsSectionCard(title = "3. Gestione file") {
                    SettingsActionRow(
                        icon = Icons.Rounded.GridView,
                        title = "Colonne preferiti Home",
                        subtitle = "${settings.homeGridColumns} colonne",
                        onClick = { onHomeGridColumnsChange(if (settings.homeGridColumns == 2) 3 else 2) },
                    )
                    SectionDivider()
                    SettingsActionRow(
                        icon = Icons.Rounded.ViewModule,
                        title = stringResource(R.string.settings_view_mode),
                        subtitle = settings.viewMode.label,
                        onClick = { showViewModeDialog = true },
                        modifier = Modifier.testTag("setting_view_mode"),
                    )
                    SectionDivider()
                    SettingsActionRow(
                        icon = Icons.Rounded.SortByAlpha,
                        title = stringResource(R.string.settings_default_sort),
                        subtitle = "${settings.defaultSortField.label} (${settings.defaultSortOrder.label})",
                        onClick = { showSortDialog = true },
                        modifier = Modifier.testTag("setting_default_sort"),
                    )
                    SectionDivider()
                    SettingsSwitchRow(
                        icon = Icons.Rounded.Visibility,
                        title = stringResource(R.string.settings_show_hidden),
                        subtitle = "Visualizza file e cartelle che iniziano con '.'",
                        checked = settings.showHiddenFiles,
                        onCheckedChange = onShowHiddenChange,
                        modifier = Modifier.testTag("setting_show_hidden"),
                    )
                    SectionDivider()
                    SettingsSwitchRow(
                        icon = Icons.Rounded.Info,
                        title = "Mostra dettagli file",
                        subtitle = "Estensione, dimensione e data modifica negli elenchi",
                        checked = settings.showFileDetails,
                        onCheckedChange = onShowFileDetailsChange,
                    )
                }

                // 4. Doppio pannello
                SettingsSectionCard(title = "4. Doppio pannello") {
                    SettingsSwitchRow(
                        icon = Icons.Rounded.ViewColumn,
                        title = "Attiva all'apertura file",
                        subtitle = "Disattivato per impostazione predefinita; attivabile anche dalla barra superiore",
                        checked = settings.dualPaneDefaultEnabled,
                        onCheckedChange = onDualPaneDefaultChange,
                        modifier = Modifier.testTag("setting_dual_pane_default"),
                    )
                    SectionDivider()
                    SettingsActionRow(
                        icon = Icons.Rounded.SwapHoriz,
                        title = "Posizione pulsante doppio pannello",
                        subtitle = settings.dualPaneButtonPosition.label,
                        onClick = { showDualPanePosDialog = true },
                        modifier = Modifier.testTag("setting_dual_pane_pos"),
                    )
                }

                // 5. Trasferimenti
                SettingsSectionCard(title = "5. Trasferimenti") {
                    SettingsActionRow(
                        icon = Icons.Rounded.SwapHoriz,
                        title = "Gestione conflitti file",
                        subtitle = settings.defaultConflictPolicy.label,
                        onClick = { showConflictPolicyDialog = true },
                        modifier = Modifier.testTag("setting_conflict_policy"),
                    )
                }

                // 6. Sicurezza
                SettingsSectionCard(title = "6. Sicurezza") {
                    SettingsActionRow(
                        icon = Icons.Rounded.LockOpen,
                        title = stringResource(R.string.settings_storage_permission),
                        subtitle = if (hasStoragePermission) {
                            stringResource(R.string.permission_granted)
                        } else {
                            stringResource(R.string.permission_missing)
                        },
                        onClick = onRequestStoragePermission,
                        modifier = Modifier.testTag("setting_storage_permission"),
                    )
                    SectionDivider()
                    SettingsSwitchRow(
                        icon = Icons.Rounded.DeleteForever,
                        title = stringResource(R.string.settings_confirm_delete),
                        subtitle = "Richiedi conferma prima di eliminare file o cartelle",
                        checked = settings.confirmDelete,
                        onCheckedChange = onConfirmDeleteChange,
                        modifier = Modifier.testTag("setting_confirm_delete"),
                    )
                    SectionDivider()
                    SettingsInfoRow(
                        icon = Icons.Rounded.Security,
                        title = "Archiviazione locale isolata",
                        subtitle = "Temi in DataStore e stili/categorie cartelle in Room DB: nessuna modifica ai file o alle cartelle del server.",
                    )
                }

                // 7. Cache
                SettingsSectionCard(title = "7. Cache") {
                    SettingsActionRow(
                        icon = Icons.Rounded.CleaningServices,
                        title = stringResource(R.string.settings_clear_cache),
                        subtitle = "Occupazione attuale: ${LocalFileRepository.formatBytes(cacheSizeBytes)}",
                        onClick = onClearCache,
                        modifier = Modifier.testTag("setting_clear_cache"),
                    )
                }

                // 8. Informazioni applicazione
                SettingsSectionCard(title = "8. Informazioni applicazione") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_mrkfile_icon),
                            contentDescription = stringResource(R.string.app_name),
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${stringResource(R.string.app_name)} ${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = tokens.textPrimary,
                            )
                            Text(
                                text = "Gestione file locali • Doppio pannello • Temi personalizzabili",
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.textSecondary,
                            )
                            Text(
                                text = "ID: ${BuildConfig.APPLICATION_ID}",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.textSecondary,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showViewModeDialog) {
        OptionChoiceDialog(
            title = stringResource(R.string.settings_view_mode),
            options = ViewMode.entries,
            selected = settings.viewMode,
            labelOf = { it.label },
            onSelect = {
                onViewModeChange(it)
                showViewModeDialog = false
            },
            onDismiss = { showViewModeDialog = false },
        )
    }

    if (showDualPanePosDialog) {
        OptionChoiceDialog(
            title = "Posizione pulsante doppio pannello",
            options = SidePosition.entries,
            selected = settings.dualPaneButtonPosition,
            labelOf = { it.label },
            onSelect = {
                onDualPaneBtnPosChange(it)
                showDualPanePosDialog = false
            },
            onDismiss = { showDualPanePosDialog = false },
        )
    }

    if (showConflictPolicyDialog) {
        OptionChoiceDialog(
            title = "Gestione conflitti file",
            options = ConflictPolicyPref.entries,
            selected = settings.defaultConflictPolicy,
            labelOf = { it.label },
            onSelect = {
                onConflictPolicyChange(it)
                showConflictPolicyDialog = false
            },
            onDismiss = { showConflictPolicyDialog = false },
        )
    }

    if (showSortDialog) {
        var field by remember { mutableStateOf(settings.defaultSortField) }
        var order by remember { mutableStateOf(settings.defaultSortOrder) }
        AlertDialog(
            onDismissRequest = { showSortDialog = false },
            containerColor = tokens.surfaceElevated,
            title = { Text(stringResource(R.string.settings_default_sort), color = tokens.textPrimary) },
            text = {
                Column {
                    SortField.entries.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { field = option }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = field == option, onClick = { field = option })
                            Text(option.label, color = tokens.textPrimary)
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = tokens.border)
                    SortOrder.entries.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { order = option }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = order == option, onClick = { order = option })
                            Text(option.label, color = tokens.textPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onDefaultSortChange(field, order)
                    showSortDialog = false
                }) {
                    Text(stringResource(R.string.action_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSortDialog = false }) {
                    Text(stringResource(R.string.action_cancel), color = tokens.textSecondary)
                }
            },
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    val tokens = LocalAppDesignTokens.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = tokens.primary,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        Surface(
            shape = RoundedCornerShape(tokens.cornerRadius),
            color = tokens.surface,
            border = BorderStroke(0.8.dp, tokens.border),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column { content() }
        }
    }
}

@Composable
private fun SectionDivider() {
    val tokens = LocalAppDesignTokens.current
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = tokens.border.copy(alpha = 0.55f),
    )
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    showChevron: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAppDesignTokens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tokens.primary)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = tokens.textSecondary)
        }
        if (showChevron) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = tokens.textSecondary,
            )
        }
    }
}

@Composable
private fun SettingsInfoRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
) {
    val tokens = LocalAppDesignTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tokens.primary)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = tokens.textSecondary)
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAppDesignTokens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tokens.primary)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = tokens.textSecondary)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun <T> OptionChoiceDialog(
    title: String,
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    val tokens = LocalAppDesignTokens.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = tokens.surfaceElevated,
        title = { Text(title, color = tokens.textPrimary) },
        text = {
            Column {
                options.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(option) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = option == selected, onClick = { onSelect(option) })
                        Text(text = labelOf(option), style = MaterialTheme.typography.bodyLarge, color = tokens.textPrimary)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_close))
            }
        },
    )
}
