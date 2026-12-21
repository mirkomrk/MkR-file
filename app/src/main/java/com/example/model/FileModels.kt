package com.example.model

enum class FileCategory {
    FOLDER,
    IMAGE,
    PDF,
    TEXT,
    CODE,
    AUDIO,
    VIDEO,
    ARCHIVE,
    APK,
    OTHER,
}

data class FileItem(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val lastModifiedMillis: Long,
    val extension: String,
    val mimeType: String,
    val category: FileCategory,
    val isHidden: Boolean,
    val canRead: Boolean,
    val canWrite: Boolean,
    val childCount: Int? = null,
)

data class StorageVolumeInfo(
    val id: String,
    val label: String,
    val rootPath: String,
    val isRemovable: Boolean,
    val isPrimary: Boolean,
    val totalBytes: Long,
    val availableBytes: Long,
)

enum class SortField(val label: String) {
    NAME("Nome"),
    DATE("Data modifica"),
    SIZE("Dimensione"),
    TYPE("Tipo"),
}

enum class SortOrder(val label: String) {
    ASC("Crescente"),
    DESC("Decrescente"),
}

enum class ViewMode(val label: String) {
    LIST("Elenco"),
    GRID("Griglia"),
}

enum class IconSizeOption(val label: String, val iconDp: Int, val containerDp: Int) {
    COMPACT("Compatta", 20, 38),
    NORMAL("Normale", 24, 46),
    LARGE("Grande", 30, 54),
}

enum class ThemeMode(val label: String) {
    SYSTEM("Sistema"),
    LIGHT("Chiaro"),
    DARK("Scuro"),
}

enum class ThemePreset(val label: String) {
    DARK_MINIMAL("Dark Minimal"),
    LIGHT_MINIMAL("Light Minimal"),
    NEON_PINK("Neon Pink"),
    AMOLED_BLACK("AMOLED Black"),
    MATERIAL_DYNAMIC("Material Dynamic"),
    CUSTOM("Personalizzato"),
}

enum class UiDensity(val label: String, val verticalPaddingDp: Int) {
    COMPACT("Compatta", 6),
    BALANCED("Bilanciata", 10),
    RELAXED("Ampia", 14),
}

enum class MenuStyleOption(val label: String, val itemVerticalDp: Int) {
    COMPACT("Compatto", 2),
    AIRY("Arioso", 6),
    TRANSLUCENT("Traslucido", 4),
}

enum class DialogStyleOption(val label: String) {
    MINIMAL("Minimal"),
    BORDERED("Bordato"),
    GLASS("Vetro"),
}

enum class FolderStyleOption(val label: String) {
    FILLED("Pieno"),
    OUTLINED("Delineato"),
    GLASS("Vetro"),
}

enum class FolderIconShape(val label: String) {
    ROUNDED("Arrotondato"),
    CIRCLE("Circolare"),
    PILL("Pillola"),
    SQUARE("Quadrato"),
}

enum class FolderIconChoice(val key: String, val label: String) {
    FOLDER("folder", "Cartella"),
    WORK("work", "Lavoro"),
    CODE("code", "Codice"),
    MUSIC("music", "Musica"),
    PHOTO("photo", "Foto"),
    VIDEO("video", "Video"),
    ARCHIVE("archive", "Archivio"),
    LOCK("lock", "Privato"),
    STAR("star", "Speciale"),
    TERMINAL("terminal", "Server/CLI"),
    CLOUD("cloud", "Rete"),
    DOC("doc", "Documenti");

    companion object {
        fun fromKey(key: String?): FolderIconChoice =
            entries.firstOrNull { it.key == key } ?: FOLDER
    }
}

enum class ButtonSizeOption(val label: String, val visualDp: Int) {
    COMPACT("Compatto", 48),
    MEDIUM("Medio", 54),
    LARGE("Grande", 60),
}

enum class ButtonShapeOption(val label: String) {
    CIRCLE("Circolare"),
    PILL("Pillola"),
    ROUNDED("Arrotondato"),
}

enum class ButtonFillStyle(val label: String) {
    FILLED("Pieno"),
    TRANSLUCENT("Traslucido"),
    OUTLINED("Solo bordo"),
}

enum class ButtonIconStyle(val label: String) {
    MINIMAL("Minimal"),
    BOLD("Marcato"),
}

enum class SidePosition(val label: String) {
    LEFT("Sinistra"),
    RIGHT("Destra"),
}

enum class ConflictPolicyPref(val label: String) {
    ASK("Chiedi ogni volta"),
    AUTO_RENAME("Mantieni entrambi"),
    OVERWRITE("Sovrascrivi"),
    SKIP("Salta"),
}

enum class FavoriteSource {
    LOCAL,
    SERVER,
}

data class FavoriteItem(
    val path: String,
    val customLabel: String,
    val order: Int,
    val source: FavoriteSource = FavoriteSource.LOCAL,
)

data class FolderCategory(
    val id: Long,
    val name: String,
    val colorArgb: Long,
    val orderIndex: Int = 0,
)

data class FolderCustomization(
    val id: Long = 0,
    val sourceId: String = SOURCE_LOCAL,
    val folderPath: String,
    val customLabel: String? = null,
    val colorArgb: Long? = null,
    val iconKey: String? = null,
    val iconShape: FolderIconShape? = null,
    val categoryId: Long? = null,
    val preferredViewMode: ViewMode? = null,
    val isFavorite: Boolean = false,
    val favoriteOrder: Int = 0,
    val updatedAtMillis: Long = System.currentTimeMillis(),
) {
    companion object {
        const val SOURCE_LOCAL = "local"
    }
}

