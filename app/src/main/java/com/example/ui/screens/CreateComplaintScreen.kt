package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.HospitalCategory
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
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showSuccessDialog by remember { mutableStateOf(false) }
    var generatedTicketResult by remember { mutableStateOf("") }

    val commonLocations = listOf(
        "IGD (Gawat Darurat)",
        "Poliklinik Rawat Jalan",
        "Rawat Inap Melati",
        "Rawat Inap Mawar",
        "Depo Farmasi Lt. 1",
        "Loket Kasir & BPJS",
        "Laboratorium & Radiologi",
        "Area Parkir & Sekuriti"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("create_complaint_screen"),
        contentPadding = PaddingValues(16.dp),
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
                            text = "Formulir Pengaduan Pelayanan RSUD",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Aduan Anda langsung diterima Unit Pengaduan Masyarakat (UPM) & Tim Kendali Mutu RSUD.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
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
                            "Identitas Anda tidak akan ditampilkan di sistem publik rumah sakit."
                        else
                            "Identitas membantu petugas mengonfirmasi status rekam medis dan penanganan langsung.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (!formState.isAnonymous) {
                        OutlinedTextField(
                            value = formState.reporterName,
                            onValueChange = { onFormChange(null, null, null, null, it, null, null, null, null, null, null) },
                            label = { Text("Nama Lengkap Pelapor *") },
                            placeholder = { Text("Contoh: Ahmad Subagyo") },
                            isError = formState.errors.containsKey("reporterName"),
                            supportingText = {
                                formState.errors["reporterName"]?.let {
                                    Text(text = it, color = MaterialTheme.colorScheme.error)
                                }
                            },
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
                                label = { Text("No. WhatsApp / HP") },
                                placeholder = { Text("0812xxxx") },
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
                                placeholder = { Text("RM-123456") },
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
                                text = "Pengaduan akan dikirim atas nama 'Anonim (Masyarakat)'. Petugas tetap dapat memberikan balasan resmi melalui kode tiket ini.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Section 2: Kategori & Lokasi Unit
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
                        text = "Kategori Layanan yang Dikeluhkan *",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        HospitalCategory.values().forEach { cat ->
                            val isSelected = formState.category == cat.displayName
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable {
                                        onFormChange(null, cat.displayName, null, null, null, null, null, null, null, null, null)
                                    }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = getCategoryIcon(cat.displayName),
                                        contentDescription = null,
                                        tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = cat.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Lokasi Unit / Ruangan RSUD *",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = formState.location,
                        onValueChange = { onFormChange(null, null, it, null, null, null, null, null, null, null, null) },
                        label = { Text("Ruangan atau Poli Terkait") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_location")
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Location Quick Chips
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        commonLocations.forEach { loc ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (formState.location == loc) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onFormChange(null, null, loc, null, null, null, null, null, null, null, null)
                                    }
                            ) {
                                Text(
                                    text = loc,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 3: Tingkat Urgensi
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
                        text = "Tingkat Urgensi Pengaduan *",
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
                                .padding(vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(8.dp)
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

        // Section 4: Judul & Kronologi Detail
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
                        text = "Uraian Pengaduan & Kronologi *",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = formState.title,
                        onValueChange = { onFormChange(it, null, null, null, null, null, null, null, null, null, null) },
                        label = { Text("Judul Ringkas Keluhan *") },
                        placeholder = { Text("Misal: Antrean Obat Sangat Lama di Depo Farmasi") },
                        isError = formState.errors.containsKey("title"),
                        supportingText = {
                            formState.errors["title"]?.let {
                                Text(text = it, color = MaterialTheme.colorScheme.error)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_complaint_title")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = formState.description,
                        onValueChange = { onFormChange(null, null, null, null, null, null, null, null, null, it, null) },
                        label = { Text("Ceritakan Kronologi Kejadian Secara Jelas *") },
                        placeholder = { Text("Jelaskan jam kejadian, petugas terkait, serta kendala yang dialami secara objektif...") },
                        minLines = 4,
                        isError = formState.errors.containsKey("description"),
                        supportingText = {
                            if (formState.errors.containsKey("description")) {
                                Text(
                                    text = formState.errors["description"] ?: "",
                                    color = MaterialTheme.colorScheme.error
                                )
                            } else {
                                Text("${formState.description.length} karakter (minimal 15)")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_complaint_description")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = formState.evidenceNote,
                        onValueChange = { onFormChange(null, null, null, null, null, null, null, null, null, null, it) },
                        label = { Text("Bukti Pendukung / Keterangan Lampiran") },
                        placeholder = { Text("Foto karcis antrean, struk kasir, lembar resep, dll.") },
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

        // Submit Button
        item {
            Button(
                onClick = {
                    onSubmit { newTicket ->
                        generatedTicketResult = newTicket
                        showSuccessDialog = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_complaint_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Kirim Pengaduan Sekarang",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Success Submission Dialog
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {
                showSuccessDialog = false
                onResetForm()
                onNavigate(AppScreen.TRACK_TICKET)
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
                    text = "Pengaduan Berhasil Terkirim!",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = "Pengaduan Anda telah tercatat secara resmi di database RSUD. Silakan simpan nomor tiket berikut untuk melacak perkembangan penanganan:",
                        style = MaterialTheme.typography.bodySmall
                    )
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
                        onNavigate(AppScreen.TRACK_TICKET)
                    },
                    modifier = Modifier.testTag("dialog_track_ticket_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Lacak Aduan")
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
