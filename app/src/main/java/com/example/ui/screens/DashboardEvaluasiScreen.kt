package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DashboardStats
import com.example.data.model.PivotRow

@Composable
fun DashboardEvaluasiScreen(
    stats: DashboardStats,
    pivotRows: List<PivotRow>,
    grandPivot: PivotRow,
    onSyncData: ((Boolean, String) -> Unit) -> Unit,
    onRunAutomation: ((Int, Int) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isSyncing by remember { mutableStateOf(false) }

    val colorScheme = MaterialTheme.colorScheme

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_evaluasi_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Automation & Policy Banner (Kebijakan Pengelolaan Otomatis)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Kebijakan Pengelolaan Otomatis:",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface
                            )
                            Text(
                                text = "Pengaduan berstatus dijawab otomatis masuk arsip setelah 14 hari, dan dihapus permanen setelah 6 tahun.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                onRunAutomation { archived, deleted ->
                                    Toast.makeText(
                                        context,
                                        "Otomatisasi selesai: $archived aduan diarsipkan, $deleted arsip lama dibersihkan.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorScheme.primary,
                                contentColor = colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_run_automation")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Jalankan Otomatisasi", style = MaterialTheme.typography.labelSmall)
                        }

                        OutlinedButton(
                            onClick = {
                                if (!isSyncing) {
                                    isSyncing = true
                                    onSyncData { _, msg ->
                                        isSyncing = false
                                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            enabled = !isSyncing,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_sync_data")
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Menyinkronkan...", style = MaterialTheme.typography.labelSmall)
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Sync,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sinkronkan Data", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        // 3 Stats Summary Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryStatCard(
                    title = "TOTAL ARSIP PENGADUAN",
                    value = "${stats.total}",
                    icon = Icons.Default.Folder,
                    accentColor = colorScheme.primary,
                    iconBgColor = colorScheme.primaryContainer
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        SummaryStatCard(
                            title = "TRIWULAN TERTINGGI",
                            value = stats.triwulanTertinggi,
                            icon = Icons.Default.TrendingUp,
                            accentColor = Color(0xFF10B981),
                            iconBgColor = Color(0xFF10B981).copy(alpha = 0.14f)
                        )
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        SummaryStatCard(
                            title = "BULAN TERTINGGI",
                            value = stats.bulanTertinggi,
                            icon = Icons.Default.CalendarMonth,
                            accentColor = Color(0xFFA855F7),
                            iconBgColor = Color(0xFFA855F7).copy(alpha = 0.14f)
                        )
                    }
                }
            }
        }

        // Ringkasan Analitik Pivot Table
        item {
            ElevatedCard(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colorScheme.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ringkasan Analitik (Pivot Table)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface
                            )
                            Text(
                                text = "Distribusi jumlah pengaduan berdasarkan kategori & triwulan",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "Matriks Q1-Q4",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Horizontal Scrollable Table
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                            .horizontalScroll(rememberScrollState())
                    ) {
                        Column {
                            // Header Row
                            Row(
                                modifier = Modifier
                                    .background(colorScheme.surfaceVariant)
                                    .padding(vertical = 10.dp, horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Jenis / Kategori Aduan",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurfaceVariant,
                                    modifier = Modifier.width(180.dp)
                                )
                                Text("Q1", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.width(50.dp))
                                Text("Q2", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.width(50.dp))
                                Text("Q3", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.width(50.dp))
                                Text("Q4", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.width(50.dp))
                                Text("Total", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = colorScheme.primary, modifier = Modifier.width(60.dp))
                            }

                            // Data Rows
                            pivotRows.forEach { row ->
                                Row(
                                    modifier = Modifier
                                        .padding(vertical = 10.dp, horizontal = 12.dp)
                                        .border(0.5.dp, colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = row.kategori,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorScheme.onSurface,
                                        modifier = Modifier.width(180.dp)
                                    )
                                    Text("${row.q1}", style = MaterialTheme.typography.bodySmall, color = colorScheme.onSurface, textAlign = TextAlign.Center, modifier = Modifier.width(50.dp))
                                    Text("${row.q2}", style = MaterialTheme.typography.bodySmall, color = colorScheme.onSurface, textAlign = TextAlign.Center, modifier = Modifier.width(50.dp))
                                    Text("${row.q3}", style = MaterialTheme.typography.bodySmall, color = colorScheme.onSurface, textAlign = TextAlign.Center, modifier = Modifier.width(50.dp))
                                    Text("${row.q4}", style = MaterialTheme.typography.bodySmall, color = colorScheme.onSurface, textAlign = TextAlign.Center, modifier = Modifier.width(50.dp))
                                    Text(
                                        text = "${row.total}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = colorScheme.primary,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.width(60.dp)
                                    )
                                }
                            }

                            // Grand Total Row
                            Row(
                                modifier = Modifier
                                    .background(colorScheme.primaryContainer.copy(alpha = 0.65f))
                                    .padding(vertical = 10.dp, horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "TOTAL KESELURUHAN",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colorScheme.onPrimaryContainer,
                                    modifier = Modifier.width(180.dp)
                                )
                                Text("${grandPivot.q1}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = colorScheme.onPrimaryContainer, textAlign = TextAlign.Center, modifier = Modifier.width(50.dp))
                                Text("${grandPivot.q2}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = colorScheme.onPrimaryContainer, textAlign = TextAlign.Center, modifier = Modifier.width(50.dp))
                                Text("${grandPivot.q3}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = colorScheme.onPrimaryContainer, textAlign = TextAlign.Center, modifier = Modifier.width(50.dp))
                                Text("${grandPivot.q4}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = colorScheme.onPrimaryContainer, textAlign = TextAlign.Center, modifier = Modifier.width(50.dp))
                                Text(
                                    text = "${grandPivot.total}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colorScheme.primary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.width(60.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // ANALITIK GRAFIK & EVALUASI
        item {
            ElevatedCard(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colorScheme.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = null,
                            tint = colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Statistik Tren Bulanan (Jan - Des)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val maxMonthVal = (stats.bulanan.values.maxOrNull() ?: 1).coerceAtLeast(1)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        stats.bulanan.forEach { (bulan, count) ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                if (count > 0) {
                                    Text(
                                        text = "$count",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                }
                                val barHeight = ((count.toFloat() / maxMonthVal.toFloat()) * 85).dp.coerceAtLeast(4.dp)
                                Box(
                                    modifier = Modifier
                                        .width(14.dp)
                                        .height(barHeight)
                                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                        .background(if (count > 0) colorScheme.primary else colorScheme.surfaceVariant)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = bulan,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 8.5.sp,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Distribusi Triwulan & Kategori Breakdown
        item {
            ElevatedCard(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colorScheme.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Distribusi Triwulanan (Q1 - Q4)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val qColors = listOf(
                        colorScheme.primary,
                        Color(0xFF10B981),
                        Color(0xFFF59E0B),
                        Color(0xFF8B5CF6)
                    )

                    stats.triwulan.entries.forEachIndexed { index, (qName, count) ->
                        val percent = if (stats.total > 0) (count.toFloat() / stats.total * 100).toInt() else 0
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = qName,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = "$count aduan ($percent%)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(colorScheme.surfaceVariant)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction = (percent.toFloat() / 100f).coerceIn(0f, 1f))
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(qColors[index % qColors.size])
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryStatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    iconBgColor: Color
) {
    val colorScheme = MaterialTheme.colorScheme
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurfaceVariant,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
