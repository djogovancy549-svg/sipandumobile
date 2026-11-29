package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ComplaintEntity
import com.example.data.model.ComplaintStatus

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDialog(
    complaint: ComplaintEntity,
    onDismiss: () -> Unit,
    onSave: (newStatus: String, newUnit: String, responseContent: String) -> Unit
) {
    var selectedStatus by remember { mutableStateOf(complaint.status) }
    var selectedUnit by remember { mutableStateOf(complaint.assignedUnit) }
    var responseText by remember { mutableStateOf(complaint.officialResponse) }

    val hospitalUnits = listOf(
        "Unit Pengaduan Masyarakat (UPM) RSUD",
        "Komite Medik & Rawat Jalan",
        "Instalasi Farmasi RSUD",
        "Pemeliharaan Sarana (IPSRS)",
        "Bidang Keperawatan RSUD",
        "Bagian Keuangan & Kasir"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.AdminPanelSettings,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Text(
                text = "Tindak Lanjut Petugas RSUD",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Tiket: ${complaint.ticketNumber}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Perbarui Status Penanganan:",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))

                ComplaintStatus.values().forEach { status ->
                    val isChecked = selectedStatus == status.displayName
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedStatus = status.displayName }
                            .padding(vertical = 2.dp)
                    ) {
                        RadioButton(
                            selected = isChecked,
                            onClick = { selectedStatus = status.displayName }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = status.displayName,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (isChecked) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Disposisi Unit Penanggung Jawab:",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    hospitalUnits.forEach { unit ->
                        val isSelected = selectedUnit == unit
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedUnit = unit }
                        ) {
                            Text(
                                text = unit,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Tanggapan / Klarifikasi Resmi Rumah Sakit:",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))

                OutlinedTextField(
                    value = responseText,
                    onValueChange = { responseText = it },
                    placeholder = { Text("Tuliskan solusi atau investigasi yang telah dilakukan...") },
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_input_official_response")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(selectedStatus, selectedUnit, responseText.trim())
                    onDismiss()
                },
                modifier = Modifier.testTag("admin_save_response_button")
            ) {
                Text("Simpan & Kirim Respon")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
