package com.waenhancer.ui.designsystem

import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Stable
data class WaexColors(
    val primary: Color,
    val primaryContainer: Color,
    val onPrimary: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceDim: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color,
    val error: Color,
    val errorContainer: Color,
    val onError: Color,
    val onErrorContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val isLight: Boolean
) {
    val isDark: Boolean get() = !isLight

    val onPrimaryContainer: Color get() = if (isLight) Color(0xFF13266B) else Color(0xFFDDE3FF)

    val success: Color get() = if (isLight) Color(0xFF0CA678) else Color(0xFF38D9A9)
    val onSuccess: Color get() = if (isLight) Color.White else Color(0xFF003828)
    val successContainer: Color get() = if (isLight) Color(0xFFD3F7EB) else Color(0xFF12382E)
    val onSuccessContainer: Color get() = if (isLight) Color(0xFF06402F) else Color(0xFFBDFCE8)

    val warning: Color get() = if (isLight) Color(0xFFD97706) else Color(0xFFFBBF24)
    val onWarning: Color get() = if (isLight) Color.White else Color(0xFF3E2400)
    val warningContainer: Color get() = if (isLight) Color(0xFFFEF3C7) else Color(0xFF422F0A)
    val onWarningContainer: Color get() = if (isLight) Color(0xFF452400) else Color(0xFFFEF3C7)
}

val lightColors = WaexColors(
    primary = Color(0xFF3B5BDB),
    primaryContainer = Color(0xFFE2E8FF),
    onPrimary = Color(0xFFFFFFFF),
    background = Color(0xFFF4F6FA),
    onBackground = Color(0xFF111622),
    surface = Color(0xFFF9FAFC),
    onSurface = Color(0xFF111622),
    surfaceDim = Color(0xFFE8ECF3),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFE8ECF3),
    surfaceContainerHigh = Color(0xFFDFE5EF),
    surfaceContainerHighest = Color(0xFFD4DCE8),
    onSurfaceVariant = Color(0xFF556075),
    outline = Color(0xFF7D889E),
    outlineVariant = Color(0xFFDCE2EC),
    error = Color(0xFFE03131),
    errorContainer = Color(0xFFFFE3E3),
    onError = Color(0xFFFFFFFF),
    onErrorContainer = Color(0xFF540D0D),
    secondary = Color(0xFF0CA678),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD3F7EB),
    onSecondaryContainer = Color(0xFF06402F),
    isLight = true
)

val darkColors = WaexColors(
    primary = Color(0xFF748FFC),
    primaryContainer = Color(0xFF1E2A4A),
    onPrimary = Color(0xFF08163A),
    background = Color(0xFF0B0D12),
    onBackground = Color(0xFFF1F4F9),
    surface = Color(0xFF10131A),
    onSurface = Color(0xFFF1F4F9),
    surfaceDim = Color(0xFF121620),
    surfaceContainerLow = Color(0xFF151923),
    surfaceContainer = Color(0xFF0E1118),
    surfaceContainerHigh = Color(0xFF1E2432),
    surfaceContainerHighest = Color(0xFF272E3F),
    onSurfaceVariant = Color(0xFF94A0B5),
    outline = Color(0xFF5E687C),
    outlineVariant = Color(0xFF232A3A),
    error = Color(0xFFFF6B6B),
    errorContainer = Color(0xFF3F181C),
    onError = Color(0xFF470808),
    onErrorContainer = Color(0xFFFFD8D8),
    secondary = Color(0xFF38D9A9),
    onSecondary = Color(0xFF003828),
    secondaryContainer = Color(0xFF12382E),
    onSecondaryContainer = Color(0xFFBDFCE8),
    isLight = false
)

val LocalWaexColors = staticCompositionLocalOf { lightColors }
