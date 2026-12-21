package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ThemePresets
import com.example.model.ButtonStyleConfig
import com.example.model.DialogStyleOption
import com.example.model.FolderIconShape
import com.example.model.FolderStyleOption
import com.example.model.MenuStyleOption
import com.example.model.ThemeConfig
import com.example.model.ThemeMode
import com.example.model.ThemePreset

@Immutable
data class AppDesignTokens(
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val button: Color,
    val onButton: Color,
    val icon: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val selection: Color,
    val folder: Color,
    val file: Color,
    val error: Color,
    val isDark: Boolean,
    val gradientEnabled: Boolean,
    val cornerRadius: Dp,
    val itemSpacing: Dp,
    val verticalDensityPadding: Dp,
    val menuStyle: MenuStyleOption,
    val dialogStyle: DialogStyleOption,
    val folderStyle: FolderStyleOption,
    val folderIconShape: FolderIconShape,
    val buttonStyle: ButtonStyleConfig,
)

val LocalAppDesignTokens = staticCompositionLocalOf {
    val t = ThemePresets.NeonPink
    AppDesignTokens(
        primary = Color(t.primary),
        secondary = Color(t.secondary),
        accent = Color(t.accent),
        background = Color(t.background),
        surface = Color(t.surface),
        surfaceElevated = Color(0xFF1C1C29),
        button = Color(t.button),
        onButton = Color.White,
        icon = Color(t.icon),
        textPrimary = Color(t.textPrimary),
        textSecondary = Color(t.textSecondary),
        border = Color(t.border),
        selection = Color(t.selection),
        folder = Color(t.folder),
        file = Color(t.file),
        error = Color(0xFFEF4444),
        isDark = true,
        gradientEnabled = true,
        cornerRadius = 18.dp,
        itemSpacing = 8.dp,
        verticalDensityPadding = 10.dp,
        menuStyle = MenuStyleOption.COMPACT,
        dialogStyle = DialogStyleOption.BORDERED,
        folderStyle = FolderStyleOption.FILLED,
        folderIconShape = FolderIconShape.ROUNDED,
        buttonStyle = ButtonStyleConfig(),
    )
}

@Composable
fun ArkFileTheme(
    themeConfig: ThemeConfig,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeConfig.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val context = LocalContext.current
    val tokens = if (themeConfig.preset == ThemePreset.MATERIAL_DYNAMIC &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    ) {
        val dyn = if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        buildTokensFromMaterialScheme(dyn, isDark, themeConfig)
    } else {
        val rawTokens = when (themeConfig.preset) {
            ThemePreset.CUSTOM -> themeConfig.customColors
            else -> ThemePresets.tokensFor(themeConfig.preset, isDark)
        }
        buildTokensFromCustom(rawTokens, isDark, themeConfig)
    }

    val colorScheme = buildColorScheme(tokens)
    val shapes = Shapes(
        extraSmall = RoundedCornerShape((themeConfig.cornerRadiusDp * 0.4f).dp),
        small = RoundedCornerShape((themeConfig.cornerRadiusDp * 0.65f).dp),
        medium = RoundedCornerShape(themeConfig.cornerRadiusDp.dp),
        large = RoundedCornerShape((themeConfig.cornerRadiusDp * 1.25f).coerceAtMost(30f).dp),
        extraLarge = RoundedCornerShape((themeConfig.cornerRadiusDp * 1.5f).coerceAtMost(34f).dp),
    )
    val scaledTypography = buildScaledTypography(themeConfig.fontScale)

    CompositionLocalProvider(LocalAppDesignTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = scaledTypography,
            shapes = shapes,
            content = content,
        )
    }
}

private fun buildTokensFromMaterialScheme(
    scheme: ColorScheme,
    isDark: Boolean,
    config: ThemeConfig,
): AppDesignTokens {
    val buttonColor = scheme.primary
    val onButton = if (buttonColor.luminance() > 0.55f) Color(0xFF0F172A) else Color.White
    return AppDesignTokens(
        primary = scheme.primary,
        secondary = scheme.secondary,
        accent = scheme.tertiary,
        background = scheme.background,
        surface = scheme.surfaceContainer.copy(alpha = config.surfaceAlpha),
        surfaceElevated = scheme.surfaceContainerHigh.copy(alpha = config.surfaceAlpha),
        button = buttonColor,
        onButton = onButton,
        icon = scheme.onSurface,
        textPrimary = scheme.onSurface,
        textSecondary = scheme.onSurfaceVariant,
        border = scheme.outlineVariant,
        selection = scheme.primaryContainer,
        folder = scheme.primary,
        file = scheme.secondary,
        error = scheme.error,
        isDark = isDark,
        gradientEnabled = config.gradientEnabled,
        cornerRadius = config.cornerRadiusDp.dp,
        itemSpacing = config.itemSpacingDp.dp,
        verticalDensityPadding = config.density.verticalPaddingDp.dp,
        menuStyle = config.menuStyle,
        dialogStyle = config.dialogStyle,
        folderStyle = config.folderStyle,
        folderIconShape = config.folderIconShape,
        buttonStyle = config.buttonStyle,
    )
}

