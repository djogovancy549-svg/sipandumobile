package com.example.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.data.model.ColorPaletteStyle

fun getCustomColorScheme(palette: ColorPaletteStyle, darkTheme: Boolean): androidx.compose.material3.ColorScheme {
    return when (palette) {
        ColorPaletteStyle.MEDICAL_TEAL -> {
            if (darkTheme) {
                darkColorScheme(
                    primary = Color(0xFF4DD8EC),
                    onPrimary = Color(0xFF00363D),
                    primaryContainer = Color(0xFF004E58),
                    onPrimaryContainer = Color(0xFF97F0FF),
                    secondary = Color(0xFFB1CBD0),
                    secondaryContainer = Color(0xFF334B4F),
                    tertiary = Color(0xFFFFB95B),
                    tertiaryContainer = Color(0xFF6B4300),
                    background = Color(0xFF0F1415),
                    surface = Color(0xFF141A1B),
                    onBackground = Color(0xFFE1E3E4),
                    onSurface = Color(0xFFE1E3E4)
                )
            } else {
                lightColorScheme(
                    primary = Color(0xFF006874),
                    onPrimary = Color(0xFFFFFFFF),
                    primaryContainer = Color(0xFF97F0FF),
                    onPrimaryContainer = Color(0xFF001F24),
                    secondary = Color(0xFF4A6267),
                    secondaryContainer = Color(0xFFCCE8ED),
                    tertiary = Color(0xFFB57400),
                    tertiaryContainer = Color(0xFFFFDDB4),
                    background = Color(0xFFF7FAFA),
                    surface = Color(0xFFFFFFFF),
                    onBackground = Color(0xFF191C1D),
                    onSurface = Color(0xFF191C1D)
                )
            }
        }

        ColorPaletteStyle.ROYAL_BLUE -> {
            if (darkTheme) {
                darkColorScheme(
                    primary = Color(0xFF93C5FD),
                    onPrimary = Color(0xFF1E3A8A),
                    primaryContainer = Color(0xFF1D4ED8),
                    onPrimaryContainer = Color(0xFFDBEAFE),
                    secondary = Color(0xFFCBD5E1),
                    secondaryContainer = Color(0xFF334155),
                    tertiary = Color(0xFFFCA5A5),
                    tertiaryContainer = Color(0xFF7F1D1D),
                    background = Color(0xFF0F172A),
                    surface = Color(0xFF1E293B),
                    onBackground = Color(0xFFF1F5F9),
                    onSurface = Color(0xFFF1F5F9)
                )
            } else {
                lightColorScheme(
                    primary = Color(0xFF1D4ED8),
                    onPrimary = Color(0xFFFFFFFF),
                    primaryContainer = Color(0xFFDBEAFE),
                    onPrimaryContainer = Color(0xFF1E3A8A),
                    secondary = Color(0xFF475569),
                    secondaryContainer = Color(0xFFE2E8F0),
                    tertiary = Color(0xFFDC2626),
                    tertiaryContainer = Color(0xFFFEE2E2),
                    background = Color(0xFFF8FAFC),
                    surface = Color(0xFFFFFFFF),
                    onBackground = Color(0xFF0F172A),
                    onSurface = Color(0xFF0F172A)
                )
            }
        }

        ColorPaletteStyle.EMERALD_GREEN -> {
            if (darkTheme) {
                darkColorScheme(
                    primary = Color(0xFF6EE7B7),
                    onPrimary = Color(0xFF064E3B),
                    primaryContainer = Color(0xFF047857),
                    onPrimaryContainer = Color(0xFFA7F3D0),
                    secondary = Color(0xFFCBD5E1),
                    secondaryContainer = Color(0xFF334155),
                    tertiary = Color(0xFFFDE047),
                    tertiaryContainer = Color(0xFF713F12),
                    background = Color(0xFF064E3B).copy(alpha = 0.2f),
                    surface = Color(0xFF064E3B).copy(alpha = 0.35f),
                    onBackground = Color(0xFFECFDF5),
                    onSurface = Color(0xFFECFDF5)
                )
            } else {
                lightColorScheme(
                    primary = Color(0xFF059669),
                    onPrimary = Color(0xFFFFFFFF),
                    primaryContainer = Color(0xFFA7F3D0),
                    onPrimaryContainer = Color(0xFF064E3B),
                    secondary = Color(0xFF475569),
                    secondaryContainer = Color(0xFFE2E8F0),
                    tertiary = Color(0xFFD97706),
                    tertiaryContainer = Color(0xFFFEF3C7),
                    background = Color(0xFFF0FDF4),
                    surface = Color(0xFFFFFFFF),
                    onBackground = Color(0xFF064E3B),
                    onSurface = Color(0xFF064E3B)
                )
            }
        }

        ColorPaletteStyle.SUNSET_ORANGE -> {
            if (darkTheme) {
                darkColorScheme(
                    primary = Color(0xFFFDBA74),
                    onPrimary = Color(0xFF7C2D12),
                    primaryContainer = Color(0xFFC2410C),
                    onPrimaryContainer = Color(0xFFFFEDD5),
                    secondary = Color(0xFFCBD5E1),
                    secondaryContainer = Color(0xFF334155),
                    tertiary = Color(0xFF67E8F9),
                    tertiaryContainer = Color(0xFF164E63),
                    background = Color(0xFF1C1917),
                    surface = Color(0xFF292524),
                    onBackground = Color(0xFFFAFAF9),
                    onSurface = Color(0xFFFAFAF9)
                )
            } else {
                lightColorScheme(
                    primary = Color(0xFFEA580C),
                    onPrimary = Color(0xFFFFFFFF),
                    primaryContainer = Color(0xFFFFEDD5),
                    onPrimaryContainer = Color(0xFF7C2D12),
                    secondary = Color(0xFF57534E),
                    secondaryContainer = Color(0xFFE7E5E4),
                    tertiary = Color(0xFF0284C7),
                    tertiaryContainer = Color(0xFFE0F2FE),
                    background = Color(0xFFFFFBEB),
                    surface = Color(0xFFFFFFFF),
                    onBackground = Color(0xFF1C1917),
                    onSurface = Color(0xFF1C1917)
                )
            }
        }

ColorPaletteStyle.PURPLE_VIOLET -> {
            if (darkTheme) {
                darkColorScheme(
                    primary = Color(0xFFD8B4FE),
                    onPrimary = Color(0xFF3B0764),
                    primaryContainer = Color(0xFF7C3AED),
                    onPrimaryContainer = Color(0xFFF3E8FF),
                    secondary = Color(0xFFCBD5E1),
                    secondaryContainer = Color(0xFF334155),
                    tertiary = Color(0xFFF472B6),
                    tertiaryContainer = Color(0xFF831843),
                    background = Color(0xFF0F071F),
                    surface = Color(0xFF1A102F),
                    onBackground = Color(0xFFF3E8FF),
                    onSurface = Color(0xFFF3E8FF)
                )
            } else {
                lightColorScheme(
                    primary = Color(0xFF7C3AED),
                    onPrimary = Color(0xFFFFFFFF),
                    primaryContainer = Color(0xFFEDE9FE),
                    onPrimaryContainer = Color(0xFF3B0764),
                    secondary = Color(0xFF64748B),
                    secondaryContainer = Color(0xFFF1F5F9),
                    tertiary = Color(0xFFDB2777),
                    tertiaryContainer = Color(0xFFFCE7F3),
                    background = Color(0xFFFAF5FF),
                    surface = Color(0xFFFFFFFF),
                    onBackground = Color(0xFF3B0764),
                    onSurface = Color(0xFF3B0764)
                )
            }
        }
    }
}
