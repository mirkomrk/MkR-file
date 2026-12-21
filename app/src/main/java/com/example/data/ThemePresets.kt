package com.example.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.example.model.ThemeColorTokens
import com.example.model.ThemeMode
import com.example.model.ThemePreset

object ThemePresets {

    val DarkMinimal = ThemeColorTokens(
        primary = 0xFFE2E8F0,
        secondary = 0xFF94A3B8,
        accent = 0xFF38BDF8,
        background = 0xFF0B0E14,
        surface = 0xFF141821,
        button = 0xFF1E2533,
        icon = 0xFFE2E8F0,
        textPrimary = 0xFFF8FAFC,
        textSecondary = 0xFF94A3B8,
        border = 0xFF262F40,
        selection = 0xFF1E3A5F,
        folder = 0xFF60A5FA,
        file = 0xFF94A3B8,
    )

    val LightMinimal = ThemeColorTokens(
        primary = 0xFF111827,
        secondary = 0xFF4B5563,
        accent = 0xFF2563EB,
        background = 0xFFF7F8FA,
        surface = 0xFFFFFFFF,
        button = 0xFF111827,
        icon = 0xFF1F2937,
        textPrimary = 0xFF0F172A,
        textSecondary = 0xFF64748B,
        border = 0xFFE2E8F0,
        selection = 0xFFDBEAFE,
        folder = 0xFF2563EB,
        file = 0xFF64748B,
    )

    val NeonPink = ThemeColorTokens(
        primary = 0xFFFF2E93,
        secondary = 0xFFFF66B2,
        accent = 0xFFFF1E8E,
        background = 0xFF09090F,
        surface = 0xFF13131D,
        button = 0xFFFF2E93,
        icon = 0xFFF8FAFC,
        textPrimary = 0xFFF9FAFB,
        textSecondary = 0xFFA1A1B5,
        border = 0xFF2E1A2B,
        selection = 0xFF4A153B,
        folder = 0xFFFF2E93,
        file = 0xFF38BDF8,
    )

    val AmoledBlack = ThemeColorTokens(
        primary = 0xFFFFFFFF,
        secondary = 0xFFA3A3A3,
        accent = 0xFFFF2E93,
        background = 0xFF000000,
        surface = 0xFF0C0C10,
        button = 0xFF1A1A22,
        icon = 0xFFF5F5F5,
        textPrimary = 0xFFFFFFFF,
        textSecondary = 0xFF8E8E9A,
        border = 0xFF1F1F27,
        selection = 0xFF2A1426,
        folder = 0xFFFF4DA6,
        file = 0xFFA3A3B8,
    )

    fun tokensFor(preset: ThemePreset, isDark: Boolean): ThemeColorTokens {
        return when (preset) {
            ThemePreset.DARK_MINIMAL -> DarkMinimal
            ThemePreset.LIGHT_MINIMAL -> LightMinimal
            ThemePreset.NEON_PINK -> if (isDark) NeonPink else LightMinimal.copy(
                primary = 0xFFE6197D,
                secondary = 0xFFFF4DA6,
                accent = 0xFFFF2E93,
                button = 0xFFE6197D,
                selection = 0xFFFCE7F3,
                folder = 0xFFE6197D,
                border = 0xFFFBCFE8,
            )
            ThemePreset.AMOLED_BLACK -> AmoledBlack
            ThemePreset.MATERIAL_DYNAMIC -> if (isDark) DarkMinimal else LightMinimal
            ThemePreset.CUSTOM -> if (isDark) NeonPink else LightMinimal
        }
    }

    fun recommendedModeFor(preset: ThemePreset): ThemeMode {
        return when (preset) {
            ThemePreset.DARK_MINIMAL,
            ThemePreset.NEON_PINK,
            ThemePreset.AMOLED_BLACK -> ThemeMode.DARK
            ThemePreset.LIGHT_MINIMAL -> ThemeMode.LIGHT
            ThemePreset.MATERIAL_DYNAMIC,
            ThemePreset.CUSTOM -> ThemeMode.SYSTEM
        }
    }

    val QuickPaletteSwatches: List<Long> = listOf(
        0xFFFF2E93, // Neon Pink
        0xFFFF4DA6, // Soft Neon Rose
        0xFF38BDF8, // Sky Cyan
        0xFF2563EB, // Cobalt Blue
        0xFF10B981, // Emerald
        0xFFF59E0B, // Amber
        0xFF8B5CF6, // Violet
        0xFFEF4444, // Coral Red
        0xFFFFFFFF, // Pure White
        0xFFF7F8FA, // Crisp Light Gray
        0xFF141821, // Slate Surface
        0xFF09090F, // Obsidian Dark
        0xFF000000, // Pure AMOLED Black
    )

    fun applyIntensity(argb: Long, intensity: Float): Color {
        val color = Color(argb)
        if (intensity == 1.0f) return color
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(color.toArgb(), hsv)
        hsv[1] = (hsv[1] * intensity).coerceIn(0f, 1f)
        return Color(android.graphics.Color.HSVToColor((color.alpha * 255).toInt(), hsv))
    }

    fun formatHex(argb: Long): String {
        val rgb = argb and 0xFFFFFFL
        return String.format("#%06X", rgb)
    }

    fun parseHex(input: String): Long? {
        val clean = input.trim().removePrefix("#")
        if (clean.length != 6 && clean.length != 8) return null
        return runCatching {
            val parsed = clean.toLong(16)
            if (clean.length == 6) (0xFF000000L or parsed) else parsed
        }.getOrNull()
    }
}
