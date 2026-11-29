package com.example.data.model

data class DashboardStats(
    val total: Int = 0,
    val bulanan: Map<String, Int> = mapOf(
        "Jan" to 0, "Feb" to 0, "Mar" to 0, "Apr" to 0, "Mei" to 0, "Jun" to 0,
        "Jul" to 0, "Agu" to 0, "Sep" to 0, "Okt" to 0, "Nov" to 0, "Des" to 0
    ),
    val triwulan: Map<String, Int> = mapOf(
        "Q1" to 0, "Q2" to 0, "Q3" to 0, "Q4" to 0
    ),
    val tahunan: Map<String, Int> = emptyMap(),
    val kategori: Map<String, Int> = emptyMap(),
    val bulanTertinggi: String = "-",
    val triwulanTertinggi: String = "-"
)

data class PivotRow(
    val kategori: String,
    val q1: Int,
    val q2: Int,
    val q3: Int,
    val q4: Int,
    val total: Int
)

data class SeasonalBannerItem(
    val id: String,
    val tag: String,
    val title: String,
    val description: String,
    val actionText: String,
    val gradientColors: List<Long>,
    val targetMonth: Int? = null,
    val isAlwaysVisible: Boolean = false
)
