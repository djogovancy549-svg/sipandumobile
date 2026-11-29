package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SeasonalBannerItem
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun DynamicSeasonalBanner(
    onActionClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentMonth = remember { Calendar.getInstance().get(Calendar.MONTH) + 1 }

    val allBanners = remember {
        listOf(
            // Slide 1: Kemerdekaan RI (Agustus)
            SeasonalBannerItem(
                id = "kemerdekaan",
                tag = "🇮🇩 Peringatan Hari Nasional (Agustus)",
                title = "Merdeka dalam Pelayanan, Tangguh dalam Pengaduan",
                description = "Semarak Hari Kemerdekaan RI. Mari wujudkan masyarakat bebas hambatan informasi dan respons cepat pelayanan publik.",
                actionText = "Sampaikan Aspirasi",
                gradientColors = listOf(0xFF881337, 0xFFBE123C, 0xFF4C0519),
                targetMonth = 8
            ),
            // Slide 2: Idul Fitri (April)
            SeasonalBannerItem(
                id = "idul_fitri",
                tag = "🌙 Hari Raya Keagamaan",
                title = "Selamat Hari Raya Idul Fitri",
                description = "Mohon Maaf Lahir dan Batin. Layanan pengaduan dan arsip digital tetap siaga melayani Anda dengan optimal.",
                actionText = "Hubungi Kami",
                gradientColors = listOf(0xFF064E3B, 0xFF115E59, 0xFF0F172A),
                targetMonth = 4
            ),
            // Slide 3: Natal (Desember)
            SeasonalBannerItem(
                id = "natal",
                tag = "🎄 Sukacita Natal (Desember)",
                title = "Damai Natal Menyertai Kita Semua",
                description = "Semoga sukacita dan kehangatan Natal membawa semangat baru dalam keterbukaan informasi publik.",
                actionText = "Kunjungi Dashboard",
                gradientColors = listOf(0xFF450A0A, 0xFF064E3B, 0xFF0F172A),
                targetMonth = 12
            ),
            // Slide 4: Tahun Baru (Januari)
            SeasonalBannerItem(
                id = "tahun_baru",
                tag = "🎆 Tahun Baru Masehi (Januari)",
                title = "Wajah Baru, Semangat Baru!",
                description = "Tingkatkan resolusi pelayanan publik yang lebih transparan, akurat, dan cepat tanggap.",
                actionText = "Mulai Akses Arsip",
                gradientColors = listOf(0xFF1E1B4B, 0xFF581C87, 0xFF020617),
                targetMonth = 1
            ),
            // Slide 5: Lahir Pancasila (Juni)
            SeasonalBannerItem(
                id = "pancasila",
                tag = "🦅 Hari Lahir Pancasila (Juni)",
                title = "Merajut Persatuan Bangsa",
                description = "Keadilan sosial bagi seluruh rakyat Indonesia melalui pelayanan publik yang inklusif.",
                actionText = "Pelajari Sistem",
                gradientColors = listOf(0xFF78350F, 0xFF7F1D1D, 0xFF0F172A),
                targetMonth = 6
            ),
            // Slide 6: Sumpah Pemuda (Oktober)
            SeasonalBannerItem(
                id = "sumpah_pemuda",
                tag = "✊ Hari Sumpah Pemuda (Oktober)",
                title = "Maju Bersama Indonesia Raya",
                description = "Suara pemuda, suara kemajuan bangsa. Salurkan inovasi dan pengaduanmu demi perbaikan fasilitas publik.",
                actionText = "Kirim Pengaduan",
                gradientColors = listOf(0xFF1E3A8A, 0xFF312E81, 0xFF083344),
                targetMonth = 10
            ),
            // Slide 7: Hardiknas (Mei)
            SeasonalBannerItem(
                id = "hardiknas",
                tag = "🎓 Hari Pendidikan Nasional (Mei)",
                title = "Bergerak Bersama, Merdeka Belajar",
                description = "Mendukung kualitas layanan dan fasilitas publik melalui keterbukaan data serta aspirasi konstruktif.",
                actionText = "Beri Masukan",
                gradientColors = listOf(0xFF92400E, 0xFFC2410C, 0xFF0F172A),
                targetMonth = 5
            ),
            // Slide 8: Reguler - Respons Cepat 24/7 (Selalu)
            SeasonalBannerItem(
                id = "respons_cepat",
                tag = "⚡ Layanan Prima 24/7",
                title = "Solusi di Genggaman, Aduan Tanpa Hambatan",
                description = "Nikmati kemudahan memantau status pengaduan dan arsip secara real-time, transparan, dan akurat.",
                actionText = "Cek Status",
                gradientColors = listOf(0xFFB91C1C, 0xFFBE123C, 0xFF581C87),
                isAlwaysVisible = true
            ),
            // Slide 9: Reguler - Arsip Pintar Cloud (Selalu)
            SeasonalBannerItem(
                id = "cloud_arsip",
                tag = "🛡️ Cloud Archive System",
                title = "Terintegrasi, Rapi, dan Aman",
                description = "Sistem pengarsipan otomatis berbasis digital. Data aman terjaga dengan manajemen retensi hingga 6 tahun.",
                actionText = "Lihat Analitik",
                gradientColors = listOf(0xFF1E3A8A, 0xFF3730A3, 0xFF0F172A),
                isAlwaysVisible = true
            ),
            // Slide 10: Reguler - Open Data Publik (Selalu)
            SeasonalBannerItem(
                id = "open_data",
                tag = "📊 Open Data Publik",
                title = "Transparansi Tanpa Batas",
                description = "Pantau rekapitulasi pengaduan triwulanan dan bulanan secara transparan langsung dari perangkat Anda.",
                actionText = "Buka Dashboard",
                gradientColors = listOf(0xFF064E3B, 0xFF134E4A, 0xFF172554),
                isAlwaysVisible = true
            )
        )
    }

    // Filter banners matching current month or always visible
    val activeBanners = remember(currentMonth) {
        val filtered = allBanners.filter { it.isAlwaysVisible || it.targetMonth == currentMonth }
        if (filtered.isNotEmpty()) filtered else allBanners.filter { it.isAlwaysVisible }
    }

    var currentIndex by remember { mutableIntStateOf(0) }

    // Auto slideshow every 6 seconds
    LaunchedEffect(activeBanners.size) {
        if (activeBanners.size > 1) {
            while (true) {
                delay(6000)
                currentIndex = (currentIndex + 1) % activeBanners.size
            }
        }
    }

    val currentBanner = activeBanners[currentIndex % activeBanners.size]

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("dynamic_seasonal_banner"),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = currentBanner.gradientColors.map { Color(it) }
                    )
                )
                .padding(18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 28.dp)
            ) {
                // Category/Theme Tag
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0x33FFFFFF),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(
                        text = currentBanner.tag,
                        color = Color(0xFFFFF7ED),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                AnimatedContent(
                    targetState = currentBanner,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "banner_content"
                ) { banner ->
                    Column {
                        Text(
                            text = banner.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 26.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = banner.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFF1F5F9),
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = { onActionClick(banner.actionText) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color(banner.gradientColors.first())
                            ),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                horizontal = 16.dp,
                                vertical = 8.dp
                            ),
                            modifier = Modifier.height(38.dp)
                        ) {
                            Text(
                                text = banner.actionText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Slider Navigators (Bottom Right)
            if (activeBanners.size > 1) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = {
                            currentIndex = if (currentIndex == 0) activeBanners.size - 1 else currentIndex - 1
                        },
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0x33000000))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Sebelumnya",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0x33000000)
                    ) {
                        Text(
                            text = "${currentIndex + 1} / ${activeBanners.size}",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            currentIndex = (currentIndex + 1) % activeBanners.size
                        },
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0x33000000))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Berikutnya",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