private fun buildTokensFromCustom(
    raw: com.example.model.ThemeColorTokens,
    isDark: Boolean,
    config: ThemeConfig,
): AppDesignTokens {
    val primary = ThemePresets.applyIntensity(raw.primary, config.colorIntensity)
    val secondary = ThemePresets.applyIntensity(raw.secondary, config.colorIntensity)
    val accent = ThemePresets.applyIntensity(raw.accent, config.colorIntensity)
    val background = Color(raw.background)
    val surface = Color(raw.surface).copy(alpha = config.surfaceAlpha)
    val surfaceElevated = if (isDark) {
        Color(raw.surface).copy(alpha = (config.surfaceAlpha + 0.04f).coerceAtMost(1f))
    } else {
        Color(raw.surface)
    }
    val button = ThemePresets.applyIntensity(raw.button, config.colorIntensity)
    val onButton = if (button.luminance() > 0.55f) Color(0xFF0F172A) else Color.White

    return AppDesignTokens(
        primary = primary,
        secondary = secondary,
        accent = accent,
        background = background,
        surface = surface,
        surfaceElevated = surfaceElevated,
        button = button,
        onButton = onButton,
        icon = Color(raw.icon),
        textPrimary = Color(raw.textPrimary),
        textSecondary = Color(raw.textSecondary),
        border = Color(raw.border),
        selection = ThemePresets.applyIntensity(raw.selection, config.colorIntensity),
        folder = ThemePresets.applyIntensity(raw.folder, config.colorIntensity),
        file = ThemePresets.applyIntensity(raw.file, config.colorIntensity),
        error = Color(if (isDark) 0xFFF87171 else 0xFFDC2626),
        isDark = isDark,
        gradientEnabled = config.gradientEnabled,
        cornerRadius = config.cornerRadiusDp.dp,
        itemSpacing = config.itemSpacingDp.dp,
        verticalDensityPadding = config.density.verticalPaddingDp.dp,
        menuStyle = config.menuStyle,
        dialogStyle = config.dialogStyle,
        folderStyle = config.folderStyle,
        folderIconShape = config.folderIconShape,
        buttonStyle = config.buttonStyle,
    )
}

private fun buildColorScheme(t: AppDesignTokens): ColorScheme {
    val onPrimary = if (t.primary.luminance() > 0.55f) Color(0xFF0F172A) else Color.White
    val onSecondary = if (t.secondary.luminance() > 0.55f) Color(0xFF0F172A) else Color.White
    val onAccent = if (t.accent.luminance() > 0.55f) Color(0xFF0F172A) else Color.White
    val onSelection = if (t.selection.luminance() > 0.55f) Color(0xFF0F172A) else Color.White

    return if (t.isDark) {
        darkColorScheme(
            primary = t.primary,
            onPrimary = onPrimary,
            primaryContainer = t.selection,
            onPrimaryContainer = onSelection,
            secondary = t.secondary,
            onSecondary = onSecondary,
            secondaryContainer = t.surfaceElevated,
            onSecondaryContainer = t.textPrimary,
            tertiary = t.accent,
            onTertiary = onAccent,
            background = t.background,
            onBackground = t.textPrimary,
            surface = t.surface,
            onSurface = t.textPrimary,
            surfaceVariant = t.surfaceElevated,
            onSurfaceVariant = t.textSecondary,
            outline = t.border,
            outlineVariant = t.border,
            error = t.error,
        )
    } else {
        lightColorScheme(
            primary = t.primary,
            onPrimary = onPrimary,
            primaryContainer = t.selection,
            onPrimaryContainer = onSelection,
            secondary = t.secondary,
            onSecondary = onSecondary,
            secondaryContainer = t.surfaceElevated,
            onSecondaryContainer = t.textPrimary,
            tertiary = t.accent,
            onTertiary = onAccent,
            background = t.background,
            onBackground = t.textPrimary,
            surface = t.surface,
            onSurface = t.textPrimary,
            surfaceVariant = t.surfaceElevated,
            onSurfaceVariant = t.textSecondary,
            outline = t.border,
            outlineVariant = t.border,
            error = t.error,
        )
    }
}

fun buildScaledTypography(scale: Float): Typography {
    fun s(base: Float) = (base * scale).sp
    return Typography(
        headlineMedium = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Bold,
            fontSize = s(26f),
            lineHeight = s(32f),
            letterSpacing = (-0.4).sp,
        ),
        headlineSmall = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = s(22f),
            lineHeight = s(28f),
        ),
        titleLarge = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = s(19f),
            lineHeight = s(26f),
        ),
        titleMedium = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = s(16f),
            lineHeight = s(22f),
        ),
        titleSmall = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Medium,
            fontSize = s(14f),
            lineHeight = s(20f),
        ),
        bodyLarge = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Normal,
            fontSize = s(15f),
            lineHeight = s(22f),
        ),
        bodyMedium = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Normal,
            fontSize = s(13f),
            lineHeight = s(18f),
        ),
        bodySmall = TextStyle(
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Normal,
            fontSize = s(11f),
            lineHeight = s(16f),
        ),
        labelLarge = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = s(14f),
            lineHeight = s(20f),
        ),
        labelMedium = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Medium,
            fontSize = s(12f),
            lineHeight = s(16f),
        ),
        labelSmall = TextStyle(
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Medium,
            fontSize = s(10f),
            lineHeight = s(14f),
        ),
    )
}
