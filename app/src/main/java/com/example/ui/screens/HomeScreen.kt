package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ComplaintEntity
import com.example.data.model.SipanduPresets
import com.example.security.SecurityGuard
import com.example.ui.components.StatusBadge
import com.example.ui.components.UrgencyBadge
import com.example.ui.components.getCategoryIcon
import com.example.ui.viewmodel.AppScreen

data class ServiceHighlightItem(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

data class SuperAppServiceItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val slaInfo: String,
    val icon: ImageVector,
    val iconColor: Color,
    val bgColor: Color,
    val badge: String? = null,
    val actionLabel: String,
    val highlights: List<ServiceHighlightItem>,
    val onClick: () -> Unit
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    complaints: List<ComplaintEntity>,
    onNavigate: (AppScreen) -> Unit,
    onSelectComplaint: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onPrefillComplaint: (category: String, location: String?, title: String?) -> Unit = { cat, _, _ ->
        onSelectCategory(cat)
        onNavigate(AppScreen.CREATE_COMPLAINT)
    },
    isSyncingFeed: Boolean = false,
    syncStatusMessage: String? = null,
    onRefreshFeed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedServiceId by remember { mutableStateOf<String?>(null) }
    var expandedTicketCode by remember { mutableStateOf<String?>(null) }

    val totalCount = complaints.size
    val resolvedCount = complaints.count { it.status.contains("Selesai", ignoreCase = true) }
    val inProgressCount = complaints.count {
        it.status.contains("Diproses", ignoreCase = true) ||
            it.status.contains("Diteruskan", ignoreCase = true)
    }
    val latestComplaint = complaints.firstOrNull()

    fun dial119() {
        SecurityGuard.validateExternalUrl("tel:119").fold(
            onSuccess = { safeUri ->
                try {
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse(safeUri)))
                } catch (_: ActivityNotFoundException) {
                    Toast.makeText(context, "Aplikasi telepon tidak ditemukan.", Toast.LENGTH_SHORT).show()
                }
            },
            onFailure = { err ->
                Toast.makeText(context, err.message ?: "Tautan diblokir.", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // 8-Service Interactive Grid Items (Grab/Gojek Flexbox Style with animated detail panels)
    val serviceItems = listOf(
        SuperAppServiceItem(
            id = "layanan_medis",
            title = "Layanan Medis",
            subtitle = "Dokter, Perawat & IGD",
            description = "Sampaikan keluhan atau apresiasi terkait pelayanan dokter spesialis, perawat bangsal, maupun penanganan cepat di IGD RSUD Aeramo.",
            slaInfo = "Respon Petugas ≤ 24 Jam",
            icon = Icons.Default.MedicalServices,
            iconColor = Color(0xFF0D9488),
            bgColor = Color(0xFFCCFBF1),
            badge = "UTAMA",
            actionLabel = "Buat Aduan Medis",
            highlights = listOf(
                ServiceHighlightItem("Jadwal Dokter & Poli", Icons.Default.Schedule) {
                    onPrefillComplaint("Pelayanan", "Poliklinik Rawat Jalan", "Jadwal Dokter & Antrian Poli")
                },
                ServiceHighlightItem("Pelayanan Perawat", Icons.Default.HealthAndSafety) {
                    onPrefillComplaint("Pelayanan", "Bangsal Anggrek", "Pelayanan Perawat Ruangan")
                },
                ServiceHighlightItem("Penanganan IGD", Icons.Default.Emergency) {
                    onPrefillComplaint("Pelayanan", "IGD", "Kecepatan Penanganan IGD")
                }
            ),
            onClick = { onPrefillComplaint("Pelayanan", "Poliklinik Rawat Jalan", null) }
        ),
        SuperAppServiceItem(
            id = "apotek_obat",
            title = "Apotek & Obat",
            subtitle = "Farmasi & Resep Pasien",
            description = "Laporkan antrian farmasi yang terlalu lama, kekosongan stok obat resep, atau kendala informasi aturan minum obat.",
            slaInfo = "Verifikasi Unit Farmasi",
            icon = Icons.Default.Medication,
            iconColor = Color(0xFF0284C7),
            bgColor = Color(0xFFE0F2FE),
            actionLabel = "Lapor Kendala Obat",
            highlights = listOf(
                ServiceHighlightItem("Antrian Farmasi", Icons.Default.HourglassTop) {
                    onPrefillComplaint("Pelayanan", "Apotek", "Antrian Pengambilan Obat di Apotek")
                },
                ServiceHighlightItem("Ketersediaan Obat", Icons.Default.LocalPharmacy) {
                    onPrefillComplaint("Pelayanan", "Apotek", "Kekosongan Obat Resep")
                },
                ServiceHighlightItem("Informasi Obat", Icons.Default.Info) {
                    onPrefillComplaint("Pelayanan", "Apotek", "Penjelasan Dosis & Aturan Pakai")
                }
            ),
            onClick = { onPrefillComplaint("Pelayanan", "Apotek", null) }
        ),
        SuperAppServiceItem(
            id = "fasilitas_kamar",
            title = "Fasilitas Kamar",
            subtitle = "Sarana, Kebersihan & AC",
            description = "Bantu kami menjaga kenyamanan RSUD dengan melaporkan kerusakan AC, kebersihan kamar mandi, kebisingan, atau kendala area parkir.",
            slaInfo = "Tindak Lanjut IPSRS ≤ 48 Jam",
            icon = Icons.Default.Domain,
            iconColor = Color(0xFFD97706),
            bgColor = Color(0xFFFEF3C7),
            actionLabel = "Lapor Fasilitas",
            highlights = listOf(
                ServiceHighlightItem("Kebersihan & AC", Icons.Default.CleaningServices) {
                    onPrefillComplaint("Fasilitas Gedung", "Bangsal Anggrek", "Kebersihan Kamar & Suhu AC")
                },
                ServiceHighlightItem("Ruang Rawat Inap", Icons.Default.Hotel) {
                    onPrefillComplaint("Fasilitas Gedung", "Bangsal Cemara", "Kelengkapan Fasilitas Kamar Rawat")
                },
                ServiceHighlightItem("Parkir & Gedung", Icons.Default.LocalParking) {
                    onPrefillComplaint("Fasilitas Gedung", "Poliklinik Rawat Jalan", "Sarana Parkir & Akses Gedung")
                }
            ),
            onClick = { onPrefillComplaint("Fasilitas Gedung", "Bangsal Anggrek", null) }
        ),
        SuperAppServiceItem(
            id = "loket_bpjs",
            title = "Loket & BPJS",
            subtitle = "Pendaftaran, JKN & Kasir",
            description = "Ajukan pengaduan seputar antrian loket pendaftaran, verifikasi rujukan BPJS Kesehatan, maupun kejelasan rincian biaya administrasi.",
            slaInfo = "Prioritas Administrasi JKN",
            icon = Icons.Default.Assignment,
            iconColor = Color(0xFF7C3AED),
            bgColor = Color(0xFFEDE9FE),
            badge = "BPJS",
            actionLabel = "Lapor Kendala Loket",
            highlights = listOf(
                ServiceHighlightItem("Antrian Loket", Icons.Default.ConfirmationNumber) {
                    onPrefillComplaint("Pelayanan", "Pendaftaran", "Antrian Panjang di Loket Pendaftaran")
                },
                ServiceHighlightItem("Verifikasi BPJS", Icons.Default.Verified) {
                    onPrefillComplaint("Pelayanan", "Pendaftaran", "Kendala Verifikasi Rujukan BPJS")
                },
                ServiceHighlightItem("Transparansi Biaya", Icons.Default.Payments) {
                    onPrefillComplaint("Pelayanan", "Pendaftaran", "Kejelasan Tarif & Administrasi")
                }
            ),
            onClick = { onPrefillComplaint("Pelayanan", "Pendaftaran", null) }
        ),
        SuperAppServiceItem(
            id = "lacak_tiket",
            title = "Lacak Tiket",
            subtitle = "Pantau Status & Balasan",
            description = "Masukkan nomor tiket pengaduan Anda untuk memantau progres verifikasi unit, membaca tanggapan resmi petugas, serta memberi rating.",
            slaInfo = "Sinkronisasi Real-Time",
            icon = Icons.Default.Search,
            iconColor = Color(0xFF059669),
            bgColor = Color(0xFFD1FAE5),
            actionLabel = "Buka Pelacakan Tiket",
            highlights = listOf(
                ServiceHighlightItem("Status Real-Time", Icons.Default.TrackChanges) {
                    onNavigate(AppScreen.TRACK_TICKET)
                },
                ServiceHighlightItem("Jawaban Resmi", Icons.Default.VerifiedUser) {
                    onNavigate(AppScreen.TRACK_TICKET)
                },
                ServiceHighlightItem("Balas Diskusi", Icons.Default.Chat) {
                    onNavigate(AppScreen.TRACK_TICKET)
                }
            ),
            onClick = { onNavigate(AppScreen.TRACK_TICKET) }
        ),
        SuperAppServiceItem(
            id = "hotline_119",
            title = "Hotline 119",
            subtitle = "Gawat Darurat & Ambulans",
            description = "Layanan panggilan cepat darurat medis RSUD Aeramo & PSC 119 untuk kebutuhan ambulans, evakuasi, atau kondisi gawat darurat.",
            slaInfo = "Siaga 24 Jam Nonstop",
            icon = Icons.Default.Call,
            iconColor = Color(0xFFDC2626),
            bgColor = Color(0xFFFEE2E2),
            badge = "24 JAM",
            actionLabel = "Hubungi 119 Sekarang",
            highlights = listOf(
                ServiceHighlightItem("IGD Gawat Darurat", Icons.Default.LocalHospital) {
                    dial119()
                },
                ServiceHighlightItem("Ambulans Rujukan", Icons.Default.LocalShipping) {
                    onPrefillComplaint("Mobilisasi", "IGD", "Permintaan / Respon Ambulans")
                },
                ServiceHighlightItem("Respon 24 Jam", Icons.Default.AccessTime) {
                    dial119()
                }
            ),
            onClick = { dial119() }
        ),
        SuperAppServiceItem(
            id = "evaluasi_arsip",
            title = "Evaluasi Arsip",
            subtitle = "Statistik & Kinerja Mutu",
            description = "Lihat grafik transparansi penanganan pengaduan bulanan, kategori terbanyak, serta tingkat penyelesaian masalah di RSUD Aeramo.",
            slaInfo = "Data Transparansi Publik",
            icon = Icons.Default.BarChart,
            iconColor = Color(0xFF4F46E5),
            bgColor = Color(0xFFEEF2FF),
            actionLabel = "Buka Dashboard Evaluasi",
            highlights = listOf(
                ServiceHighlightItem("Grafik Bulanan", Icons.Default.TrendingUp) {
                    onNavigate(AppScreen.DASHBOARD_EVALUASI)
                },
                ServiceHighlightItem("Rekap Kategori", Icons.Default.PieChart) {
                    onNavigate(AppScreen.DASHBOARD_EVALUASI)
                },
                ServiceHighlightItem("Arsip Terpadu", Icons.Default.Assessment) {
                    onNavigate(AppScreen.MY_COMPLAINTS)
                }
            ),
            onClick = { onNavigate(AppScreen.DASHBOARD_EVALUASI) }
        ),
        SuperAppServiceItem(
            id = "maklumat_sop",
            title = "Maklumat SOP",
            subtitle = "Standar Layanan & Kontak",
            description = "Pelajari janji pelayanan, standar waktu penyelesaian (SLA) berdasarkan tingkat urgensi, serta kontak resmi Humas RSUD Aeramo.",
            slaInfo = "Pedoman Resmi Pasien",
            icon = Icons.Default.Info,
            iconColor = Color(0xFF0891B2),
            bgColor = Color(0xFFCFFAFE),
            actionLabel = "Lihat Maklumat & SOP",
            highlights = listOf(
                ServiceHighlightItem("Standar SLA", Icons.Default.Speed) {
                    onNavigate(AppScreen.HOSPITAL_INFO)
                },
                ServiceHighlightItem("Janji Layanan", Icons.Default.Verified) {
                    onNavigate(AppScreen.HOSPITAL_INFO)
                },
                ServiceHighlightItem("Kontak Humas", Icons.Default.SupportAgent) {
                    onNavigate(AppScreen.HOSPITAL_INFO)
                }
            ),
            onClick = { onNavigate(AppScreen.HOSPITAL_INFO) }
        )
    )

    val selectedService = serviceItems.find { it.id == selectedServiceId }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // 1. Top Search Bar & Hospital Brand Header (Gojek / Grab Style)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "RSUD AERAMO",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFDCFCE7)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF16A34A))
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "24 Jam",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF15803D)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Kabupaten Nagekeo • Portal Aspirasi Pasien",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Live Google Sheet sync pill button
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(enabled = !isSyncingFeed) { onRefreshFeed() }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            if (isSyncingFeed) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Sync,
                                    contentDescription = "Sinkron Sheet",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isSyncingFeed) "Sync..." else "Live",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Modern Search Pill Bar (Grab / Gojek Style)
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onNavigate(AppScreen.MY_COMPLAINTS) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Cari",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Cari pengaduan, ruangan, dokter, topik...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 2. "Gopay / GrabPay" Style Hospital Status & Wallet Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left column: Info Status
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF10B981))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "LAYANAN DIGITAL",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = 0.5.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "$totalCount Aduan Masuk",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$resolvedCount Selesai • $inProgressCount Diproses",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = Color(0xFF10B981),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Right column: Interactive Quick Action Buttons
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        QuickActionPill(
                            icon = Icons.Default.NoteAdd,
                            label = "Lapor",
                            badgeColor = MaterialTheme.colorScheme.primary,
                            onClick = { onNavigate(AppScreen.CREATE_COMPLAINT) }
                        )
                        QuickActionPill(
                            icon = Icons.Default.Search,
                            label = "Lacak",
                            badgeColor = Color(0xFF059669),
                            onClick = { onNavigate(AppScreen.TRACK_TICKET) }
                        )
                        QuickActionPill(
                            icon = Icons.Default.Call,
                            label = "119",
                            badgeColor = Color(0xFFDC2626),
                            onClick = { dial119() }
                        )
                    }
                }
            }
        }

        // 3. The Iconic Interactive Grab / Gojek 8-Service Flexbox Grid + Animated Detail Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Layanan Rumah Sakit & Aspirasi",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TouchApp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (selectedService == null) {
                                        "Ketuk ikon menu untuk melihat detail interaktif"
                                    } else {
                                        "Menampilkan detail: ${selectedService.title}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = "Riwayat Saya",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onNavigate(AppScreen.MY_COMPLAINTS) }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 4 Columns x 2 Rows Interactive Flexbox Grid
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        maxItemsInEachRow = 4
                    ) {
                        serviceItems.forEach { item ->
                            InteractiveServiceGridItem(
                                item = item,
                                isSelected = selectedServiceId == item.id,
                                onToggleSelect = {
                                    selectedServiceId = if (selectedServiceId == item.id) null else item.id
                                }
                            )
                        }
                    }

                    // Smooth Animated Service Detail Panel when an icon is clicked
                    AnimatedVisibility(
                        visible = selectedService != null,
                        enter = expandVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) + fadeIn(animationSpec = tween(220)),
                        exit = shrinkVertically(
                            animationSpec = tween(200)
                        ) + fadeOut(animationSpec = tween(160))
                    ) {
                        selectedService?.let { active ->
                            AnimatedContent(
                                targetState = active,
                                transitionSpec = {
                                    (fadeIn(tween(220)) +
                                        slideInVertically(
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMedium
                                            )
                                        ) { it / 6 } +
                                        scaleIn(initialScale = 0.96f, animationSpec = tween(220)))
                                        .togetherWith(
                                            fadeOut(tween(150)) + scaleOut(targetScale = 0.96f, animationSpec = tween(150))
                                        )
                                },
                                label = "service_detail_transition"
                            ) { service ->
                                ServiceInteractiveDetailCard(
                                    service = service,
                                    onClose = { selectedServiceId = null }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Active Order / Ongoing Ticket Card (Like Grab's Ongoing Delivery/Ride Tracker)
        if (latestComplaint != null) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text(
                        text = "Aduan Publik Paling Terkini",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectComplaint(latestComplaint.ticketNumber)
                                onNavigate(AppScreen.COMPLAINT_DETAIL)
                            }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF059669))
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = latestComplaint.ticketNumber,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                StatusBadge(status = latestComplaint.status)
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = latestComplaint.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = latestComplaint.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = latestComplaint.location,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Pantau Status",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Video Panduan & Maklumat Banner (Gojek / Grab Promo Cards)
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF0B4F6C),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            SecurityGuard.validateExternalUrl(SipanduPresets.VIDEO_PANDUAN_URL).fold(
                                onSuccess = { safeUri ->
                                    try {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeUri)))
                                    } catch (_: ActivityNotFoundException) {
                                        Toast.makeText(context, "Browser tidak ditemukan.", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onFailure = { err ->
                                    Toast.makeText(context, err.message ?: "Tautan tidak valid.", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0x33FFFFFF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayCircleFilled,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Video Panduan SIPANDU",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Pelajari alur penyampaian keluhan dan tindak lanjut tim RSUD",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE2E8F0)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // 6. Recent Public Feed
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Transparansi Pengaduan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Matriks kode berbeda warna • Ketuk sel untuk detail",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = { onNavigate(AppScreen.MY_COMPLAINTS) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Text("Riwayat Saya", style = MaterialTheme.typography.labelSmall)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        if (complaints.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Belum ada pengaduan di sistem",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Ketuk 'Buat Aduan' untuk menyampaikan aspirasi atau keluhan layanan pertama Anda.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            item {
                val matrixItems = complaints.take(6)
                val matrixAccents = listOf(
                    Color(0xFF06B6D4), // Cyan
                    Color(0xFF6366F1), // Indigo
                    Color(0xFF10B981), // Emerald
                    Color(0xFFF59E0B), // Amber
                    Color(0xFFA855F7), // Violet
                    Color(0xFFF43F5E)  // Rose
                )
                val rows = matrixItems.chunked(2)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .testTag("transparency_matrix_table"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Matrix Table Header Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                                        )
                                    )
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.ConfirmationNumber,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "TABEL MATRIKS KODE ADUAN",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.6.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "${matrixItems.size} Kode",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        )

                        // Matrix Grid Rows (2 Columns x N Rows)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rows.forEachIndexed { rowIndex, rowPair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowPair.forEachIndexed { colIndex, complaint ->
                                        val globalIndex = rowIndex * 2 + colIndex
                                        val accentColor = matrixAccents[globalIndex % matrixAccents.size]
                                        val isSelected = expandedTicketCode == complaint.ticketNumber

                                        MatrixTicketCell(
                                            complaint = complaint,
                                            cellIndex = globalIndex + 1,
                                            accentColor = accentColor,
                                            isSelected = isSelected,
                                            onClick = {
                                                expandedTicketCode = if (isSelected) null else complaint.ticketNumber
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (rowPair.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }

                                val selectedInThisRow = rowPair.indexOfFirst {
                                    it.ticketNumber == expandedTicketCode
                                }
                                val activeComplaint = if (selectedInThisRow >= 0) rowPair[selectedInThisRow] else null
                                val activeAccent = if (selectedInThisRow >= 0) {
                                    matrixAccents[(rowIndex * 2 + selectedInThisRow) % matrixAccents.size]
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }

                                AnimatedVisibility(
                                    visible = activeComplaint != null,
                                    enter = expandVertically(
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioLowBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    ) + fadeIn(animationSpec = tween(220)),
                                    exit = shrinkVertically(animationSpec = tween(180)) + fadeOut(tween(150))
                                ) {
                                    activeComplaint?.let { detailItem ->
                                        AnimatedContent(
                                            targetState = detailItem,
                                            transitionSpec = {
                                                (fadeIn(tween(200)) + scaleIn(initialScale = 0.97f, animationSpec = tween(200)))
                                                    .togetherWith(fadeOut(tween(140)))
                                            },
                                            label = "matrix_row_detail"
                                        ) { item ->
                                            MatrixTicketExpandedDetailCard(
                                                complaint = item,
                                                accentColor = activeAccent,
                                                onClose = { expandedTicketCode = null },
                                                onOpenFullDetail = {
                                                    onSelectComplaint(item.ticketNumber)
                                                    onNavigate(AppScreen.COMPLAINT_DETAIL)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatrixTicketCell(
    complaint: ComplaintEntity,
    cellIndex: Int,
    accentColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.95f
            isSelected -> 1.02f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "matrix_cell_scale"
    )
    val chevronRotation by animateFloatAsState(
        targetValue = if (isSelected) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "matrix_chevron"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) accentColor.copy(alpha = 0.24f) else accentColor.copy(alpha = 0.11f),
        animationSpec = tween(200),
        label = "matrix_cell_bg"
    )

    val shortStatus = when {
        complaint.status.contains("Selesai", ignoreCase = true) -> "Selesai"
        complaint.status.contains("Diproses", ignoreCase = true) -> "Diproses"
        complaint.status.contains("Diteruskan", ignoreCase = true) -> "Diteruskan"
        complaint.status.contains("Ditolak", ignoreCase = true) ||
            complaint.status.contains("Tidak Memenuhi", ignoreCase = true) -> "Ditolak"
        else -> "Menunggu"
    }

    val statusDotColor = when (shortStatus) {
        "Selesai" -> Color(0xFF10B981)
        "Diproses", "Diteruskan" -> Color(0xFF3B82F6)
        "Ditolak" -> Color(0xFFEF4444)
        else -> Color(0xFFF59E0B)
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(
            width = if (isSelected) 1.8.dp else 1.dp,
            color = if (isSelected) accentColor else accentColor.copy(alpha = 0.42f)
        ),
        shadowElevation = if (isSelected) 4.dp else 0.dp,
        modifier = modifier
            .scale(scale)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onClick() }
            .testTag("complaint_item_${complaint.ticketNumber}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Color accent top strip for each matrix cell
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(accentColor)
            )

            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = accentColor.copy(alpha = if (isSelected) 1f else 0.2f)
                    ) {
                        Text(
                            text = "#$cellIndex",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) Color.White else accentColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(statusDotColor)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = shortStatus,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = if (isSelected) "Tutup detail" else "Lihat detail",
                            tint = accentColor,
                            modifier = Modifier
                                .size(16.dp)
                                .graphicsLayer { rotationZ = chevronRotation }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(7.dp))

                Text(
                    text = complaint.ticketNumber,
                    style = MaterialTheme.typography.labelMedium,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MatrixTicketExpandedDetailCard(
    complaint: ComplaintEntity,
    accentColor: Color,
    onClose: () -> Unit,
    onOpenFullDetail: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.3.dp, accentColor.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("complaint_detail_expanded_${complaint.ticketNumber}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(accentColor.copy(alpha = 0.14f))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accentColor
                    ) {
                        Text(
                            text = complaint.ticketNumber,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusBadge(status = complaint.status)
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tutup detail",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = complaint.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = complaint.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )

                if (complaint.officialResponse.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = accentColor.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Tanggapan RSUD:",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = complaint.officialResponse,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = getCategoryIcon(complaint.category),
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${complaint.category} • ${complaint.location}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    UrgencyBadge(urgency = complaint.urgency)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onOpenFullDetail,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_open_detail_${complaint.ticketNumber}")
                ) {
                    Text(
                        text = "Buka Lacak & Diskusi Lengkap",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun InteractiveServiceGridItem(
    item: SuperAppServiceItem,
    isSelected: Boolean,
    onToggleSelect: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val boxScale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.90f
            isSelected -> 1.08f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "grid_item_scale"
    )

    val iconRotation by animateFloatAsState(
        targetValue = if (isSelected) -6f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "grid_icon_rotation"
    )

    val containerBg by animateColorAsState(
        targetValue = if (isSelected) item.iconColor else item.bgColor,
        animationSpec = tween(220),
        label = "grid_bg_color"
    )

    val iconTint by animateColorAsState(
        targetValue = if (isSelected) Color.White else item.iconColor,
        animationSpec = tween(220),
        label = "grid_icon_tint"
    )

    val borderWidth by animateDpAsState(
        targetValue = if (isSelected) 2.dp else 0.dp,
        animationSpec = tween(200),
        label = "grid_border_width"
    )

    Box(
        modifier = Modifier
            .width(74.dp)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onToggleSelect() }
            .testTag("service_menu_${item.id}"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier.scale(boxScale)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = containerBg,
                    shadowElevation = if (isSelected) 6.dp else 1.dp,
                    modifier = Modifier
                        .size(54.dp)
                        .then(
                            if (borderWidth > 0.dp) {
                                Modifier.border(
                                    width = borderWidth,
                                    color = item.bgColor,
                                    shape = RoundedCornerShape(18.dp)
                                )
                            } else {
                                Modifier
                            }
                        )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            tint = iconTint,
                            modifier = Modifier
                                .size(26.dp)
                                .graphicsLayer { rotationZ = iconRotation }
                        )
                    }
                }

                // Badge overlay (like Gojek "UTAMA", "BPJS", "24 JAM")
                if (item.badge != null) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (item.badge == "24 JAM") Color(0xFFDC2626) else item.iconColor,
                        border = BorderStroke(1.dp, Color.White),
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Text(
                            text = item.badge,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = item.title,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = if (isSelected) item.iconColor else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Active pill indicator below selected icon
            AnimatedVisibility(
                visible = isSelected,
                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                exit = scaleOut() + fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .width(20.dp)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(item.iconColor)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ServiceInteractiveDetailCard(
    service: SuperAppServiceItem,
    onClose: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.2.dp, service.iconColor.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
            .testTag("service_detail_card_${service.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Gradient Header Strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                service.iconColor.copy(alpha = 0.16f),
                                service.bgColor.copy(alpha = 0.45f)
                            )
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = service.iconColor,
                        shadowElevation = 3.dp,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = service.icon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = service.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = service.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = service.iconColor
                        )
                    }

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("btn_close_service_detail")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup Detail Layanan",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(14.dp)) {
                // SLA Chip
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = service.bgColor
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(service.iconColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = service.slaInfo,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = service.iconColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = service.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = service.iconColor.copy(alpha = 0.15f))
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Pilih Topik Cepat:",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Interactive Highlight Sub-topic Chips with Icons
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    service.highlights.forEach { highlight ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, service.iconColor.copy(alpha = 0.28f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { highlight.onClick() }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Icon(
                                    imageVector = highlight.icon,
                                    contentDescription = highlight.label,
                                    tint = service.iconColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = highlight.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Primary Action Button
                Button(
                    onClick = service.onClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = service.iconColor,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_service_action_${service.id}")
                ) {
                    Icon(
                        imageVector = service.icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = service.actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun QuickActionPill(
    icon: ImageVector,
    label: String,
    badgeColor: Color = Color(0xFF0B4F6C),
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "quick_pill_scale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .scale(scale)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(badgeColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = badgeColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 11.sp
        )
    }
}
