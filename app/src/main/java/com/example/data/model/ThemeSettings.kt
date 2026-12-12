package com.example.data.model

enum class AppThemeMode(val displayName: String) {
    SYSTEM("Ikuti Sistem"),
    LIGHT("Mode Terang"),
    DARK("Mode Gelap")
}

enum class ColorPaletteStyle(val displayName: String, val primaryColorHex: Long) {
    MEDICAL_TEAL("Medical Teal (Default)", 0xFF006874),
    ROYAL_BLUE("Royal Blue (Kemenkes)", 0xFF1D4ED8),
    EMERALD_GREEN("Emerald Green (Kesehatan)", 0xFF059669),
    SUNSET_ORANGE("Sunset Orange (Dinamis)", 0xFFEA580C),
    PURPLE_VIOLET("Purple Violet (Modern)", 0xFF7C3AED)
}
