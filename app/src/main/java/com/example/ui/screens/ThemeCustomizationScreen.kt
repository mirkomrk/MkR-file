package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ThemePresets
import com.example.model.AppSettings
import com.example.model.ButtonFillStyle
import com.example.model.ButtonIconStyle
import com.example.model.ButtonShapeOption
import com.example.model.ButtonSizeOption
import com.example.model.ButtonStyleConfig
import com.example.model.CustomThemeProfile
import com.example.model.DialogStyleOption
import com.example.model.FileCategory
import com.example.model.FolderIconShape
import com.example.model.FolderStyleOption
import com.example.model.IconSizeOption
import com.example.model.MenuStyleOption
import com.example.model.ThemeColorRole
import com.example.model.ThemeMode
import com.example.model.ThemePreset
import com.example.model.UiDensity
import com.example.ui.components.CircularCommandButton
import com.example.ui.components.FileTypeBadge
import com.example.ui.theme.LocalAppDesignTokens
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemeCustomizationScreen(
    settings: AppSettings,
    customThemes: List<CustomThemeProfile>,
    onBack: () -> Unit,
    onSelectPreset: (ThemePreset) -> Unit,
    onSelectMode: (ThemeMode) -> Unit,
    onUpdateColor: (ThemeColorRole, Long) -> Unit,
    onIntensityChange: (Float) -> Unit,
    onSurfaceAlphaChange: (Float) -> Unit,
    onGradientEnabledChange: (Boolean) -> Unit,
    onCornerRadiusChange: (Int) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onIconSizeChange: (IconSizeOption) -> Unit,
    onDensityChange: (UiDensity) -> Unit,
    onItemSpacingChange: (Int) -> Unit,
    onMenuStyleChange: (MenuStyleOption) -> Unit,
    onDialogStyleChange: (DialogStyleOption) -> Unit,
    onFolderStyleChange: (FolderStyleOption) -> Unit,
    onFolderIconShapeChange: (FolderIconShape) -> Unit,
    onButtonStyleChange: (ButtonStyleConfig) -> Unit,
    onSaveCustomProfile: (String) -> Unit,
    onApplyCustomProfile: (CustomThemeProfile) -> Unit,
    onDeleteCustomProfile: (String) -> Unit,
    onManageCategories: () -> Unit,
    onResetThemeToDefault: () -> Unit,
    onResetColorsOnly: () -> Unit,
    onResetFolderStyles: (Boolean) -> Unit,
    onResetMenuAndDialogStyles: () -> Unit,
    onRequestResetAll: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAppDesignTokens.current
    val config = settings.themeConfig
    var editingRole by remember { mutableStateOf<ThemeColorRole?>(null) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showFolderResetChoice by remember { mutableStateOf(false) }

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
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Personalizzazione e tema",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = tokens.textPrimary,
                )
                Text(
                    text = "${config.preset.label} • Salvataggio automatico locale",
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.textSecondary,
                )
            }
            CircularCommandButton(
                icon = Icons.Rounded.RestartAlt,
                contentDescription = "Ripristina tema predefinito",
                onClick = onResetThemeToDefault,
                sizeOverride = 48.dp,
                modifier = Modifier.testTag("reset_theme_button"),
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
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                LiveThemePreviewCard()

                StudioSection(title = "Preset") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ThemePreset.entries.forEach { preset ->
                            ChoicePill(
                                label = preset.label,
                                selected = config.preset == preset,
                                onClick = { onSelectPreset(preset) },
                                modifier = Modifier.testTag("preset_${preset.name}"),
                            )
                        }
                    }
                }

                StudioSection(title = "Modalità aspetto") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            ChoicePill(
                                label = mode.label,
                                selected = config.themeMode == mode,
                                onClick = { onSelectMode(mode) },
                            )
                        }
                    }
                }

                StudioSection(title = "Temi personalizzati salvati") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = { showSaveDialog = true },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("save_custom_theme_button"),
                        ) {
                            Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Salva tema attuale")
                        }
                    }
                    if (customThemes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            customThemes.forEach { profile ->
                                val isActive = config.activeCustomThemeId == profile.id
                                Surface(
                                    shape = RoundedCornerShape(tokens.cornerRadius),
                                    color = if (isActive) tokens.selection else tokens.surfaceElevated,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isActive) tokens.primary else tokens.border,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onApplyCustomProfile(profile) },
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(Color(profile.colors.primary))
                                                .border(1.dp, tokens.border, CircleShape),
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = profile.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = tokens.textPrimary,
                                            modifier = Modifier.weight(1f),
                                        )
                                        IconButton(onClick = { onDeleteCustomProfile(profile.id) }) {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                contentDescription = "Elimina tema",
                                                tint = tokens.error,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                StudioSection(title = "Colori (Palette e HEX/RGB)") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeColorRole.entries.forEach { role ->
                            val argb = config.customColors.getByRole(role)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { editingRole = role }
                                    .padding(vertical = 8.dp, horizontal = 6.dp)
                                    .testTag("color_role_${role.name}"),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(Color(argb))
                                        .border(1.2.dp, tokens.border, CircleShape),
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = role.label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = tokens.textPrimary,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = ThemePresets.formatHex(argb),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.textSecondary,
                                )
                            }
                        }
                    }
                }

                StudioSection(title = "Aspetto, gradienti e tipografia") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Gradienti componenti", style = MaterialTheme.typography.bodyLarge, color = tokens.textPrimary)
                            Text("Sfumature sui pulsanti principali e cartelle", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                        }
                        Switch(
                            checked = config.gradientEnabled,
                            onCheckedChange = onGradientEnabledChange,
                            modifier = Modifier.testTag("gradient_toggle"),
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LabeledSlider(
                        label = "Intensità colori",
                        valueText = "${(config.colorIntensity * 100).roundToInt()}%",
                        value = config.colorIntensity,
                        valueRange = 0.5f..1.3f,
                        onValueChange = onIntensityChange,
                    )
                    LabeledSlider(
                        label = "Trasparenza superfici",
                        valueText = "${(config.surfaceAlpha * 100).roundToInt()}%",
                        value = config.surfaceAlpha,
                        valueRange = 0.55f..1.0f,
                        onValueChange = onSurfaceAlphaChange,
                    )
                    LabeledSlider(
                        label = "Arrotondamento angoli",
                        valueText = "${config.cornerRadiusDp} dp",
                        value = config.cornerRadiusDp.toFloat(),
                        valueRange = 6f..28f,
                        onValueChange = { onCornerRadiusChange(it.roundToInt()) },
                    )
                    LabeledSlider(
                        label = "Dimensione caratteri",
                        valueText = "${(config.fontScale * 100).roundToInt()}%",
                        value = config.fontScale,
                        valueRange = 0.85f..1.25f,
                        onValueChange = onFontScaleChange,
                    )
                    LabeledSlider(
                        label = "Spaziatura tra elementi",
                        valueText = "${config.itemSpacingDp} dp",
                        value = config.itemSpacingDp.toFloat(),
                        valueRange = 2f..16f,
                        onValueChange = { onItemSpacingChange(it.roundToInt()) },
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Dimensione icone", style = MaterialTheme.typography.labelLarge, color = tokens.textPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconSizeOption.entries.forEach { opt ->
                            ChoicePill(
                                label = opt.label,
                                selected = settings.iconSize == opt,
                                onClick = { onIconSizeChange(opt) },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Densità interfaccia", style = MaterialTheme.typography.labelLarge, color = tokens.textPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        UiDensity.entries.forEach { opt ->
                            ChoicePill(
                                label = opt.label,
                                selected = config.density == opt,
                                onClick = { onDensityChange(opt) },
                            )
                        }
                    }
                }

                StudioSection(title = "Stile cartelle, menu e finestre") {
                    Text("Stile delle cartelle", style = MaterialTheme.typography.labelLarge, color = tokens.textPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FolderStyleOption.entries.forEach { opt ->
                            ChoicePill(
                                label = opt.label,
                                selected = config.folderStyle == opt,
                                onClick = { onFolderStyleChange(opt) },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Forma predefinita icone cartelle", style = MaterialTheme.typography.labelLarge, color = tokens.textPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FolderIconShape.entries.forEach { opt ->
                            ChoicePill(
                                label = opt.label,
                                selected = config.folderIconShape == opt,
                                onClick = { onFolderIconShapeChange(opt) },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Stile dei menu", style = MaterialTheme.typography.labelLarge, color = tokens.textPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MenuStyleOption.entries.forEach { opt ->
                            ChoicePill(
                                label = opt.label,
                                selected = config.menuStyle == opt,
                                onClick = { onMenuStyleChange(opt) },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Stile delle finestre di dialogo", style = MaterialTheme.typography.labelLarge, color = tokens.textPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DialogStyleOption.entries.forEach { opt ->
                            ChoicePill(
                                label = opt.label,
                                selected = config.dialogStyle == opt,
                                onClick = { onDialogStyleChange(opt) },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = onManageCategories,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("studio_manage_categories_button"),
                    ) {
                        Icon(Icons.Rounded.Category, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Gestisci categorie e stili cartelle")
                    }
                }

                StudioSection(title = "Personalizzazione dei pulsanti") {
                    val btn = config.buttonStyle
                    Text("Dimensione", style = MaterialTheme.typography.labelLarge, color = tokens.textPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ButtonSizeOption.entries.forEach { opt ->
                            ChoicePill(
                                label = opt.label,
                                selected = btn.size == opt,
                                onClick = { onButtonStyleChange(btn.copy(size = opt)) },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Forma", style = MaterialTheme.typography.labelLarge, color = tokens.textPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ButtonShapeOption.entries.forEach { opt ->
                            ChoicePill(
                                label = opt.label,
                                selected = btn.shape == opt,
                                onClick = { onButtonStyleChange(btn.copy(shape = opt)) },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Sfondo e stile", style = MaterialTheme.typography.labelLarge, color = tokens.textPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ButtonFillStyle.entries.forEach { opt ->
                            ChoicePill(
                                label = opt.label,
                                selected = btn.fillStyle == opt,
                                onClick = { onButtonStyleChange(btn.copy(fillStyle = opt)) },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Stile icona", style = MaterialTheme.typography.labelLarge, color = tokens.textPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ButtonIconStyle.entries.forEach { opt ->
                            ChoicePill(
                                label = opt.label,
                                selected = btn.iconStyle == opt,
                                onClick = { onButtonStyleChange(btn.copy(iconStyle = opt)) },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    LabeledSlider(
                        label = "Spessore bordo pulsanti",
                        valueText = String.format("%.1f dp", btn.borderWidthDp),
                        value = btn.borderWidthDp,
                        valueRange = 0f..3f,
                        onValueChange = { onButtonStyleChange(btn.copy(borderWidthDp = it)) },
                    )
                }

                // Granular Resets (Section 5)
                StudioSection(title = "Ripristino") {
                    Text(
                        text = "I ripristini parziali non eliminano le cartelle preferite o le categorie.",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onResetThemeToDefault,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth().testTag("reset_default_theme_button"),
                        ) {
                            Text("Ripristina tema predefinito")
                        }
                        OutlinedButton(
                            onClick = onResetColorsOnly,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth().testTag("reset_colors_only_button"),
                        ) {
                            Text("Ripristina colori")
                        }
                        OutlinedButton(
                            onClick = { showFolderResetChoice = true },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth().testTag("reset_folder_styles_button"),
                        ) {
                            Text("Ripristina stile delle cartelle")
                        }
                        OutlinedButton(
                            onClick = onResetMenuAndDialogStyles,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth().testTag("reset_menu_styles_button"),
                        ) {
                            Text("Ripristina stile dei menu")
                        }
                        Button(
                            onClick = onRequestResetAll,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tokens.error,
                                contentColor = tokens.onButton,
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("reset_all_customizations_button"),
                        ) {
                            Text("Ripristina tutte le personalizzazioni")
                        }
                    }
                }

                // Backup Export / Import (Section 6)
                StudioSection(title = "Backup personalizzazioni") {
                    Text(
                        text = "Esporta o importa un file JSON con temi, colori, stili, preferiti e categorie. Non include i file reali presenti sul dispositivo o sul server.",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onExportBackup,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.weight(1f).testTag("export_backup_button"),
                        ) {
                            Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Esporta JSON")
                        }
                        OutlinedButton(
                            onClick = onImportBackup,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.weight(1f).testTag("import_backup_button"),
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Importa JSON")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    editingRole?.let { role ->
        HexRgbColorPickerDialog(
            role = role,
            initialArgb = config.customColors.getByRole(role),
            onDismiss = { editingRole = null },
            onApply = { argb ->
                onUpdateColor(role, argb)
                editingRole = null
            },
        )
    }

    if (showSaveDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = tokens.surfaceElevated,
            title = { Text("Salva tema personalizzato", color = tokens.textPrimary) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    label = { Text("Nome tema") },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveCustomProfile(name)
                        showSaveDialog = false
                    },
                    enabled = name.isNotBlank(),
                ) {
                    Text(stringResource(R.string.action_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text(stringResource(R.string.action_cancel), color = tokens.textSecondary)
                }
            },
        )
    }

    if (showFolderResetChoice) {
        AlertDialog(
            onDismissRequest = { showFolderResetChoice = false },
            containerColor = tokens.surfaceElevated,
            title = { Text("Ripristina stile delle cartelle", color = tokens.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Le cartelle preferite resteranno salvate in ogni caso.",
                        color = tokens.textSecondary,
                    )
                    Button(
                        onClick = {
                            onResetFolderStyles(false)
                            showFolderResetChoice = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Solo stile globale e forma")
                    }
                    OutlinedButton(
                        onClick = {
                            onResetFolderStyles(true)
                            showFolderResetChoice = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Anche colori/icone individuali cartelle")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showFolderResetChoice = false }) {
                    Text(stringResource(R.string.action_cancel), color = tokens.textSecondary)
                }
            },
        )
    }
}

@Composable
private fun LiveThemePreviewCard() {
    val tokens = LocalAppDesignTokens.current
    val shape = RoundedCornerShape(tokens.cornerRadius)
    Surface(
        shape = shape,
        color = tokens.surface,
        border = BorderStroke(1.dp, tokens.border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("theme_live_preview"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Anteprima interfaccia",
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary,
                )
                CircularCommandButton(
                    icon = Icons.Rounded.Add,
                    contentDescription = "Esempio pulsante",
                    onClick = {},
                    emphasized = true,
                )
            }
            Surface(
                shape = RoundedCornerShape(tokens.cornerRadius),
                color = tokens.selection,
                border = BorderStroke(1.dp, tokens.primary),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = tokens.verticalDensityPadding),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    FileTypeBadge(
                        category = FileCategory.FOLDER,
                        containerSize = 38.dp,
                        iconSize = 20.dp,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Documenti_Server", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
                        Text("12 elementi • Selezionato", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(tokens.cornerRadius),
                color = tokens.surfaceElevated,
                border = BorderStroke(0.8.dp, tokens.border),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = tokens.verticalDensityPadding),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Rounded.Description, contentDescription = null, tint = tokens.file)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("config.conf", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
                        Text("4.2 KB • Oggi", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioSection(
    title: String,
    content: @Composable () -> Unit,
) {
    val tokens = LocalAppDesignTokens.current
    Surface(
        shape = RoundedCornerShape(tokens.cornerRadius),
        color = tokens.surface,
        border = BorderStroke(0.8.dp, tokens.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = tokens.primary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun ChoicePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAppDesignTokens.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) tokens.selection else tokens.surfaceElevated,
        border = BorderStroke(1.dp, if (selected) tokens.primary else tokens.border),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = tokens.primary,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) tokens.primary else tokens.textPrimary,
            )
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    val tokens = LocalAppDesignTokens.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = tokens.textPrimary)
            Text(valueText, style = MaterialTheme.typography.labelMedium, color = tokens.primary)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = tokens.primary,
                activeTrackColor = tokens.primary,
                inactiveTrackColor = tokens.border,
            ),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HexRgbColorPickerDialog(
    role: ThemeColorRole,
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

    fun syncFromRgb() {
        val argb = previewColor.toArgb().toLong() and 0xFFFFFFFFL
        hexInput = ThemePresets.formatHex(argb)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = tokens.surfaceElevated,
        title = { Text(role.label, color = tokens.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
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

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ThemePresets.QuickPaletteSwatches.forEach { swatch ->
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(swatch))
                                .border(1.dp, tokens.border, CircleShape)
                                .clickable {
                                    val c = Color(swatch)
                                    r = c.red * 255f
                                    g = c.green * 255f
                                    b = c.blue * 255f
                                    hexInput = ThemePresets.formatHex(swatch)
                                },
                        )
                    }
                }

                HorizontalDivider(color = tokens.border)

                RgbSliderRow("R", r, Color(0xFFEF4444)) {
                    r = it
                    syncFromRgb()
                }
                RgbSliderRow("G", g, Color(0xFF10B981)) {
                    g = it
                    syncFromRgb()
                }
                RgbSliderRow("B", b, Color(0xFF3B82F6)) {
                    b = it
                    syncFromRgb()
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalArgb = (0xFF000000L or (previewColor.toArgb().toLong() and 0xFFFFFFL))
                    onApply(finalArgb)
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
private fun RgbSliderRow(
    channel: String,
    value: Float,
    color: Color,
    onValueChange: (Float) -> Unit,
) {
    val tokens = LocalAppDesignTokens.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "$channel ${value.roundToInt()}",
            style = MaterialTheme.typography.labelMedium,
            color = tokens.textPrimary,
            modifier = Modifier.width(52.dp),
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..255f,
            colors = SliderDefaults.colors(thumbColor = color, activeTrackColor = color),
            modifier = Modifier.weight(1f),
        )
    }
}
