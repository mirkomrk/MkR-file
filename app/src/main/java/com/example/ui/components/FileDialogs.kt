package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LocalFileRepository
import com.example.data.ThemePresets
import com.example.model.ConflictResolution
import com.example.model.DialogStyleOption
import com.example.model.FileCategory
import com.example.model.FileItem
import com.example.model.FolderCategory
import com.example.model.FolderCustomization
import com.example.model.FolderIconChoice
import com.example.model.FolderIconShape
import com.example.model.SortField
import com.example.model.SortOrder
import com.example.model.StorageVolumeInfo
import com.example.model.ViewMode
import com.example.ui.theme.LocalAppDesignTokens
import com.example.ui.viewmodel.ActiveDialog
import java.io.File
import kotlin.math.roundToInt

@Composable
fun ExplorerDialogsHost(
    dialog: ActiveDialog,
    volumes: List<StorageVolumeInfo>,
    folderCustomizations: List<FolderCustomization>,
    categories: List<FolderCategory>,
    currentSortField: SortField,
    currentSortOrder: SortOrder,
    onDismiss: () -> Unit,
    onCreateFolder: (String) -> Unit,
    onCreateFile: (String) -> Unit,
    onRename: (FileItem, String) -> Unit,
    onRenameFavorite: (String, String, String) -> Unit,
    onAddFavorite: (String, String?) -> Unit,
    onConfirmDelete: (List<FileItem>) -> Unit,
    onSelectSort: (SortField, SortOrder) -> Unit,
    onResolveConflict: (ConflictResolution) -> Unit,
    onSaveFolderCustomization: (
        sourceId: String,
        folderPath: String,
        customLabel: String?,
        colorArgb: Long?,
        iconKey: String?,
        iconShape: FolderIconShape?,
        categoryId: Long?,
        preferredViewMode: ViewMode?,
        isFavorite: Boolean,
    ) -> Unit,
    onRelinkFolder: (Long, String) -> Unit,
    onDeleteFolderCustomization: (Long) -> Unit,
    onOpenRelinkDialog: (FolderCustomization) -> Unit,
    onCreateCategory: (String, Long) -> Unit,
    onUpdateCategory: (FolderCategory) -> Unit,
    onDeleteCategory: (Long) -> Unit,
    onResetAllCustomizations: (Boolean) -> Unit,
) {
    val tokens = LocalAppDesignTokens.current
    val dialogShape = RoundedCornerShape((tokens.cornerRadius.value * 1.2f).dp)
    val dialogContainer = when (tokens.dialogStyle) {
        DialogStyleOption.MINIMAL -> tokens.surface
        DialogStyleOption.BORDERED -> tokens.surfaceElevated
        DialogStyleOption.GLASS -> tokens.surfaceElevated.copy(alpha = 0.90f)
    }

    when (dialog) {
        is ActiveDialog.NewFolder -> {
            NameInputDialog(
                title = stringResource(R.string.dialog_new_folder_title),
                initialValue = "",
                confirmLabel = stringResource(R.string.action_confirm),
                shape = dialogShape,
                containerColor = dialogContainer,
                onDismiss = onDismiss,
                onConfirm = onCreateFolder,
            )
        }
        is ActiveDialog.NewFile -> {
            NameInputDialog(
                title = stringResource(R.string.dialog_new_file_title),
                initialValue = "nuovo_file.txt",
                confirmLabel = stringResource(R.string.action_confirm),
                shape = dialogShape,
                containerColor = dialogContainer,
                onDismiss = onDismiss,
                onConfirm = onCreateFile,
            )
        }
        is ActiveDialog.Rename -> {
            NameInputDialog(
                title = stringResource(R.string.dialog_rename_title),
                initialValue = dialog.item.name,
                confirmLabel = stringResource(R.string.action_rename),
                shape = dialogShape,
                containerColor = dialogContainer,
                onDismiss = onDismiss,
                onConfirm = { onRename(dialog.item, it) },
            )
        }
        is ActiveDialog.RenameFavorite -> {
            NameInputDialog(
                title = "Modifica nome visualizzato",
                initialValue = dialog.currentLabel,
                confirmLabel = stringResource(R.string.action_confirm),
                shape = dialogShape,
                containerColor = dialogContainer,
                onDismiss = onDismiss,
                onConfirm = { onRenameFavorite(dialog.sourceId, dialog.folderPath, it) },
            )
        }
        is ActiveDialog.AddFavoritePicker -> {
            AddFavoriteDialog(
                defaultPath = dialog.defaultPath,
                volumes = volumes,
                shape = dialogShape,
                containerColor = dialogContainer,
                onDismiss = onDismiss,
                onConfirm = { path, label ->
                    onAddFavorite(path, label)
                    onDismiss()
                },
            )
        }
        is ActiveDialog.CustomizeFolder -> {
            val targetPath = dialog.folderPath.trimEnd('/').ifEmpty { "/" }
            val existing = folderCustomizations.firstOrNull {
                it.sourceId == dialog.sourceId &&
                    it.folderPath.trimEnd('/').ifEmpty { "/" } == targetPath
            }
            CustomizeFolderDialog(
                sourceId = dialog.sourceId,
                folderPath = dialog.folderPath,
                defaultName = dialog.defaultName,
                existing = existing,
                categories = categories,
                shape = dialogShape,
                containerColor = dialogContainer,
                onCreateCategory = onCreateCategory,
                onDismiss = onDismiss,
                onSave = { label, color, iconKey, iconShape, catId, viewMode, fav ->
                    onSaveFolderCustomization(
                        dialog.sourceId,
                        dialog.folderPath,
                        label,
                        color,
                        iconKey,
                        iconShape,
                        catId,
                        viewMode,
                        fav,
                    )
                },
            )
        }
        is ActiveDialog.ManageCategories -> {
            ManageCategoriesAndFoldersDialog(
                categories = categories,
                folderCustomizations = folderCustomizations,
                shape = dialogShape,
                containerColor = dialogContainer,
                onCreateCategory = onCreateCategory,
                onUpdateCategory = onUpdateCategory,
                onDeleteCategory = onDeleteCategory,
                onRelinkFolder = onOpenRelinkDialog,
                onDeleteFolderCustomization = onDeleteFolderCustomization,
                onDismiss = onDismiss,
            )
        }
        is ActiveDialog.RelinkFolder -> {
            RelinkFolderDialog(
                customization = dialog.customization,
                volumes = volumes,
                shape = dialogShape,
                containerColor = dialogContainer,
                onDismiss = onDismiss,
                onConfirm = { newPath -> onRelinkFolder(dialog.customization.id, newPath) },
            )
        }
        is ActiveDialog.ResetAllConfirm -> {
            ResetAllConfirmDialog(
                shape = dialogShape,
                containerColor = dialogContainer,
                onDismiss = onDismiss,
                onConfirm = onResetAllCustomizations,
            )
        }
        is ActiveDialog.DeleteConfirm -> {
            val message = if (dialog.items.size == 1) {
                stringResource(R.string.dialog_delete_single, dialog.items.first().name)
            } else {
                stringResource(R.string.dialog_delete_multiple, dialog.items.size)
            }
            AlertDialog(
                onDismissRequest = onDismiss,
                shape = dialogShape,
                containerColor = dialogContainer,
                title = { Text(stringResource(R.string.dialog_delete_title), color = tokens.textPrimary) },
                text = { Text(message, color = tokens.textSecondary) },
                confirmButton = {
                    Button(
                        onClick = { onConfirmDelete(dialog.items) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.error,
                            contentColor = tokens.onButton,
                        ),
                        modifier = Modifier.testTag("confirm_delete_button"),
                    ) {
                        Text(stringResource(R.string.action_delete))
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.action_cancel), color = tokens.textSecondary)
                    }
                },
            )
        }
        is ActiveDialog.Info -> {
            ItemInfoDialog(
                item = dialog.item,
                shape = dialogShape,
                containerColor = dialogContainer,
                onDismiss = onDismiss,
            )
        }
        is ActiveDialog.SortPicker -> {
            SortDialog(
                currentField = currentSortField,
                currentOrder = currentSortOrder,
                shape = dialogShape,
                containerColor = dialogContainer,
                onDismiss = onDismiss,
                onApply = onSelectSort,
            )
        }
        is ActiveDialog.ConflictPrompt -> {
            ConflictDialog(
                conflictingNames = dialog.conflictingNames,
                shape = dialogShape,
                containerColor = dialogContainer,
                onDismiss = onDismiss,
                onResolve = onResolveConflict,
            )
        }
    }
}

