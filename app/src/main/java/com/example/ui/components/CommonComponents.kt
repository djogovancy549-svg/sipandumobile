package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContactSupport
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.union
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.StatusInProgressBg
import com.example.ui.theme.StatusInProgressText
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPendingText
import com.example.ui.theme.StatusResolvedBg
import com.example.ui.theme.StatusResolvedText
import com.example.ui.theme.StatusUrgentBg
import com.example.ui.theme.StatusUrgentText
import com.example.ui.viewmodel.AppScreen

@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val (bgColor, textColor, icon) = when {
        status.contains("Menunggu", ignoreCase = true) -> Triple(StatusPendingBg, StatusPendingText, Icons.Default.HourglassEmpty)
        status.contains("Diproses", ignoreCase = true) || status.contains("Proses", ignoreCase = true) || status.contains("Diteruskan", ignoreCase = true) -> Triple(StatusInProgressBg, StatusInProgressText, Icons.Default.Sync)
        status.contains("Selesai", ignoreCase = true) -> Triple(StatusResolvedBg, StatusResolvedText, Icons.Default.CheckCircle)
        else -> Triple(StatusUrgentBg, StatusUrgentText, Icons.Default.Info)
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = textColor,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = status,
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun UrgencyBadge(urgency: String, modifier: Modifier = Modifier) {
    val (bgColor, textColor, icon) = when {
        urgency.contains("Darurat", ignoreCase = true) || urgency.contains("Tinggi", ignoreCase = true) ->
            Triple(StatusUrgentBg, StatusUrgentText, Icons.Default.Error)
        urgency.contains("Sedang", ignoreCase = true) ->
            Triple(StatusPendingBg, StatusPendingText, Icons.Default.Warning)
        else ->
            Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), Icons.Default.Info)
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = textColor,
            modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = urgency.split("(").first().trim(),
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

fun getCategoryIcon(category: String): ImageVector {
    return when {
        category.equals("Fasilitas Gedung", ignoreCase = true) -> Icons.Default.Domain
        category.equals("Mobilisasi", ignoreCase = true) -> Icons.Default.LocalShipping
        category.equals("Pelayanan", ignoreCase = true) -> Icons.Default.SupportAgent
        category.contains("Medis", ignoreCase = true) || category.contains("Dokter", ignoreCase = true) -> Icons.Default.MedicalServices
        category.contains("Perawat", ignoreCase = true) || category.contains("Kesehatan", ignoreCase = true) -> Icons.Default.LocalHospital
        category.contains("Farmasi", ignoreCase = true) || category.contains("Obat", ignoreCase = true) -> Icons.Default.Medication
        category.contains("Kasir", ignoreCase = true) || category.contains("Biaya", ignoreCase = true) -> Icons.Default.Payments
        category.contains("BPJS", ignoreCase = true) || category.contains("Pendaftaran", ignoreCase = true) -> Icons.Default.Assignment
        category.contains("Fasilitas", ignoreCase = true) || category.contains("Kebersihan", ignoreCase = true) -> Icons.Default.Shield
        category.contains("Keamanan", ignoreCase = true) || category.contains("Parkir", ignoreCase = true) -> Icons.Default.Shield
        else -> Icons.Default.MoreHoriz
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopHeader(
    currentScreen: AppScreen,
    onOpenDrawer: () -> Unit = {},
    onReturnToWelcome: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    onOpenInfo: () -> Unit = {},
    onOpenSecurityCenter: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    TopAppBar(
        modifier = modifier.testTag("app_top_bar"),
        navigationIcon = {
            IconButton(
                onClick = onOpenDrawer,
                modifier = Modifier.testTag("btn_open_side_drawer")
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Buka Bilah Panel Samping",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onReturnToWelcome() }
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalHospital,
                        contentDescription = "Logo RSUD",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                androidx.compose.foundation.layout.Column {
                    Text(
                        text = "e-Pengaduan RSUD",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "RSUD Aeramo Nagekeo",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        actions = {
            IconButton(
                onClick = onReturnToWelcome,
                modifier = Modifier.testTag("btn_return_welcome")
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Kembali ke Laman Depan",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            IconButton(
                onClick = onOpenProfile,
                modifier = Modifier.testTag("btn_top_profile")
            ) {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = "Edit Profil Pasien",
                    tint = Color(0xFF0F766E)
                )
            }

            IconButton(
                onClick = onOpenSecurityCenter,
                modifier = Modifier.testTag("security_center_button")
            ) {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = "Pusat Perlindungan Siber",
                    tint = Color(0xFF059669)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
fun AppBottomNavBar(
    currentScreen: AppScreen,
    onNavigate: (AppScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier.testTag("bottom_nav_bar"),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        windowInsets = WindowInsets.navigationBars.union(
            WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)
        )
    ) {
        val navItems = listOf(
            Triple(AppScreen.HOME, "Beranda", Icons.Default.Home),
            Triple(AppScreen.DASHBOARD_EVALUASI, "Evaluasi", Icons.Default.BarChart),
            Triple(AppScreen.CREATE_COMPLAINT, "Lapor", Icons.Default.NoteAdd),
            Triple(AppScreen.TRACK_TICKET, "Lacak", Icons.Default.Search),
            Triple(AppScreen.MY_COMPLAINTS, "Riwayat", Icons.Default.Archive)
        )

        navItems.forEach { (screen, label, icon) ->
            val isSelected = currentScreen == screen ||
                (screen == AppScreen.TRACK_TICKET && currentScreen == AppScreen.COMPLAINT_DETAIL)
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(screen) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
