package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.security.PinVerificationResult
import com.example.security.SecurityAuditReport
import com.example.security.SecurityCheckItem

@Composable
fun SecurityCenterDialog(
    auditReport: SecurityAuditReport,
    isScreenPrivacyEnabled: Boolean,
    onToggleScreenPrivacy: (Boolean) -> Unit,
    isAdminPinConfigured: Boolean,
    isAdminMode: Boolean,
    onOpenAdminAuth: () -> Unit,
    onRefreshAudit: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("security_center_dialog"),
        icon = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFECFDF5)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = "Pusat Perlindungan Siber",
                    tint = Color(0xFF059669),
                    modifier = Modifier.size(28.dp)
                )
            }
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Pusat Perlindungan Siber",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (auditReport.overallScorePercent >= 80) Color(0xFFDCFCE7) else Color(0xFFFEF3C7)
                ) {
                    Text(
                        text = "Skor Keamanan: ${auditReport.overallScorePercent}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (auditReport.overallScorePercent >= 80) Color(0xFF166534) else Color(0xFF92400E),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Screen Privacy / Anti-Screenshot Toggle
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Kunci Anti-Screenshot",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Blokir tangkapan & rekaman layar (FLAG_SECURE)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = isScreenPrivacyEnabled,
                            onCheckedChange = onToggleScreenPrivacy,
                            modifier = Modifier.testTag("switch_screen_privacy")
                        )
                    }
                }

                // Admin PIN Protection Status
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEEF2FF))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAdminPinConfigured) "PIN Petugas Aktif" else "PIN Petugas Belum Diatur",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E1B4B)
                            )
                            Text(
                                text = if (isAdminMode) "Mode Petugas sedang terbuka" else "Diperlukan untuk akses tindak lanjut petugas",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF4338CA)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onOpenAdminAuth()
                            },
                            modifier = Modifier.testTag("btn_security_admin_pin")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isAdminMode) "Kunci" else if (isAdminPinConfigured) "Buka" else "Atur PIN",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }

                // Certificate SHA-256 Card
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = "Sidik Jari Sertifikat APK",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Integritas Sertifikat APK (SHA-256)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = auditReport.certificateFingerprint,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Text(
                    text = "Audit Proteksi Real-Time",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )

                auditReport.checks.forEach { check ->
                    SecurityCheckRow(item = check)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.testTag("btn_close_security_center")
            ) {
                Text("Tutup")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onRefreshAudit,
                modifier = Modifier.testTag("btn_refresh_security_audit")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Periksa Ulang",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Audit Ulang")
            }
        }
    )
}

@Composable
private fun SecurityCheckRow(item: SecurityCheckItem) {
    val bg = if (item.isSecure) Color(0xFFF0FDF4) else Color(0xFFFFFBEB)
    val accent = if (item.isSecure) Color(0xFF15803D) else Color(0xFFB45309)

    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = bg)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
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
                        imageVector = if (item.isSecure) Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = accent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = item.statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.detail,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF475569)
            )
        }
    }
}

@Composable
fun AdminPinDialog(
    isPinConfigured: Boolean,
    lockoutSeconds: Long,
    onConfigurePin: (String) -> Result<Unit>,
    onVerifyPin: (String) -> PinVerificationResult,
    onDismiss: () -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    var confirmPinInput by remember { mutableStateOf("") }
    var showPin by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("admin_pin_dialog"),
        icon = {
            Icon(
                imageVector = if (isPinConfigured) Icons.Default.Lock else Icons.Default.Shield,
                contentDescription = "Keamanan Mode Petugas",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = if (isPinConfigured) "Verifikasi PIN Petugas" else "Buat PIN Petugas RSUD",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isPinConfigured) {
                        "Masukkan PIN Petugas minimal 6 digit untuk mengaktifkan hak akses tindak lanjut pengaduan."
                    } else {
                        "Belum ada PIN Petugas di perangkat ini. Buat PIN minimal 6 digit angka (disimpan terenkripsi dengan PBKDF2 & Android Keystore)."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { value ->
                        if (value.all { it.isDigit() } && value.length <= 12) {
                            pinInput = value
                            errorMessage = null
                        }
                    },
                    label = { Text("PIN Petugas (Min. 6 Digit)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = if (showPin) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPin = !showPin }) {
                            Icon(
                                imageVector = if (showPin) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (showPin) "Sembunyikan PIN" else "Lihat PIN"
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_admin_pin")
                )

                if (!isPinConfigured) {
                    OutlinedTextField(
                        value = confirmPinInput,
                        onValueChange = { value ->
                            if (value.all { it.isDigit() } && value.length <= 12) {
                                confirmPinInput = value
                                errorMessage = null
                            }
                        },
                        label = { Text("Ulangi PIN Petugas") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = if (showPin) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_admin_pin_confirm")
                    )
                }

                if (lockoutSeconds > 0L) {
                    Text(
                        text = "Terlalu banyak percobaan gagal. Coba lagi dalam $lockoutSeconds detik.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }

                errorMessage?.let { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.testTag("admin_pin_error")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (!isPinConfigured) {
                        if (pinInput != confirmPinInput) {
                            errorMessage = "Konfirmasi PIN tidak cocok."
                            return@Button
                        }
                        val res = onConfigurePin(pinInput)
                        res.fold(
                            onSuccess = { onDismiss() },
                            onFailure = { err -> errorMessage = err.message ?: "PIN tidak valid." }
                        )
                    } else {
                        when (val result = onVerifyPin(pinInput)) {
                            is PinVerificationResult.Success -> onDismiss()
                            is PinVerificationResult.Failed -> {
                                errorMessage = "PIN salah. Sisa percobaan: ${result.remainingAttempts}x."
                            }
                            is PinVerificationResult.LockedOut -> {
                                errorMessage = "Akses dikunci sementara selama ${result.remainingSeconds} detik."
                            }
                            is PinVerificationResult.NotConfigured -> {
                                errorMessage = "PIN belum dikonfigurasi."
                            }
                        }
                    }
                },
                modifier = Modifier.testTag("btn_submit_admin_pin")
            ) {
                Text(if (isPinConfigured) "Verifikasi" else "Simpan & Aktifkan")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("btn_cancel_admin_pin")
            ) {
                Text("Batal")
            }
        }
    )
}