enum class ThemeColorRole(val label: String) {
    PRIMARY("Colore principale"),
    SECONDARY("Colore secondario"),
    ACCENT("Evidenziazione"),
    BACKGROUND("Sfondo"),
    SURFACE("Superfici"),
    BUTTON("Pulsanti"),
    ICON("Icone"),
    TEXT_PRIMARY("Testo principale"),
    TEXT_SECONDARY("Testo secondario"),
    BORDER("Bordi"),
    SELECTION("Selezioni"),
    FOLDER("Cartelle"),
    FILE("File"),
}

data class ThemeColorTokens(
    val primary: Long,
    val secondary: Long,
    val accent: Long,
    val background: Long,
    val surface: Long,
    val button: Long,
    val icon: Long,
    val textPrimary: Long,
    val textSecondary: Long,
    val border: Long,
    val selection: Long,
    val folder: Long,
    val file: Long,
) {
    fun getByRole(role: ThemeColorRole): Long = when (role) {
        ThemeColorRole.PRIMARY -> primary
        ThemeColorRole.SECONDARY -> secondary
        ThemeColorRole.ACCENT -> accent
        ThemeColorRole.BACKGROUND -> background
        ThemeColorRole.SURFACE -> surface
        ThemeColorRole.BUTTON -> button
        ThemeColorRole.ICON -> icon
        ThemeColorRole.TEXT_PRIMARY -> textPrimary
        ThemeColorRole.TEXT_SECONDARY -> textSecondary
        ThemeColorRole.BORDER -> border
        ThemeColorRole.SELECTION -> selection
        ThemeColorRole.FOLDER -> folder
        ThemeColorRole.FILE -> file
    }

    fun withRole(role: ThemeColorRole, argb: Long): ThemeColorTokens = when (role) {
        ThemeColorRole.PRIMARY -> copy(primary = argb)
        ThemeColorRole.SECONDARY -> copy(secondary = argb)
        ThemeColorRole.ACCENT -> copy(accent = argb)
        ThemeColorRole.BACKGROUND -> copy(background = argb)
        ThemeColorRole.SURFACE -> copy(surface = argb)
        ThemeColorRole.BUTTON -> copy(button = argb)
        ThemeColorRole.ICON -> copy(icon = argb)
        ThemeColorRole.TEXT_PRIMARY -> copy(textPrimary = argb)
        ThemeColorRole.TEXT_SECONDARY -> copy(textSecondary = argb)
        ThemeColorRole.BORDER -> copy(border = argb)
        ThemeColorRole.SELECTION -> copy(selection = argb)
        ThemeColorRole.FOLDER -> copy(folder = argb)
        ThemeColorRole.FILE -> copy(file = argb)
    }
}

data class ButtonStyleConfig(
    val size: ButtonSizeOption = ButtonSizeOption.MEDIUM,
    val shape: ButtonShapeOption = ButtonShapeOption.CIRCLE,
    val fillStyle: ButtonFillStyle = ButtonFillStyle.FILLED,
    val borderWidthDp: Float = 1f,
    val iconStyle: ButtonIconStyle = ButtonIconStyle.MINIMAL,
)

data class ThemeConfig(
    val preset: ThemePreset = ThemePreset.NEON_PINK,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val activeCustomThemeId: String? = null,
    val customColors: ThemeColorTokens,
    val colorIntensity: Float = 1.0f,
    val surfaceAlpha: Float = 0.96f,
    val gradientEnabled: Boolean = true,
    val cornerRadiusDp: Int = 18,
    val fontScale: Float = 1.0f,
    val density: UiDensity = UiDensity.BALANCED,
    val itemSpacingDp: Int = 8,
    val menuStyle: MenuStyleOption = MenuStyleOption.COMPACT,
    val dialogStyle: DialogStyleOption = DialogStyleOption.BORDERED,
    val folderStyle: FolderStyleOption = FolderStyleOption.FILLED,
    val folderIconShape: FolderIconShape = FolderIconShape.ROUNDED,
    val buttonStyle: ButtonStyleConfig = ButtonStyleConfig(),
)

data class CustomThemeProfile(
    val id: String,
    val name: String,
    val baseMode: ThemeMode,
    val colors: ThemeColorTokens,
    val colorIntensity: Float = 1.0f,
    val surfaceAlpha: Float = 0.96f,
    val cornerRadiusDp: Int = 18,
)

enum class ClipboardMode {
    COPY,
    CUT,
}

data class ClipboardState(
    val mode: ClipboardMode,
    val items: List<FileItem>,
    val sourceDirectory: String,
)

enum class ConflictResolution {
    OVERWRITE,
    AUTO_RENAME,
    SKIP,
}

data class AppSettings(
    val themeConfig: ThemeConfig,
    val viewMode: ViewMode = ViewMode.LIST,
    val iconSize: IconSizeOption = IconSizeOption.NORMAL,
    val defaultSortField: SortField = SortField.NAME,
    val defaultSortOrder: SortOrder = SortOrder.ASC,
    val showHiddenFiles: Boolean = false,
    val showFileDetails: Boolean = true,
    val confirmDelete: Boolean = true,
    val homeGridColumns: Int = 2,
    val dualPaneDefaultEnabled: Boolean = false,
    val dualPaneButtonPosition: SidePosition = SidePosition.RIGHT,
    val defaultConflictPolicy: ConflictPolicyPref = ConflictPolicyPref.ASK,
)

sealed interface ExplorerContentState {
    data object Loading : ExplorerContentState
    data object PermissionRequired : ExplorerContentState
    data class Ready(val items: List<FileItem>) : ExplorerContentState
    data class Error(val message: String) : ExplorerContentState
}
