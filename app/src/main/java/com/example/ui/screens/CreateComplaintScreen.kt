package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.model.SipanduPresets
import com.example.data.model.UrgencyLevel
import com.example.ui.components.getCategoryIcon
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.CreateFormState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateComplaintScreen(
    formState: CreateFormState,
    onFormChange: (
        title: String?,
        category: String?,
        location: String?,
        urgency: String?,
        reporterName: String?,
        reporterPhone: String?,
        reporterEmail: String?,
        medicalRecordNumber: String?,
        isAnonymous: Boolean?,
        description: String?,
        evidenceNote: String?
    ) -> Unit,
    onSubmit: ((String) -> Unit) -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onResetForm: () -> Unit,
    cooldownRemainingMillis: Long = 0L,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isCooldownActive = cooldownRemainingMillis > 0L
    val totalCooldownSec = (cooldownRemainingMillis + 999L) / 1000L
    val cdHours = totalCooldownSec / 3600L
    val cdMinutes = (totalCooldownSec % 3600L) / 60L
    val cdSeconds = totalCooldownSec % 60L
    val countdownClockText = String.format(Locale("id", "ID"), "%02d:%02d:%02d", cdHours, cdMinutes, cdSeconds)
    val nextAvailableTimeText = remember(cooldownRemainingMillis / 60_000L) {
        if (cooldownRemainingMillis <= 0L) ""
        else SimpleDateFormat("dd MMM yyyy, HH:mm 'WIB'", Locale("id", "ID"))
            .format(Date(System.currentTimeMillis() + cooldownRemainingMillis))
    }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var generatedTicketResult by remember { mutableStateOf("") }
    var successMessageSnapshot by remember { mutableStateOf("Laporan berhasil dikirim ke Google Sheet!") }
    var aiReplySnapshot by remember { mutableStateOf<String?>(null) }
    var showTemplateDropdown by remember { mutableStateOf(false) }

    val primaryCategories = SipanduPresets.primaryCategories
    val commonLocations = SipanduPresets.ruanganList
    val templatesForCategory = SipanduPresets.templateMasalah[formState.category].orEmpty()

    fun applyRoomToDescription(newRoom: String) {
        val currentDesc = formState.description
        val updatedDesc = if (currentDesc.isNotBlank()) {
            val baseText = if (currentDesc.contains(" di ruangan ")) {
                currentDesc.substring(0, currentDesc.indexOf(" di ruangan "))
            } else {
                currentDesc
            }
            "$baseText di ruangan $newRoom"
        } else {
            null
        }
        onFormChange(null, null, newRoom, null, null, null, null, null, null, updatedDesc, null)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("create_complaint_screen"),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Form Header Banner
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Formulir Pengaduan SIPANDU RSUD",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Laporan langsung terkirim ke Google Sheet RSUD Aeramo & ditindaklanjuti oleh Tim UPM.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Live 12-Hour Anti-Spam Cooldown Banner
        if (isCooldownActive) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    ),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cooldown_banner_12h")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.tertiary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.HourglassTop,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Batas Jeda 12 Jam Aktif",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.tertiary
                                ) {
                                    Text(
                                        text = countdownClockText,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onTertiary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Anda baru saja mengirim pengaduan. Tunggu $cdHours jam $cdMinutes menit $cdSeconds detik lagi untuk melapor kembali (Dapat melapor: $nextAvailableTimeText).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }
        }

        // Section 1: Anonymous Mode & Reporter Identity
        item {
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Mode Pengaduan Anonim",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Switch(
                            checked = formState.isAnonymous,
                            onCheckedChange = { onFormChange(null, null, null, null, null, null, null, null, it, null, null) },
                            modifier = Modifier.testTag("switch_anonymous")
                        )
                    }

                    Text(
                        text = if (formState.isAnonymous)
                            "Identitas Anda tidak akan ditampilkan di Papan Transparansi."
                        else
                            "Nama boleh dikosongkan jika ingin melapor sebagai Anonim.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (!formState.isAnonymous) {
                        OutlinedTextField(
                            value = formState.reporterName,
                            onValueChange = { onFormChange(null, null, null, null, it, null, null, null, null, null, null) },
                            label = { Text("Nama Anda (Boleh Anonim / Kosong)") },
                            placeholder = { Text("Masukkan nama Anda (opsional)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_reporter_name")
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = formState.reporterPhone,
                                onValueChange = { onFormChange(null, null, null, null, null, it, null, null, null, null, null) },
                                label = { Text("No. HP (Opsional)") },
                                placeholder = { Text("08xxxxxxxxxx") },
                                isError = formState.errors.containsKey("reporterPhone"),
                                supportingText = {
                                    formState.errors["reporterPhone"]?.let {
                                        Text(text = it, color = MaterialTheme.colorScheme.error)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_reporter_phone")
                            )

                            OutlinedTextField(
                                value = formState.medicalRecordNumber,
                                onValueChange = { onFormChange(null, null, null, null, null, null, null, it, null, null, null) },
                                label = { Text("No. RM (Opsional)") },
                                placeholder = { Text("No. Rekam Medis") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_medical_record")
                            )
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Pengaduan akan dikirim sebagai 'Anonim' ke Google Sheet RSUD Aeramo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Section 2: 3 Kategori Utama SIPANDU, Pintasan Masalah & Lokasi Ruangan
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
                        text = "Pilih Kategori Pengaduan *",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // 3 Tombol Ikon Kategori Utama (Fasilitas Gedung, Mobilisasi, Pelayanan)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val categoryColors = mapOf(
                            "Fasilitas Gedung" to Color(0xFF1D4ED8),
                            "Mobilisasi" to Color(0xFF0F766E),
                            "Pelayanan" to Color(0xFF6D28D9)
                        )
                        primaryCategories.forEach { catName ->
                            val isSelected = formState.category == catName
                            val accentColor = categoryColors[catName] ?: MaterialTheme.colorScheme.primary
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) accentColor.copy(alpha = 0.16f) else accentColor.copy(alpha = 0.06f),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) accentColor else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        onFormChange(null, catName, null, null, null, null, null, null, null, null, null)
                                    }
                                    .testTag("category_card_$catName")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(accentColor.copy(alpha = if (isSelected) 0.22f else 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = getCategoryIcon(catName),
                                            contentDescription = catName,
                                            tint = if (isSelected) accentColor else accentColor.copy(alpha = 0.7f),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = catName.replace(" Gedung", ""),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Pintasan Masalah Dropdown (matching _templateMasalah in main.dart)
                    if (templatesForCategory.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { showTemplateDropdown = true }
                                    .testTag("btn_problem_shortcut")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(
                                            imageVector = Icons.Default.Bolt,
                                            contentDescription = null,
                                            tint = Color(0xFFF59E0B),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Pilih Pintasan Masalah (${formState.category})...",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Buka pilihan pintasan",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = showTemplateDropdown,
                                onDismissRequest = { showTemplateDropdown = false },
                                modifier = Modifier.fillMaxWidth(0.85f)
                            ) {
                                templatesForCategory.forEach { template ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = template,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Medium
                                            )
                                        },
                                        onClick = {
                                            showTemplateDropdown = false
                                            if (template != "Lainnya...") {
                                                val roomSuffix = if (formState.location.isNotBlank()) " di ruangan ${formState.location}" else ""
                                                val newText = "$template$roomSuffix"
                                                val combinedDesc = if (formState.description.isBlank()) newText else "${formState.description}\n$newText"
                                                onFormChange(null, null, null, null, null, null, null, null, null, combinedDesc, null)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Lokasi Unit / Ruangan RS *",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = formState.location,
                        onValueChange = { onFormChange(null, null, it, null, null, null, null, null, null, null, null) },
                        label = { Text("Pilih atau ketik ruangan (Contoh: Bangsal Anggrek)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_location")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // 14 Ruangan RS Chips (scrollable row matching main.dart)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(commonLocations) { loc ->
                            val isSelected = formState.location == loc
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { applyRoomToDescription(loc) }
                            ) {
                                Text(
                                    text = loc,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 3: Judul (Opsional) & Kronologi Detail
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
                        text = "Uraian Pengaduan & Detail Keluhan *",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = formState.title,
                        onValueChange = { onFormChange(it, null, null, null, null, null, null, null, null, null, null) },
                        label = { Text("Judul Ringkas (Opsional)") },
                        placeholder = { Text("Otomatis terisi dari detail jika dikosongkan") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_complaint_title")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = formState.description,
                        onValueChange = { onFormChange(null, null, null, null, null, null, null, null, null, it, null) },
                        label = { Text("Pesan / Detail Laporan *") },
                        placeholder = { Text("Ketikkan keluhan atau pilih pintasan masalah di atas...") },
                        minLines = 4,
                        isError = formState.errors.containsKey("description"),
                        supportingText = {
                            if (formState.errors.containsKey("description")) {
                                Text(
                                    text = formState.errors["description"] ?: "",
                                    color = MaterialTheme.colorScheme.error
                                )
                            } else {
                                Text("${formState.description.length} karakter (minimal 5)")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_complaint_description")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = formState.evidenceNote,
                        onValueChange = { onFormChange(null, null, null, null, null, null, null, null, null, null, it) },
                        label = { Text("Keterangan Tambahan (Opsional)") },
                        placeholder = { Text("Contoh: Nomor kamar / jam kejadian") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.AttachFile, contentDescription = null)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_evidence_note")
                    )
                }
            }
        }

        // Section 4: Tingkat Urgensi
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
                        text = "Tingkat Urgensi Penanganan",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    UrgencyLevel.values().forEach { level ->
                        val isSelected = formState.urgency == level.displayName
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onFormChange(null, null, null, level.displayName, null, null, null, null, null, null, null)
                                }
                                .padding(vertical = 2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(6.dp)
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = {
                                        onFormChange(null, null, null, level.displayName, null, null, null, null, null, null, null)
                                    }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = level.displayName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = level.slaDescription,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Error Banner (if Google Sheet POST failed)
        if (!formState.submitError.isNullOrBlank()) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = formState.submitError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Submit Button
        item {
            Button(
                onClick = {
                    onSubmit { newTicket ->
                        generatedTicketResult = newTicket
                        successMessageSnapshot = formState.submitSuccessMessage ?: "Laporan berhasil masuk ke Google Sheet!"
                        aiReplySnapshot = formState.aiReply
                        showSuccessDialog = true
                    }
                },
                enabled = !formState.isSubmitting && !isCooldownActive,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("submit_complaint_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                if (formState.isSubmitting) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.5.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Mengirim ke Google Sheet...",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                } else if (isCooldownActive) {
                    Icon(
                        imageVector = Icons.Default.HourglassTop,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "JEDA 12 JAM AKTIF ($countdownClockText)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "KIRIM LAPORAN KE RSUD",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    // Success Submission Dialog
    if (showSuccessDialog) {
        val displayMsg = formState.submitSuccessMessage ?: successMessageSnapshot
        val displayAi = formState.aiReply ?: aiReplySnapshot
        AlertDialog(
            onDismissRequest = {
                showSuccessDialog = false
                onResetForm()
                onNavigate(AppScreen.MY_COMPLAINTS)
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    text = "Laporan Terkirim ke Google Sheet!",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = displayMsg,
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (!displayAi.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = Color(0xFFE0F2F1),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = displayAi,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF004D40),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = generatedTicketResult,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            IconButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("Nomor Tiket", generatedTicketResult)
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(context, "Nomor tiket disalin!", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Salin Tiket",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccessDialog = false
                        onResetForm()
                        onNavigate(AppScreen.MY_COMPLAINTS)
                    },
                    modifier = Modifier.testTag("dialog_track_ticket_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Lihat Riwayat Saya")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showSuccessDialog = false
                        onResetForm()
                        onNavigate(AppScreen.HOME)
                    }
                ) {
                    Text("Kembali ke Beranda")
                }
            }
        )
    }
}