@Composable
private fun NameInputDialog(
    title: String,
    initialValue: String,
    confirmLabel: String,
    shape: RoundedCornerShape,
    containerColor: Color,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val tokens = LocalAppDesignTokens.current
    var text by remember(initialValue) { mutableStateOf(initialValue) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = shape,
        containerColor = containerColor,
        title = { Text(title, color = tokens.textPrimary) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                label = { Text(stringResource(R.string.dialog_name_label)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("name_input_field"),
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(text) },
                enabled = text.isNotBlank(),
                modifier = Modifier.testTag("dialog_confirm_button"),
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = tokens.textSecondary)
            }
        },
    )
}

@Composable
private fun AddFavoriteDialog(
    defaultPath: String,
    volumes: List<StorageVolumeInfo>,
    shape: RoundedCornerShape,
    containerColor: Color,
    onDismiss: () -> Unit,
    onConfirm: (String, String?) -> Unit,
) {
    val tokens = LocalAppDesignTokens.current
    var pathInput by remember { mutableStateOf(defaultPath) }
    var labelInput by remember {
        mutableStateOf(File(defaultPath).name.ifBlank { defaultPath })
    }

    val quickSuggestions = buildList {
        volumes.forEach { vol ->
            add(vol.label to vol.rootPath)
            val downloads = File(vol.rootPath, "Download")
            if (downloads.exists()) add("Download" to downloads.absolutePath)
            val documents = File(vol.rootPath, "Documents")
            if (documents.exists()) add("Documents" to documents.absolutePath)
        }
    }.distinctBy { it.second }.take(5)

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = shape,
        containerColor = containerColor,
        title = { Text("Aggiungi cartella ai preferiti", color = tokens.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (quickSuggestions.isNotEmpty()) {
                    Text(
                        text = "Accesso rapido",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.primary,
                    )
                    quickSuggestions.forEach { (label, path) ->
                        OutlinedButton(
                            onClick = {
                                pathInput = path
                                labelInput = label
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("$label ($path)", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                OutlinedTextField(
                    value = pathInput,
                    onValueChange = { pathInput = it },
                    singleLine = true,
                    label = { Text("Percorso cartella") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = labelInput,
                    onValueChange = { labelInput = it },
                    singleLine = true,
                    label = { Text("Nome visualizzato (solo app)") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(pathInput.trim(), labelInput.trim().ifBlank { null }) },
                enabled = pathInput.isNotBlank(),
            ) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = tokens.textSecondary)
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomizeFolderDialog(
    sourceId: String,
    folderPath: String,
    defaultName: String,
    existing: FolderCustomization?,
    categories: List<FolderCategory>,
    shape: RoundedCornerShape,
    containerColor: Color,
    onCreateCategory: (String, Long) -> Unit,
    onDismiss: () -> Unit,
    onSave: (
        customLabel: String?,
        colorArgb: Long?,
        iconKey: String?,
        iconShape: FolderIconShape?,
        categoryId: Long?,
        preferredViewMode: ViewMode?,
        isFavorite: Boolean,
    ) -> Unit,
) {
    val tokens = LocalAppDesignTokens.current
    var customLabel by remember(sourceId, folderPath, existing) { mutableStateOf(existing?.customLabel ?: "") }
    var colorArgb by remember(sourceId, folderPath, existing) { mutableStateOf(existing?.colorArgb) }
    var iconKey by remember(sourceId, folderPath, existing) { mutableStateOf(existing?.iconKey) }
    var iconShape by remember(sourceId, folderPath, existing) { mutableStateOf(existing?.iconShape) }
    var categoryId by remember(sourceId, folderPath, existing) { mutableStateOf(existing?.categoryId) }
    var preferredViewMode by remember(sourceId, folderPath, existing) { mutableStateOf(existing?.preferredViewMode) }
    var isFavorite by remember(sourceId, folderPath, existing) { mutableStateOf(existing?.isFavorite ?: false) }

    var showHexPicker by remember { mutableStateOf(false) }
    var showNewCatInline by remember { mutableStateOf(false) }
    var newCatName by remember { mutableStateOf("") }
    var newCatColor by remember { mutableStateOf(ThemePresets.QuickPaletteSwatches.first()) }

    val selectedCategory = categories.firstOrNull { it.id == categoryId }
    val previewColorArgb = colorArgb ?: selectedCategory?.colorArgb
    val previewShape = iconShape ?: tokens.folderIconShape
    val previewTitle = customLabel.trim().ifBlank { defaultName }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = shape,
        containerColor = containerColor,
        title = {
            Column {
                Text("Personalizza cartella", color = tokens.textPrimary)
                Text(
                    text = "$defaultName • Solo stile locale (${if (sourceId == FolderCustomization.SOURCE_LOCAL) "Locale" else sourceId})",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(tokens.cornerRadius),
                    color = tokens.surface,
                    border = BorderStroke(1.dp, previewColorArgb?.let { Color(it).copy(alpha = 0.55f) } ?: tokens.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("customize_folder_live_preview"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        FileTypeBadge(
                            category = FileCategory.FOLDER,
                            containerSize = 48.dp,
                            iconSize = 26.dp,
                            customColorArgb = previewColorArgb,
                            customIconKey = iconKey,
                            customIconShape = iconShape,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = previewTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = tokens.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = listOfNotNull(
                                    "Forma: ${previewShape.label}",
                                    selectedCategory?.name,
                                ).joinToString(" • "),
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = customLabel,
                    onValueChange = { customLabel = it },
                    singleLine = true,
                    label = { Text("Etichetta visualizzata (non rinomina su disco)") },
                    placeholder = { Text(defaultName) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("folder_custom_label_input"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Aggiungi ai preferiti Home", color = tokens.textPrimary)
                    Switch(checked = isFavorite, onCheckedChange = { isFavorite = it })
                }

                HorizontalDivider(color = tokens.border.copy(alpha = 0.5f))

                // Folder Color
                Text("Colore cartella", style = MaterialTheme.typography.labelLarge, color = tokens.primary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        onClick = { colorArgb = null },
                        shape = RoundedCornerShape(50),
                        color = if (colorArgb == null) tokens.selection else tokens.surface,
                        border = BorderStroke(1.dp, if (colorArgb == null) tokens.primary else tokens.border),
                    ) {
                        Text(
                            text = "Predefinito",
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.textPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                    ThemePresets.QuickPaletteSwatches.forEach { swatch ->
                        val selected = colorArgb == swatch
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(swatch))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) tokens.textPrimary else tokens.border,
                                    shape = CircleShape,
                                )
                                .clickable { colorArgb = swatch }
                                .testTag("folder_color_swatch_$swatch"),
                        )
                    }
                    OutlinedButton(onClick = { showHexPicker = true }) {
                        Text("HEX/RGB")
                    }
                }

                // Folder Icon
                Text("Icona cartella", style = MaterialTheme.typography.labelLarge, color = tokens.primary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FolderIconChoice.entries.forEach { choice ->
                        val selected = (iconKey ?: FolderIconChoice.FOLDER.key) == choice.key
                        Surface(
                            onClick = {
                                iconKey = if (choice == FolderIconChoice.FOLDER) null else choice.key
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) tokens.selection else tokens.surface,
                            border = BorderStroke(1.dp, if (selected) tokens.primary else tokens.border),
                            modifier = Modifier.testTag("folder_icon_${choice.key}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = folderIconVector(choice),
                                    contentDescription = choice.label,
                                    tint = if (colorArgb != null) Color(colorArgb!!) else tokens.folder,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = choice.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.textPrimary,
                                )
                            }
                        }
                    }
                }

                // Icon Shape
                Text("Forma icona", style = MaterialTheme.typography.labelLarge, color = tokens.primary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DialogPill(
                        label = "Tema globale",
                        selected = iconShape == null,
                        onClick = { iconShape = null },
                    )
                    FolderIconShape.entries.forEach { shp ->
                        DialogPill(
                            label = shp.label,
                            selected = iconShape == shp,
                            onClick = { iconShape = shp },
                            modifier = Modifier.testTag("folder_shape_${shp.name}"),
                        )
                    }
                }

                // Category
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Categoria", style = MaterialTheme.typography.labelLarge, color = tokens.primary)
                    TextButton(onClick = { showNewCatInline = !showNewCatInline }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Nuova categoria")
                    }
                }
                if (showNewCatInline) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = newCatName,
                            onValueChange = { newCatName = it },
                            singleLine = true,
                            label = { Text("Nome categoria") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ThemePresets.QuickPaletteSwatches.take(6).forEach { swatch ->
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color(swatch))
                                        .border(
                                            if (newCatColor == swatch) 2.dp else 1.dp,
                                            if (newCatColor == swatch) tokens.textPrimary else tokens.border,
                                            CircleShape,
                                        )
                                        .clickable { newCatColor = swatch },
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Button(
                                enabled = newCatName.isNotBlank(),
                                onClick = {
                                    onCreateCategory(newCatName, newCatColor)
                                    newCatName = ""
                                    showNewCatInline = false
                                },
                            ) {
                                Text("Crea")
                            }
                        }
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DialogPill(
                        label = "Nessuna",
                        selected = categoryId == null,
                        onClick = { categoryId = null },
                    )
                    categories.forEach { cat ->
                        DialogPill(
                            label = cat.name,
                            selected = categoryId == cat.id,
                            dotColor = Color(cat.colorArgb),
                            onClick = { categoryId = cat.id },
                        )
                    }
                }

                // Per-folder View Preference
                Text("Visualizzazione preferita cartella", style = MaterialTheme.typography.labelLarge, color = tokens.primary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DialogPill(
                        label = "Predefinita",
                        selected = preferredViewMode == null,
                        onClick = { preferredViewMode = null },
                    )
                    ViewMode.entries.forEach { mode ->
                        DialogPill(
                            label = mode.label,
                            selected = preferredViewMode == mode,
                            onClick = { preferredViewMode = mode },
                        )
                    }
                }

                TextButton(
                    onClick = {
                        customLabel = ""
                        colorArgb = null
                        iconKey = null
                        iconShape = null
                        categoryId = null
                        preferredViewMode = null
                    },
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ripristina stile predefinito per questa cartella")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        customLabel.trim().ifBlank { null },
                        colorArgb,
                        iconKey,
                        iconShape,
                        categoryId,
                        preferredViewMode,
                        isFavorite,
                    )
                },
                modifier = Modifier.testTag("save_folder_customization_button"),
            ) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = tokens.textSecondary)
            }
        },
    )

    if (showHexPicker) {
        SimpleHexColorDialog(
            title = "Colore cartella",
            initialArgb = colorArgb ?: tokens.folder.toArgb().toLong(),
            onDismiss = { showHexPicker = false },
            onApply = { argb ->
                colorArgb = argb
                showHexPicker = false
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ManageCategoriesAndFoldersDialog(
    categories: List<FolderCategory>,
    folderCustomizations: List<FolderCustomization>,
    shape: RoundedCornerShape,
    containerColor: Color,
    onCreateCategory: (String, Long) -> Unit,
    onUpdateCategory: (FolderCategory) -> Unit,
    onDeleteCategory: (Long) -> Unit,
    onRelinkFolder: (FolderCustomization) -> Unit,
    onDeleteFolderCustomization: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val tokens = LocalAppDesignTokens.current
    var newName by remember { mutableStateOf("") }
    var newColor by remember { mutableStateOf(ThemePresets.QuickPaletteSwatches.first()) }
    var editingCategory by remember { mutableStateOf<FolderCategory?>(null) }

    val missingFolders = remember(folderCustomizations) {
        folderCustomizations.filter {
            it.sourceId == FolderCustomization.SOURCE_LOCAL && !File(it.folderPath).exists()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = shape,
        containerColor = containerColor,
        title = { Text("Categorie e stili cartelle", color = tokens.textPrimary) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Nuova categoria", style = MaterialTheme.typography.labelLarge, color = tokens.primary)
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    singleLine = true,
                    label = { Text("Nome categoria (es. Lavoro, Debian, Foto)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_category_name_input"),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemePresets.QuickPaletteSwatches.take(8).forEach { swatch ->
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color(swatch))
                                .border(
                                    if (newColor == swatch) 2.dp else 1.dp,
                                    if (newColor == swatch) tokens.textPrimary else tokens.border,
                                    CircleShape,
                                )
                                .clickable { newColor = swatch },
                        )
                    }
                }
                Button(
                    enabled = newName.isNotBlank(),
                    onClick = {
                        onCreateCategory(newName, newColor)
                        newName = ""
                    },
                    modifier = Modifier.testTag("create_category_button"),
                ) {
                    Text("Aggiungi categoria")
                }

                HorizontalDivider(color = tokens.border.copy(alpha = 0.6f))
                Text(
                    text = "Categorie esistenti (${categories.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = tokens.primary,
                )
                if (categories.isEmpty()) {
                    Text("Nessuna categoria creata.", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                } else {
                    categories.forEach { cat ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(Color(cat.colorArgb)),
                            )
                            Text(
                                text = cat.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.textPrimary,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { editingCategory = cat },
                            )
                            IconButton(onClick = { onDeleteCategory(cat.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Elimina ${cat.name}", tint = tokens.error)
                            }
                        }
                    }
                }

                if (missingFolders.isNotEmpty()) {
                    HorizontalDivider(color = tokens.border.copy(alpha = 0.6f))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = tokens.error, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Percorsi non più disponibili (${missingFolders.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = tokens.error,
                        )
                    }
                    Text(
                        text = "Le personalizzazioni restano salvate finché non le ricolleghi o rimuovi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textSecondary,
                    )
                    missingFolders.forEach { item ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = tokens.surface,
                            border = BorderStroke(1.dp, tokens.error.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = item.customLabel ?: File(item.folderPath).name.ifBlank { item.folderPath },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = tokens.textPrimary,
                                )
                                Text(
                                    text = item.folderPath,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.textSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(onClick = { onRelinkFolder(item) }) {
                                        Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Correggi percorso")
                                    }
                                    TextButton(onClick = { onDeleteFolderCustomization(item.id) }) {
                                        Text("Rimuovi", color = tokens.error)
                                    }
                                }
                            }
                        }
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

    editingCategory?.let { cat ->
        var editName by remember(cat) { mutableStateOf(cat.name) }
        var editColor by remember(cat) { mutableStateOf(cat.colorArgb) }
        AlertDialog(
            onDismissRequest = { editingCategory = null },
            shape = shape,
            containerColor = containerColor,
            title = { Text("Modifica categoria", color = tokens.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        singleLine = true,
                        label = { Text("Nome") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemePresets.QuickPaletteSwatches.forEach { swatch ->
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(swatch))
                                    .border(
                                        if (editColor == swatch) 2.dp else 1.dp,
                                        if (editColor == swatch) tokens.textPrimary else tokens.border,
                                        CircleShape,
                                    )
                                    .clickable { editColor = swatch },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = editName.isNotBlank(),
                    onClick = {
                        onUpdateCategory(cat.copy(name = editName, colorArgb = editColor))
                        editingCategory = null
                    },
                ) {
                    Text(stringResource(R.string.action_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { editingCategory = null }) {
                    Text(stringResource(R.string.action_cancel), color = tokens.textSecondary)
                }
            },
        )
    }
}

@Composable
private fun RelinkFolderDialog(
    customization: FolderCustomization,
    volumes: List<StorageVolumeInfo>,
    shape: RoundedCornerShape,
    containerColor: Color,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val tokens = LocalAppDesignTokens.current
    var newPath by remember(customization) { mutableStateOf(customization.folderPath) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = shape,
        containerColor = containerColor,
        title = { Text("Correggi percorso cartella", color = tokens.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Percorso salvato: ${customization.folderPath}",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.textSecondary,
                )
                volumes.take(3).forEach { vol ->
                    OutlinedButton(
                        onClick = { newPath = vol.rootPath },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("${vol.label}: ${vol.rootPath}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                OutlinedTextField(
                    value = newPath,
                    onValueChange = { newPath = it },
                    singleLine = true,
                    label = { Text("Nuovo percorso") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                enabled = newPath.isNotBlank(),
                onClick = { onConfirm(newPath) },
            ) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = tokens.textSecondary)
            }
        },
    )
}

@Composable
private fun ResetAllConfirmDialog(
    shape: RoundedCornerShape,
    containerColor: Color,
    onDismiss: () -> Unit,
    onConfirm: (Boolean) -> Unit,
) {
    val tokens = LocalAppDesignTokens.current
    var includeFavorites by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = shape,
        containerColor = containerColor,
        title = { Text("Ripristina tutte le personalizzazioni", color = tokens.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Verranno ripristinati tema, colori, stile di pulsanti, menu, finestre e cartelle ai valori predefiniti.",
                    color = tokens.textSecondary,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { includeFavorites = !includeFavorites }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = includeFavorites,
                        onCheckedChange = { includeFavorites = it },
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Rimuovi anche cartelle preferite, stili individuali e categorie",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.textPrimary,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(includeFavorites) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = tokens.error,
                    contentColor = tokens.onButton,
                ),
                modifier = Modifier.testTag("confirm_reset_all_button"),
            ) {
                Text("Ripristina")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = tokens.textSecondary)
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SimpleHexColorDialog(
    title: String,
    initialArgb: Long,
    onDismiss: () -> Unit,
    onApply: (Long) -> Unit,
) {
    val tokens = LocalAppDesignTokens.current
    val initialColor = Color(initialArgb)
    var r by remember { mutableFloatStateOf(initialColor.red * 255f) }
    var g by remember { mutableFloatStateOf(initialColor.green * 255f) }
    var b by remember { mutableFloatStateOf(initialColor.blue * 255f) }
    var hexInput by remember { mutableStateOf(ThemePresets.formatHex(initialArgb)) }

    val previewColor = Color(
        red = (r / 255f).coerceIn(0f, 1f),
        green = (g / 255f).coerceIn(0f, 1f),
        blue = (b / 255f).coerceIn(0f, 1f),
    )

    fun syncHex() {
        hexInput = ThemePresets.formatHex(previewColor.toArgb().toLong() and 0xFFFFFFFFL)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = tokens.surfaceElevated,
        title = { Text(title, color = tokens.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(previewColor)
                            .border(1.5.dp, tokens.border, CircleShape),
                    )
                    OutlinedTextField(
                        value = hexInput,
                        onValueChange = { raw ->
                            hexInput = raw
                            ThemePresets.parseHex(raw)?.let { parsed ->
                                val c = Color(parsed)
                                r = c.red * 255f
                                g = c.green * 255f
                                b = c.blue * 255f
                            }
                        },
                        singleLine = true,
                        label = { Text("HEX (#RRGGBB)") },
                        modifier = Modifier.weight(1f),
                    )
                }
                Slider(
                    value = r,
                    onValueChange = { r = it; syncHex() },
                    valueRange = 0f..255f,
                    colors = SliderDefaults.colors(thumbColor = Color(0xFFEF4444), activeTrackColor = Color(0xFFEF4444)),
                )
                Slider(
                    value = g,
                    onValueChange = { g = it; syncHex() },
                    valueRange = 0f..255f,
                    colors = SliderDefaults.colors(thumbColor = Color(0xFF10B981), activeTrackColor = Color(0xFF10B981)),
                )
                Slider(
                    value = b,
                    onValueChange = { b = it; syncHex() },
                    valueRange = 0f..255f,
                    colors = SliderDefaults.colors(thumbColor = Color(0xFF3B82F6), activeTrackColor = Color(0xFF3B82F6)),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val argb = 0xFF000000L or (previewColor.toArgb().toLong() and 0xFFFFFFL)
                    onApply(argb)
                },
            ) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = tokens.textSecondary)
            }
        },
    )
}

@Composable
private fun DialogPill(
    label: String,
    selected: Boolean,
    dotColor: Color? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAppDesignTokens.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) tokens.selection else tokens.surface,
        border = BorderStroke(1.dp, if (selected) tokens.primary else tokens.border),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(dotColor),
                )
            } else if (selected) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = tokens.primary, modifier = Modifier.size(14.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) tokens.primary else tokens.textPrimary,
            )
        }
    }
}

@Composable
private fun ItemInfoDialog(
    item: FileItem,
    shape: RoundedCornerShape,
    containerColor: Color,
    onDismiss: () -> Unit,
) {
    val tokens = LocalAppDesignTokens.current
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = shape,
        containerColor = containerColor,
        title = { Text(item.name, color = tokens.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoRow("Tipo", if (item.isDirectory) "Cartella" else item.mimeType)
                InfoRow(
                    "Dimensione",
                    if (item.isDirectory) {
                        item.childCount?.let { "$it elementi diretti" } ?: "Cartella"
                    } else {
                        "${LocalFileRepository.formatBytes(item.sizeBytes)} (${item.sizeBytes} byte)"
                    },
                )
                InfoRow("Ultima modifica", LocalFileRepository.formatDate(item.lastModifiedMillis))
                InfoRow(
                    "Permessi",
                    "${if (item.canRead) "Lettura" else "Non leggibile"} • ${if (item.canWrite) "Scrittura" else "Sola lettura"}",
                )
                InfoRow("Percorso", item.path)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_close))
            }
        },
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    val tokens = LocalAppDesignTokens.current
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = tokens.primary,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = tokens.textPrimary,
        )
    }
}

