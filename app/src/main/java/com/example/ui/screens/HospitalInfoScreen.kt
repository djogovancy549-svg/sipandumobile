package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.security.SecurityGuard

private fun launchSafeExternalIntent(
    context: Context,
    action: String,
    rawUri: String
) {
    SecurityGuard.validateExternalUrl(rawUri).fold(
        onSuccess = { safeUri ->
            try {
                context.startActivity(Intent(action, Uri.parse(safeUri)))
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(context, "Aplikasi pendukung tidak ditemukan.", Toast.LENGTH_SHORT).show()
            }
        },
        onFailure = { err ->
            Toast.makeText(context, err.message ?: "Tautan diblokir demi keamanan.", Toast.LENGTH_SHORT).show()
        }
    )
}

@Composable
fun HospitalInfoScreen(
    onOpenSecurityCenter: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("hospital_info_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hospital Maklumat Banner
        item {
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.img_feedback_guide),
                        contentDescription = "Pedoman Pasien RSUD",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Maklumat Pelayanan Pengaduan RSUD",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "\"Dengan ini, kami pimpinan dan segenap pegawai Rumah Sakit Umum Daerah berjanji memberikan pelayanan pengaduan yang transparan, profesional, ramah, dan bebas dari pungutan liar demi keselamatan serta kepuasan pasien.\"",
                            style = MaterialTheme.typography.bodySmall,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "- Direktur & Manajemen Mutu RSUD",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Standar Waktu Penanganan (SLA)
        item {
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Standar Waktu Penanganan (SLA)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Klasifikasi respon berdasarkan tingkat urgensi aduan",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SlaRow(
                        color = Color(0xFFC62828),
                        title = "Grading Merah (Darurat / Kritis)",
                        description = "Terkait keselamatan pasien, ancaman nyawa, atau insiden medis darurat.",
                        time = "Maksimal 1 x 24 Jam"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    SlaRow(
                        color = Color(0xFFF57C00),
                        title = "Grading Kuning (Sedang / Tinggi)",
                        description = "Kendala layanan obat, jadwal dokter, pendaftaran BPJS, atau sarana utama.",
                        time = "Maksimal 3 Hari Kerja"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    SlaRow(
                        color = Color(0xFF2E7D32),
                        title = "Grading Hijau (Rendah)",
                        description = "Saran perbaikan, kritik minor, atau masukan kebersihan umum.",
                        time = "Maksimal 7 Hari Kerja"
                    )
                }
            }
        }

        // Kanal Layanan Pengaduan Resmi
        item {
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Kanal Pengaduan & Layanan Resmi",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    ContactItem(
                        icon = Icons.Default.Call,
                        title = "Hotline Darurat IGD 24 Jam",
                        subtitle = "Telepon: 119 / (021) 8899-7711",
                        onClick = {
                            launchSafeExternalIntent(context, Intent.ACTION_DIAL, "tel:119")
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    ContactItem(
                        icon = Icons.Default.Public,
                        title = "WhatsApp Humas & UPM RSUD",
                        subtitle = "Chat: 0812-3456-7890 (Hari Kerja)",
                        onClick = {
                            launchSafeExternalIntent(context, Intent.ACTION_VIEW, "https://wa.me/6281234567890")
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    ContactItem(
                        icon = Icons.Default.Email,
                        title = "Email Resmi Pengaduan",
                        subtitle = "pengaduan@rsud-sehat.go.id",
                        onClick = {
                            launchSafeExternalIntent(context, Intent.ACTION_SENDTO, "mailto:pengaduan@rsud-sehat.go.id")
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    ContactItem(
                        icon = Icons.Default.Language,
                        title = "Portal Nasional SP4N-LAPOR!",
                        subtitle = "https://www.lapor.go.id",
                        onClick = {
                            launchSafeExternalIntent(context, Intent.ACTION_VIEW, "https://www.lapor.go.id")
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    ContactItem(
                        icon = Icons.Default.PlayCircleFilled,
                        title = "Video Panduan Pengaduan SIPANDU",
                        subtitle = "https://videopengaduan.pages.dev",
                        onClick = {
                            launchSafeExternalIntent(
                                context,
                                Intent.ACTION_VIEW,
                                com.example.data.model.SipanduPresets.VIDEO_PANDUAN_URL
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    ContactItem(
                        icon = Icons.Default.Security,
                        title = "Pusat Perlindungan Siber & Privasi",
                        subtitle = "Audit HTTPS, Anti-Injeksi, PIN Petugas & Anti-Screenshot",
                        onClick = onOpenSecurityCenter
                    )
                }
            }
        }

        // Lokasi & Jam Operasional UPM
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Unit Pengaduan Masyarakat (UPM) Tatap Muka",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Lokasi: Gedung A Utama Lantai 1 (Samping Loket Informasi & BPJS)",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Jam Layanan Tatap Muka: Senin - Jumat (08.00 - 15.00 WIB)",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "Layanan Aplikasi e-Pengaduan & IGD: 24 Jam Setiap Hari",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // FAQ Section
        item {
            Column {
                Text(
                    text = "Pertanyaan Sering Diajukan (FAQ)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                FaqAccordionItem(
                    question = "Apakah identitas saya aman saat menyampaikan keluhan?",
                    answer = "Sangat aman. RSUD menjunjung tinggi kerahasiaan identitas pelapor. Anda juga dapat memilih 'Mode Pengaduan Anonim' sehingga nama Anda tidak ditampilkan kepada petugas operasional yang dilaporkan."
                )

                Spacer(modifier = Modifier.height(6.dp))

                FaqAccordionItem(
                    question = "Apakah pengaduan pasien BPJS dilayani sama dengan pasien umum?",
                    answer = "Tentu saja. Semua pasien RSUD (BPJS Kesehatan, Asuransi, maupun Umum) memiliki hak yang sama atas pelayanan medis yang bermutu. Segala kendala antrean, penolakan kuota, atau obat BPJS akan ditindaklanjuti secara tegas."
                )

                Spacer(modifier = Modifier.height(6.dp))

                FaqAccordionItem(
                    question = "Bagaimana jika tanggapan dari RSUD belum memuaskan saya?",
                    answer = "Anda dapat terus berinteraksi melalui fitur Ruang Diskusi di tiket Anda. Jika diperlukan, aduan dapat diekskalasi langsung ke Tim Kendali Mutu Direksi atau melalui kanal Ombudsman dan SP4N-LAPOR!."
                )
            }
        }
    }
}

@Composable
fun SlaRow(color: Color, title: String, description: String, time: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.08f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = color
            ) {
                Text(
                    text = time,
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
fun ContactItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun FaqAccordionItem(question: String, answer: String) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded },
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.HelpOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = question,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Text(
                        text = answer,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
