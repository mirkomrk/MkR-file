package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppSettings
import com.example.model.ButtonFillStyle
import com.example.model.ButtonIconStyle
import com.example.model.ButtonShapeOption
import com.example.model.ButtonSizeOption
import com.example.model.ButtonStyleConfig
import com.example.model.ConflictPolicyPref
import com.example.model.CustomThemeProfile
import com.example.model.DialogStyleOption
import com.example.model.FavoriteItem
import com.example.model.FavoriteSource
import com.example.model.FolderIconShape
import com.example.model.FolderStyleOption
import com.example.model.IconSizeOption
import com.example.model.MenuStyleOption
import com.example.model.SidePosition
import com.example.model.SortField
import com.example.model.SortOrder
import com.example.model.ThemeColorTokens
import com.example.model.ThemeConfig
import com.example.model.ThemeMode
import com.example.model.ThemePreset
import com.example.model.UiDensity
import com.example.model.ViewMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "arkfile_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME_PRESET = stringPreferencesKey("theme_preset")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACTIVE_CUSTOM_THEME_ID = stringPreferencesKey("active_custom_theme_id")
        val COLOR_PRIMARY = longPreferencesKey("color_primary")
        val COLOR_SECONDARY = longPreferencesKey("color_secondary")
        val COLOR_ACCENT = longPreferencesKey("color_accent")
        val COLOR_BACKGROUND = longPreferencesKey("color_background")
        val COLOR_SURFACE = longPreferencesKey("color_surface")
        val COLOR_BUTTON = longPreferencesKey("color_button")
        val COLOR_ICON = longPreferencesKey("color_icon")
        val COLOR_TEXT_PRIMARY = longPreferencesKey("color_text_primary")
        val COLOR_TEXT_SECONDARY = longPreferencesKey("color_text_secondary")
        val COLOR_BORDER = longPreferencesKey("color_border")
        val COLOR_SELECTION = longPreferencesKey("color_selection")
        val COLOR_FOLDER = longPreferencesKey("color_folder")
        val COLOR_FILE = longPreferencesKey("color_file")

        val COLOR_INTENSITY = floatPreferencesKey("color_intensity")
        val SURFACE_ALPHA = floatPreferencesKey("surface_alpha")
        val GRADIENT_ENABLED = booleanPreferencesKey("gradient_enabled")
        val CORNER_RADIUS = intPreferencesKey("corner_radius")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val UI_DENSITY = stringPreferencesKey("ui_density")
        val ITEM_SPACING = intPreferencesKey("item_spacing")
        val MENU_STYLE = stringPreferencesKey("menu_style")
        val DIALOG_STYLE = stringPreferencesKey("dialog_style")
        val FOLDER_STYLE = stringPreferencesKey("folder_style")
        val FOLDER_ICON_SHAPE = stringPreferencesKey("folder_icon_shape")

        val BUTTON_SIZE = stringPreferencesKey("button_size")
        val BUTTON_SHAPE = stringPreferencesKey("button_shape")
        val BUTTON_FILL = stringPreferencesKey("button_fill")
        val BUTTON_BORDER_WIDTH = floatPreferencesKey("button_border_width")
        val BUTTON_ICON_STYLE = stringPreferencesKey("button_icon_style")

        val VIEW_MODE = stringPreferencesKey("view_mode")
        val ICON_SIZE = stringPreferencesKey("icon_size")
        val SORT_FIELD = stringPreferencesKey("sort_field")
        val SORT_ORDER = stringPreferencesKey("sort_order")
        val SHOW_HIDDEN = booleanPreferencesKey("show_hidden")
        val SHOW_FILE_DETAILS = booleanPreferencesKey("show_file_details")
        val CONFIRM_DELETE = booleanPreferencesKey("confirm_delete")
        val HOME_GRID_COLUMNS = intPreferencesKey("home_grid_columns")
        val DUAL_PANE_DEFAULT = booleanPreferencesKey("dual_pane_default")
        val DUAL_PANE_BTN_POS = stringPreferencesKey("dual_pane_btn_pos")
        val CONFLICT_POLICY = stringPreferencesKey("conflict_policy")

        val FAVORITES_LEGACY = stringSetPreferencesKey("favorite_paths")
        val FAVORITES_JSON = stringPreferencesKey("favorite_items_json")
        val LEGACY_MIGRATED_TO_ROOM = booleanPreferencesKey("legacy_favorites_migrated_room")
        val CUSTOM_THEMES_JSON = stringPreferencesKey("custom_themes_json")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        val preset = prefs[Keys.THEME_PRESET]?.let { enumOrNull<ThemePreset>(it) } ?: ThemePreset.NEON_PINK
        val mode = prefs[Keys.THEME_MODE]?.let { enumOrNull<ThemeMode>(it) }
            ?: ThemePresets.recommendedModeFor(preset)
        val defaults = ThemePresets.NeonPink
        val colors = ThemeColorTokens(
            primary = prefs[Keys.COLOR_PRIMARY] ?: defaults.primary,
            secondary = prefs[Keys.COLOR_SECONDARY] ?: defaults.secondary,
            accent = prefs[Keys.COLOR_ACCENT] ?: defaults.accent,
            background = prefs[Keys.COLOR_BACKGROUND] ?: defaults.background,
            surface = prefs[Keys.COLOR_SURFACE] ?: defaults.surface,
            button = prefs[Keys.COLOR_BUTTON] ?: defaults.button,
            icon = prefs[Keys.COLOR_ICON] ?: defaults.icon,
            textPrimary = prefs[Keys.COLOR_TEXT_PRIMARY] ?: defaults.textPrimary,
            textSecondary = prefs[Keys.COLOR_TEXT_SECONDARY] ?: defaults.textSecondary,
            border = prefs[Keys.COLOR_BORDER] ?: defaults.border,
            selection = prefs[Keys.COLOR_SELECTION] ?: defaults.selection,
            folder = prefs[Keys.COLOR_FOLDER] ?: defaults.folder,
            file = prefs[Keys.COLOR_FILE] ?: defaults.file,
        )
        val buttonStyle = ButtonStyleConfig(
            size = prefs[Keys.BUTTON_SIZE]?.let { enumOrNull<ButtonSizeOption>(it) } ?: ButtonSizeOption.MEDIUM,
            shape = prefs[Keys.BUTTON_SHAPE]?.let { enumOrNull<ButtonShapeOption>(it) } ?: ButtonShapeOption.CIRCLE,
            fillStyle = prefs[Keys.BUTTON_FILL]?.let { enumOrNull<ButtonFillStyle>(it) } ?: ButtonFillStyle.FILLED,
            borderWidthDp = prefs[Keys.BUTTON_BORDER_WIDTH] ?: 1f,
            iconStyle = prefs[Keys.BUTTON_ICON_STYLE]?.let { enumOrNull<ButtonIconStyle>(it) } ?: ButtonIconStyle.MINIMAL,
        )
        val themeConfig = ThemeConfig(
            preset = preset,
            themeMode = mode,
            activeCustomThemeId = prefs[Keys.ACTIVE_CUSTOM_THEME_ID],
            customColors = colors,
            colorIntensity = prefs[Keys.COLOR_INTENSITY] ?: 1.0f,
            surfaceAlpha = prefs[Keys.SURFACE_ALPHA] ?: 0.96f,
            gradientEnabled = prefs[Keys.GRADIENT_ENABLED] ?: true,
            cornerRadiusDp = prefs[Keys.CORNER_RADIUS] ?: 18,
            fontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
            density = prefs[Keys.UI_DENSITY]?.let { enumOrNull<UiDensity>(it) } ?: UiDensity.BALANCED,
            itemSpacingDp = prefs[Keys.ITEM_SPACING] ?: 8,
            menuStyle = prefs[Keys.MENU_STYLE]?.let { enumOrNull<MenuStyleOption>(it) } ?: MenuStyleOption.COMPACT,
            dialogStyle = prefs[Keys.DIALOG_STYLE]?.let { enumOrNull<DialogStyleOption>(it) } ?: DialogStyleOption.BORDERED,
            folderStyle = prefs[Keys.FOLDER_STYLE]?.let { enumOrNull<FolderStyleOption>(it) } ?: FolderStyleOption.FILLED,
            folderIconShape = prefs[Keys.FOLDER_ICON_SHAPE]?.let { enumOrNull<FolderIconShape>(it) } ?: FolderIconShape.ROUNDED,
            buttonStyle = buttonStyle,
        )

        AppSettings(
            themeConfig = themeConfig,
            viewMode = prefs[Keys.VIEW_MODE]?.let { enumOrNull<ViewMode>(it) } ?: ViewMode.LIST,
            iconSize = prefs[Keys.ICON_SIZE]?.let { enumOrNull<IconSizeOption>(it) } ?: IconSizeOption.NORMAL,
            defaultSortField = prefs[Keys.SORT_FIELD]?.let { enumOrNull<SortField>(it) } ?: SortField.NAME,
            defaultSortOrder = prefs[Keys.SORT_ORDER]?.let { enumOrNull<SortOrder>(it) } ?: SortOrder.ASC,
            showHiddenFiles = prefs[Keys.SHOW_HIDDEN] ?: false,
            showFileDetails = prefs[Keys.SHOW_FILE_DETAILS] ?: true,
            confirmDelete = prefs[Keys.CONFIRM_DELETE] ?: true,
            homeGridColumns = (prefs[Keys.HOME_GRID_COLUMNS] ?: 2).coerceIn(2, 3),
            dualPaneDefaultEnabled = prefs[Keys.DUAL_PANE_DEFAULT] ?: false,
            dualPaneButtonPosition = prefs[Keys.DUAL_PANE_BTN_POS]?.let { enumOrNull<SidePosition>(it) }
                ?: SidePosition.RIGHT,
            defaultConflictPolicy = prefs[Keys.CONFLICT_POLICY]?.let { enumOrNull<ConflictPolicyPref>(it) }
                ?: ConflictPolicyPref.ASK,
        )
    }

    val favoritesFlow: Flow<List<FavoriteItem>> = context.dataStore.data.map { prefs ->
        val json = prefs[Keys.FAVORITES_JSON]
        if (!json.isNullOrBlank()) {
            decodeFavorites(json).sortedBy { it.order }
        } else {
            val legacy = prefs[Keys.FAVORITES_LEGACY] ?: emptySet()
            legacy.sorted().mapIndexed { index, path ->
                FavoriteItem(
                    path = path,
                    customLabel = File(path).name.ifEmpty { path },
                    order = index,
                    source = FavoriteSource.LOCAL,
                )
            }
        }
    }

    val customThemesFlow: Flow<List<CustomThemeProfile>> = context.dataStore.data.map { prefs ->
        val json = prefs[Keys.CUSTOM_THEMES_JSON]
        if (json.isNullOrBlank()) emptyList() else decodeCustomThemes(json)
    }

    suspend fun consumeLegacyFavoritesIfNeeded(): List<FavoriteItem> {
        val prefs = context.dataStore.data.first()
        if (prefs[Keys.LEGACY_MIGRATED_TO_ROOM] == true) return emptyList()
        val legacyList = favoritesFlow.first()
        context.dataStore.edit { it[Keys.LEGACY_MIGRATED_TO_ROOM] = true }
        return legacyList
    }

    suspend fun selectPreset(preset: ThemePreset) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_PRESET] = preset.name
            val recommended = ThemePresets.recommendedModeFor(preset)
            prefs[Keys.THEME_MODE] = recommended.name
            prefs.remove(Keys.ACTIVE_CUSTOM_THEME_ID)
            if (preset != ThemePreset.CUSTOM) {
                val isDark = recommended != ThemeMode.LIGHT
                writeColorTokens(prefs, ThemePresets.tokensFor(preset, isDark))
            }
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs -> prefs[Keys.THEME_MODE] = mode.name }
    }

    suspend fun updateColorTokens(tokens: ThemeColorTokens) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_PRESET] = ThemePreset.CUSTOM.name
            writeColorTokens(prefs, tokens)
        }
    }

    suspend fun setColorIntensity(intensity: Float) {
        context.dataStore.edit { it[Keys.COLOR_INTENSITY] = intensity.coerceIn(0.5f, 1.3f) }
    }

    suspend fun setSurfaceAlpha(alpha: Float) {
        context.dataStore.edit { it[Keys.SURFACE_ALPHA] = alpha.coerceIn(0.55f, 1.0f) }
    }

    suspend fun setGradientEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.GRADIENT_ENABLED] = enabled }
    }

    suspend fun setCornerRadius(dp: Int) {
        context.dataStore.edit { it[Keys.CORNER_RADIUS] = dp.coerceIn(6, 28) }
    }

    suspend fun setFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.25f) }
    }

    suspend fun setUiDensity(density: UiDensity) {
        context.dataStore.edit { it[Keys.UI_DENSITY] = density.name }
    }

    suspend fun setItemSpacing(dp: Int) {
        context.dataStore.edit { it[Keys.ITEM_SPACING] = dp.coerceIn(2, 16) }
    }

    suspend fun setMenuStyle(style: MenuStyleOption) {
        context.dataStore.edit { it[Keys.MENU_STYLE] = style.name }
    }

    suspend fun setDialogStyle(style: DialogStyleOption) {
        context.dataStore.edit { it[Keys.DIALOG_STYLE] = style.name }
    }

    suspend fun setFolderStyle(style: FolderStyleOption) {
        context.dataStore.edit { it[Keys.FOLDER_STYLE] = style.name }
    }

    suspend fun setFolderIconShape(shape: FolderIconShape) {
        context.dataStore.edit { it[Keys.FOLDER_ICON_SHAPE] = shape.name }
    }

    suspend fun updateButtonStyle(style: ButtonStyleConfig) {
        context.dataStore.edit {
            it[Keys.BUTTON_SIZE] = style.size.name
            it[Keys.BUTTON_SHAPE] = style.shape.name
            it[Keys.BUTTON_FILL] = style.fillStyle.name
            it[Keys.BUTTON_BORDER_WIDTH] = style.borderWidthDp.coerceIn(0f, 3f)
            it[Keys.BUTTON_ICON_STYLE] = style.iconStyle.name
        }
    }

    // Granular resets (none of these delete favorites or categories!)
    suspend fun resetThemeToDefault() {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_PRESET] = ThemePreset.NEON_PINK.name
            prefs[Keys.THEME_MODE] = ThemeMode.DARK.name
            prefs.remove(Keys.ACTIVE_CUSTOM_THEME_ID)
            writeColorTokens(prefs, ThemePresets.NeonPink)
            prefs[Keys.COLOR_INTENSITY] = 1.0f
            prefs[Keys.SURFACE_ALPHA] = 0.96f
            prefs[Keys.GRADIENT_ENABLED] = true
            prefs[Keys.CORNER_RADIUS] = 18
            prefs[Keys.FONT_SCALE] = 1.0f
            prefs[Keys.UI_DENSITY] = UiDensity.BALANCED.name
            prefs[Keys.ITEM_SPACING] = 8
            prefs[Keys.BUTTON_SIZE] = ButtonSizeOption.MEDIUM.name
            prefs[Keys.BUTTON_SHAPE] = ButtonShapeOption.CIRCLE.name
            prefs[Keys.BUTTON_FILL] = ButtonFillStyle.FILLED.name
            prefs[Keys.BUTTON_BORDER_WIDTH] = 1f
            prefs[Keys.BUTTON_ICON_STYLE] = ButtonIconStyle.MINIMAL.name
        }
    }

    suspend fun resetColorsOnly() {
        context.dataStore.edit { prefs ->
            val preset = prefs[Keys.THEME_PRESET]?.let { enumOrNull<ThemePreset>(it) } ?: ThemePreset.NEON_PINK
            val mode = prefs[Keys.THEME_MODE]?.let { enumOrNull<ThemeMode>(it) } ?: ThemeMode.DARK
            val targetPreset = if (preset == ThemePreset.CUSTOM) ThemePreset.NEON_PINK else preset
            val isDark = mode != ThemeMode.LIGHT
            prefs[Keys.THEME_PRESET] = targetPreset.name
            prefs.remove(Keys.ACTIVE_CUSTOM_THEME_ID)
            writeColorTokens(prefs, ThemePresets.tokensFor(targetPreset, isDark))
            prefs[Keys.COLOR_INTENSITY] = 1.0f
        }
    }

    suspend fun resetFolderStylePrefs() {
        context.dataStore.edit { prefs ->
            prefs[Keys.FOLDER_STYLE] = FolderStyleOption.FILLED.name
            prefs[Keys.FOLDER_ICON_SHAPE] = FolderIconShape.ROUNDED.name
        }
    }

    suspend fun resetMenuAndDialogStyles() {
        context.dataStore.edit { prefs ->
            prefs[Keys.MENU_STYLE] = MenuStyleOption.COMPACT.name
            prefs[Keys.DIALOG_STYLE] = DialogStyleOption.BORDERED.name
        }
    }

    suspend fun resetAllUiPreferences() {
        resetThemeToDefault()
        resetFolderStylePrefs()
        resetMenuAndDialogStyles()
        context.dataStore.edit { prefs ->
            prefs[Keys.VIEW_MODE] = ViewMode.LIST.name
            prefs[Keys.ICON_SIZE] = IconSizeOption.NORMAL.name
            prefs[Keys.SORT_FIELD] = SortField.NAME.name
            prefs[Keys.SORT_ORDER] = SortOrder.ASC.name
            prefs[Keys.SHOW_HIDDEN] = false
            prefs[Keys.SHOW_FILE_DETAILS] = true
            prefs[Keys.CONFIRM_DELETE] = true
            prefs[Keys.HOME_GRID_COLUMNS] = 2
            prefs[Keys.DUAL_PANE_DEFAULT] = false
            prefs[Keys.DUAL_PANE_BTN_POS] = SidePosition.RIGHT.name
            prefs[Keys.CONFLICT_POLICY] = ConflictPolicyPref.ASK.name
            prefs.remove(Keys.CUSTOM_THEMES_JSON)
        }
    }

    suspend fun saveCustomThemeProfile(name: String, config: ThemeConfig): CustomThemeProfile {
        val profile = CustomThemeProfile(
            id = UUID.randomUUID().toString(),
            name = name.trim().ifEmpty { "Tema personale" },
            baseMode = config.themeMode,
            colors = config.customColors,
            colorIntensity = config.colorIntensity,
            surfaceAlpha = config.surfaceAlpha,
            cornerRadiusDp = config.cornerRadiusDp,
        )
        context.dataStore.edit { prefs ->
            val current = decodeCustomThemes(prefs[Keys.CUSTOM_THEMES_JSON]).toMutableList()
            current.add(profile)
            prefs[Keys.CUSTOM_THEMES_JSON] = encodeCustomThemes(current)
            prefs[Keys.THEME_PRESET] = ThemePreset.CUSTOM.name
            prefs[Keys.ACTIVE_CUSTOM_THEME_ID] = profile.id
        }
        return profile
    }

    suspend fun applyCustomThemeProfile(profile: CustomThemeProfile) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_PRESET] = ThemePreset.CUSTOM.name
            prefs[Keys.ACTIVE_CUSTOM_THEME_ID] = profile.id
            prefs[Keys.THEME_MODE] = profile.baseMode.name
            writeColorTokens(prefs, profile.colors)
            prefs[Keys.COLOR_INTENSITY] = profile.colorIntensity
            prefs[Keys.SURFACE_ALPHA] = profile.surfaceAlpha
            prefs[Keys.CORNER_RADIUS] = profile.cornerRadiusDp
        }
    }

    suspend fun deleteCustomThemeProfile(profileId: String) {
        context.dataStore.edit { prefs ->
            val current = decodeCustomThemes(prefs[Keys.CUSTOM_THEMES_JSON])
                .filterNot { it.id == profileId }
            prefs[Keys.CUSTOM_THEMES_JSON] = encodeCustomThemes(current)
            if (prefs[Keys.ACTIVE_CUSTOM_THEME_ID] == profileId) {
                prefs.remove(Keys.ACTIVE_CUSTOM_THEME_ID)
            }
        }
    }

    suspend fun setViewMode(mode: ViewMode) {
        context.dataStore.edit { it[Keys.VIEW_MODE] = mode.name }
    }

    suspend fun setIconSize(size: IconSizeOption) {
        context.dataStore.edit { it[Keys.ICON_SIZE] = size.name }
    }

    suspend fun setDefaultSort(field: SortField, order: SortOrder) {
        context.dataStore.edit {
            it[Keys.SORT_FIELD] = field.name
            it[Keys.SORT_ORDER] = order.name
        }
    }

    suspend fun setShowHiddenFiles(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_HIDDEN] = show }
    }

    suspend fun setShowFileDetails(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_FILE_DETAILS] = show }
    }

    suspend fun setConfirmDelete(confirm: Boolean) {
        context.dataStore.edit { it[Keys.CONFIRM_DELETE] = confirm }
    }

    suspend fun setHomeGridColumns(cols: Int) {
        context.dataStore.edit { it[Keys.HOME_GRID_COLUMNS] = cols.coerceIn(2, 3) }
    }

    suspend fun setDualPaneDefaultEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DUAL_PANE_DEFAULT] = enabled }
    }

    suspend fun setDualPaneButtonPosition(pos: SidePosition) {
        context.dataStore.edit { it[Keys.DUAL_PANE_BTN_POS] = pos.name }
    }

    suspend fun setDefaultConflictPolicy(policy: ConflictPolicyPref) {
        context.dataStore.edit { it[Keys.CONFLICT_POLICY] = policy.name }
    }

    suspend fun exportSettingsJson(): JSONObject {
        val s = settingsFlow.first()
        val profiles = customThemesFlow.first()
        val t = s.themeConfig
        return JSONObject().apply {
            put("preset", t.preset.name)
            put("themeMode", t.themeMode.name)
            put("colorIntensity", t.colorIntensity.toDouble())
            put("surfaceAlpha", t.surfaceAlpha.toDouble())
            put("gradientEnabled", t.gradientEnabled)
            put("cornerRadiusDp", t.cornerRadiusDp)
            put("fontScale", t.fontScale.toDouble())
            put("density", t.density.name)
            put("itemSpacingDp", t.itemSpacingDp)
            put("menuStyle", t.menuStyle.name)
            put("dialogStyle", t.dialogStyle.name)
            put("folderStyle", t.folderStyle.name)
            put("folderIconShape", t.folderIconShape.name)
            put("buttonSize", t.buttonStyle.size.name)
            put("buttonShape", t.buttonStyle.shape.name)
            put("buttonFill", t.buttonStyle.fillStyle.name)
            put("buttonBorderWidth", t.buttonStyle.borderWidthDp.toDouble())
            put("buttonIconStyle", t.buttonStyle.iconStyle.name)
            put("colors", JSONObject().apply {
                put("primary", t.customColors.primary)
                put("secondary", t.customColors.secondary)
                put("accent", t.customColors.accent)
                put("background", t.customColors.background)
                put("surface", t.customColors.surface)
                put("button", t.customColors.button)
                put("icon", t.customColors.icon)
                put("textPrimary", t.customColors.textPrimary)
                put("textSecondary", t.customColors.textSecondary)
                put("border", t.customColors.border)
                put("selection", t.customColors.selection)
                put("folder", t.customColors.folder)
                put("file", t.customColors.file)
            })
            put("viewMode", s.viewMode.name)
            put("iconSize", s.iconSize.name)
            put("defaultSortField", s.defaultSortField.name)
            put("defaultSortOrder", s.defaultSortOrder.name)
            put("showHiddenFiles", s.showHiddenFiles)
            put("showFileDetails", s.showFileDetails)
            put("confirmDelete", s.confirmDelete)
            put("homeGridColumns", s.homeGridColumns)
            put("dualPaneDefaultEnabled", s.dualPaneDefaultEnabled)
            put("dualPaneButtonPosition", s.dualPaneButtonPosition.name)
            put("defaultConflictPolicy", s.defaultConflictPolicy.name)
            put("customThemes", JSONArray(encodeCustomThemes(profiles)))
        }
    }

    suspend fun importSettingsJson(obj: JSONObject) {
        val d = ThemePresets.NeonPink
        val cObj = obj.optJSONObject("colors")
        val tokens = if (cObj != null) {
            ThemeColorTokens(
                primary = cObj.optLong("primary", d.primary),
                secondary = cObj.optLong("secondary", d.secondary),
                accent = cObj.optLong("accent", d.accent),
                background = cObj.optLong("background", d.background),
                surface = cObj.optLong("surface", d.surface),
                button = cObj.optLong("button", d.button),
                icon = cObj.optLong("icon", d.icon),
                textPrimary = cObj.optLong("textPrimary", d.textPrimary),
                textSecondary = cObj.optLong("textSecondary", d.textSecondary),
                border = cObj.optLong("border", d.border),
                selection = cObj.optLong("selection", d.selection),
                folder = cObj.optLong("folder", d.folder),
                file = cObj.optLong("file", d.file),
            )
        } else d

        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_PRESET] = obj.optString("preset", ThemePreset.NEON_PINK.name)
            prefs[Keys.THEME_MODE] = obj.optString("themeMode", ThemeMode.DARK.name)
            writeColorTokens(prefs, tokens)
            prefs[Keys.COLOR_INTENSITY] = obj.optDouble("colorIntensity", 1.0).toFloat()
            prefs[Keys.SURFACE_ALPHA] = obj.optDouble("surfaceAlpha", 0.96).toFloat()
            prefs[Keys.GRADIENT_ENABLED] = obj.optBoolean("gradientEnabled", true)
            prefs[Keys.CORNER_RADIUS] = obj.optInt("cornerRadiusDp", 18)
            prefs[Keys.FONT_SCALE] = obj.optDouble("fontScale", 1.0).toFloat()
            prefs[Keys.UI_DENSITY] = obj.optString("density", UiDensity.BALANCED.name)
            prefs[Keys.ITEM_SPACING] = obj.optInt("itemSpacingDp", 8)
            prefs[Keys.MENU_STYLE] = obj.optString("menuStyle", MenuStyleOption.COMPACT.name)
            prefs[Keys.DIALOG_STYLE] = obj.optString("dialogStyle", DialogStyleOption.BORDERED.name)
            prefs[Keys.FOLDER_STYLE] = obj.optString("folderStyle", FolderStyleOption.FILLED.name)
            prefs[Keys.FOLDER_ICON_SHAPE] = obj.optString("folderIconShape", FolderIconShape.ROUNDED.name)
            prefs[Keys.BUTTON_SIZE] = obj.optString("buttonSize", ButtonSizeOption.MEDIUM.name)
            prefs[Keys.BUTTON_SHAPE] = obj.optString("buttonShape", ButtonShapeOption.CIRCLE.name)
            prefs[Keys.BUTTON_FILL] = obj.optString("buttonFill", ButtonFillStyle.FILLED.name)
            prefs[Keys.BUTTON_BORDER_WIDTH] = obj.optDouble("buttonBorderWidth", 1.0).toFloat()
            prefs[Keys.BUTTON_ICON_STYLE] = obj.optString("buttonIconStyle", ButtonIconStyle.MINIMAL.name)
            prefs[Keys.VIEW_MODE] = obj.optString("viewMode", ViewMode.LIST.name)
            prefs[Keys.ICON_SIZE] = obj.optString("iconSize", IconSizeOption.NORMAL.name)
            prefs[Keys.SORT_FIELD] = obj.optString("defaultSortField", SortField.NAME.name)
            prefs[Keys.SORT_ORDER] = obj.optString("defaultSortOrder", SortOrder.ASC.name)
            prefs[Keys.SHOW_HIDDEN] = obj.optBoolean("showHiddenFiles", false)
            prefs[Keys.SHOW_FILE_DETAILS] = obj.optBoolean("showFileDetails", true)
            prefs[Keys.CONFIRM_DELETE] = obj.optBoolean("confirmDelete", true)
            prefs[Keys.HOME_GRID_COLUMNS] = obj.optInt("homeGridColumns", 2).coerceIn(2, 3)
            prefs[Keys.DUAL_PANE_DEFAULT] = obj.optBoolean("dualPaneDefaultEnabled", false)
            prefs[Keys.DUAL_PANE_BTN_POS] = obj.optString("dualPaneButtonPosition", SidePosition.RIGHT.name)
            prefs[Keys.CONFLICT_POLICY] = obj.optString("defaultConflictPolicy", ConflictPolicyPref.ASK.name)
            obj.optJSONArray("customThemes")?.let { prefs[Keys.CUSTOM_THEMES_JSON] = it.toString() }
        }
    }

    suspend fun toggleFavorite(path: String, customLabel: String? = null): Boolean {
        var added = false
        context.dataStore.edit { prefs ->
            val list = currentFavoritesMutable(prefs)
            val existingIdx = list.indexOfFirst { it.path == path }
            if (existingIdx >= 0) {
                list.removeAt(existingIdx)
                added = false
            } else {
                val label = customLabel?.trim()?.takeIf { it.isNotEmpty() }
                    ?: File(path).name.ifEmpty { path }
                list.add(
                    FavoriteItem(
                        path = path,
                        customLabel = label,
                        order = (list.maxOfOrNull { it.order } ?: -1) + 1,
                        source = FavoriteSource.LOCAL,
                    ),
                )
                added = true
            }
            saveFavorites(prefs, list)
        }
        return added
    }

    suspend fun addFavorite(path: String, customLabel: String? = null) {
        context.dataStore.edit { prefs ->
            val list = currentFavoritesMutable(prefs)
            if (list.none { it.path == path }) {
                val label = customLabel?.trim()?.takeIf { it.isNotEmpty() }
                    ?: File(path).name.ifEmpty { path }
                list.add(
                    FavoriteItem(
                        path = path,
                        customLabel = label,
                        order = (list.maxOfOrNull { it.order } ?: -1) + 1,
                        source = FavoriteSource.LOCAL,
                    ),
                )
                saveFavorites(prefs, list)
            }
        }
    }

    suspend fun renameFavorite(path: String, newLabel: String) {
        val trimmed = newLabel.trim()
        if (trimmed.isEmpty()) return
        context.dataStore.edit { prefs ->
            val list = currentFavoritesMutable(prefs)
            val idx = list.indexOfFirst { it.path == path }
            if (idx >= 0) {
                list[idx] = list[idx].copy(customLabel = trimmed)
                saveFavorites(prefs, list)
            }
        }
    }

    suspend fun moveFavorite(path: String, delta: Int) {
        context.dataStore.edit { prefs ->
            val list = currentFavoritesMutable(prefs).sortedBy { it.order }.toMutableList()
            val idx = list.indexOfFirst { it.path == path }
            val targetIdx = idx + delta
            if (idx >= 0 && targetIdx in list.indices) {
                val item = list.removeAt(idx)
                list.add(targetIdx, item)
                val reindexed = list.mapIndexed { i, fav -> fav.copy(order = i) }
                saveFavorites(prefs, reindexed)
            }
        }
    }

    suspend fun removeFavorite(path: String) {
        context.dataStore.edit { prefs ->
            val list = currentFavoritesMutable(prefs).filterNot { it.path == path }
            saveFavorites(prefs, list.mapIndexed { i, fav -> fav.copy(order = i) })
        }
    }

    suspend fun calculateCacheSizeBytes(): Long = withContext(Dispatchers.IO) {
        directorySize(context.cacheDir) + (context.externalCacheDir?.let { directorySize(it) } ?: 0L)
    }

    suspend fun clearAppCache(): Long = withContext(Dispatchers.IO) {
        context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
        context.externalCacheDir?.listFiles()?.forEach { it.deleteRecursively() }
        calculateCacheSizeBytes()
    }

    private fun currentFavoritesMutable(prefs: Preferences): MutableList<FavoriteItem> {
        val json = prefs[Keys.FAVORITES_JSON]
        if (!json.isNullOrBlank()) {
            return decodeFavorites(json).sortedBy { it.order }.toMutableList()
        }
        val legacy = prefs[Keys.FAVORITES_LEGACY] ?: emptySet()
        return legacy.sorted().mapIndexed { index, p ->
            FavoriteItem(p, File(p).name.ifEmpty { p }, index, FavoriteSource.LOCAL)
        }.toMutableList()
    }

    private fun saveFavorites(prefs: MutablePreferences, items: List<FavoriteItem>) {
        prefs[Keys.FAVORITES_JSON] = encodeFavorites(items)
        prefs[Keys.FAVORITES_LEGACY] = items.map { it.path }.toSet()
    }

    private fun writeColorTokens(prefs: MutablePreferences, t: ThemeColorTokens) {
        prefs[Keys.COLOR_PRIMARY] = t.primary
        prefs[Keys.COLOR_SECONDARY] = t.secondary
        prefs[Keys.COLOR_ACCENT] = t.accent
        prefs[Keys.COLOR_BACKGROUND] = t.background
        prefs[Keys.COLOR_SURFACE] = t.surface
        prefs[Keys.COLOR_BUTTON] = t.button
        prefs[Keys.COLOR_ICON] = t.icon
        prefs[Keys.COLOR_TEXT_PRIMARY] = t.textPrimary
        prefs[Keys.COLOR_TEXT_SECONDARY] = t.textSecondary
        prefs[Keys.COLOR_BORDER] = t.border
        prefs[Keys.COLOR_SELECTION] = t.selection
        prefs[Keys.COLOR_FOLDER] = t.folder
        prefs[Keys.COLOR_FILE] = t.file
    }

    private fun encodeFavorites(items: List<FavoriteItem>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("path", item.path)
                    put("label", item.customLabel)
                    put("order", item.order)
                    put("source", item.source.name)
                },
            )
        }
        return arr.toString()
    }

    private fun decodeFavorites(raw: String?): List<FavoriteItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val path = obj.optString("path")
                    if (path.isNotBlank()) {
                        add(
                            FavoriteItem(
                                path = path,
                                customLabel = obj.optString("label").ifBlank { File(path).name.ifEmpty { path } },
                                order = obj.optInt("order", i),
                                source = enumOrNull<FavoriteSource>(obj.optString("source")) ?: FavoriteSource.LOCAL,
                            ),
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeCustomThemes(items: List<CustomThemeProfile>): String {
        val arr = JSONArray()
        items.forEach { profile ->
            arr.put(
                JSONObject().apply {
                    put("id", profile.id)
                    put("name", profile.name)
                    put("mode", profile.baseMode.name)
                    put("intensity", profile.colorIntensity.toDouble())
                    put("alpha", profile.surfaceAlpha.toDouble())
                    put("radius", profile.cornerRadiusDp)
                    put("primary", profile.colors.primary)
                    put("secondary", profile.colors.secondary)
                    put("accent", profile.colors.accent)
                    put("background", profile.colors.background)
                    put("surface", profile.colors.surface)
                    put("button", profile.colors.button)
                    put("icon", profile.colors.icon)
                    put("textPrimary", profile.colors.textPrimary)
                    put("textSecondary", profile.colors.textSecondary)
                    put("border", profile.colors.border)
                    put("selection", profile.colors.selection)
                    put("folder", profile.colors.folder)
                    put("file", profile.colors.file)
                },
            )
        }
        return arr.toString()
    }

    private fun decodeCustomThemes(raw: String?): List<CustomThemeProfile> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            val d = ThemePresets.NeonPink
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        CustomThemeProfile(
                            id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                            name = o.optString("name").ifBlank { "Tema ${i + 1}" },
                            baseMode = enumOrNull<ThemeMode>(o.optString("mode")) ?: ThemeMode.DARK,
                            colorIntensity = o.optDouble("intensity", 1.0).toFloat(),
                            surfaceAlpha = o.optDouble("alpha", 0.96).toFloat(),
                            cornerRadiusDp = o.optInt("radius", 18),
                            colors = ThemeColorTokens(
                                primary = o.optLong("primary", d.primary),
                                secondary = o.optLong("secondary", d.secondary),
                                accent = o.optLong("accent", d.accent),
                                background = o.optLong("background", d.background),
                                surface = o.optLong("surface", d.surface),
                                button = o.optLong("button", d.button),
                                icon = o.optLong("icon", d.icon),
                                textPrimary = o.optLong("textPrimary", d.textPrimary),
                                textSecondary = o.optLong("textSecondary", d.textSecondary),
                                border = o.optLong("border", d.border),
                                selection = o.optLong("selection", d.selection),
                                folder = o.optLong("folder", d.folder),
                                file = o.optLong("file", d.file),
                            ),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun directorySize(dir: File): Long {
        if (!dir.exists()) return 0L
        var total = 0L
        dir.walkTopDown().forEach { file ->
            if (file.isFile) total += file.length()
        }
        return total
    }

    private inline fun <reified T : Enum<T>> enumOrNull(name: String): T? =
        runCatching { enumValueOf<T>(name) }.getOrNull()
}