@Composable
private fun SortDialog(
    currentField: SortField,
    currentOrder: SortOrder,
    shape: RoundedCornerShape,
    containerColor: Color,
    onDismiss: () -> Unit,
    onApply: (SortField, SortOrder) -> Unit,
) {
    val tokens = LocalAppDesignTokens.current
    var selectedField by remember { mutableStateOf(currentField) }
    var selectedOrder by remember { mutableStateOf(currentOrder) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = shape,
        containerColor = containerColor,
        title = { Text(stringResource(R.string.action_sort), color = tokens.textPrimary) },
        text = {
            Column {
                SortField.entries.forEach { field ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedField = field }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selectedField == field, onClick = { selectedField = field })
                        Text(field.label, style = MaterialTheme.typography.bodyLarge, color = tokens.textPrimary)
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = tokens.border)
                SortOrder.entries.forEach { order ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedOrder = order }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selectedOrder == order, onClick = { selectedOrder = order })
                        Text(order.label, style = MaterialTheme.typography.bodyLarge, color = tokens.textPrimary)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onApply(selectedField, selectedOrder) }) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = tokens.textSecondary)
            }
        },
    )
}

@Composable
private fun ConflictDialog(
    conflictingNames: List<String>,
    shape: RoundedCornerShape,
    containerColor: Color,
    onDismiss: () -> Unit,
    onResolve: (ConflictResolution) -> Unit,
) {
    val tokens = LocalAppDesignTokens.current
    val summaryName = if (conflictingNames.size == 1) {
        conflictingNames.first()
    } else {
        "${conflictingNames.first()} (+${conflictingNames.size - 1} altri)"
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = shape,
        containerColor = containerColor,
        title = { Text(stringResource(R.string.dialog_conflict_title), color = tokens.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.dialog_conflict_message, summaryName), color = tokens.textSecondary)
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = { onResolve(ConflictResolution.AUTO_RENAME) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.conflict_auto_rename))
                }
                OutlinedButton(
                    onClick = { onResolve(ConflictResolution.OVERWRITE) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.conflict_overwrite))
                }
                OutlinedButton(
                    onClick = { onResolve(ConflictResolution.SKIP) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.conflict_skip))
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = tokens.textSecondary)
            }
        },
    )
}
