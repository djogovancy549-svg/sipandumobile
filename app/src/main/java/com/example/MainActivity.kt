package com.example

import android.app.Activity
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AppBottomNavBar
import com.example.ui.components.AppTopHeader
import com.example.ui.screens.AdminDialog
import com.example.ui.screens.AdminPinDialog
import com.example.ui.screens.ComplaintListScreen
import com.example.ui.screens.CreateComplaintScreen
import com.example.ui.screens.DashboardEvaluasiScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HospitalInfoScreen
import com.example.ui.screens.SecurityCenterDialog
import com.example.ui.screens.TrackComplaintScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.ComplaintViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp(
    viewModel: ComplaintViewModel = viewModel()
) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val allComplaints by viewModel.allComplaints.collectAsStateWithLifecycle()
    val filteredComplaints by viewModel.filteredComplaints.collectAsStateWithLifecycle()
    val searchFilter by viewModel.searchFilter.collectAsStateWithLifecycle()
    val categoryFilter by viewModel.categoryFilter.collectAsStateWithLifecycle()
    val statusFilter by viewModel.statusFilter.collectAsStateWithLifecycle()
    val bulanTahunFilter by viewModel.bulanTahunFilter.collectAsStateWithLifecycle()
    val archiveTabFilter by viewModel.archiveTabFilter.collectAsStateWithLifecycle()
    val availableBulanTahunList by viewModel.availableBulanTahunList.collectAsStateWithLifecycle()

    val dashboardStats by viewModel.dashboardStats.collectAsStateWithLifecycle()
    val pivotData by viewModel.pivotTableData.collectAsStateWithLifecycle()
    val appsScriptUrl by viewModel.appsScriptUrl.collectAsStateWithLifecycle()

    val selectedTicket by viewModel.selectedTicketNumber.collectAsStateWithLifecycle()
    val selectedComplaint by viewModel.selectedComplaint.collectAsStateWithLifecycle()
    val selectedDiscussions by viewModel.selectedDiscussions.collectAsStateWithLifecycle()
    val trackingInput by viewModel.trackingInput.collectAsStateWithLifecycle()
    val chatInput by viewModel.chatMessageInput.collectAsStateWithLifecycle()

    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val isAdminMode by viewModel.isAdminMode.collectAsStateWithLifecycle()
    val isAdminPinConfigured by viewModel.isAdminPinConfigured.collectAsStateWithLifecycle()
    val isScreenPrivacyEnabled by viewModel.isScreenPrivacyEnabled.collectAsStateWithLifecycle()
    val adminLockoutSeconds by viewModel.adminLockoutSeconds.collectAsStateWithLifecycle()
    val securityAuditReport by viewModel.securityAuditReport.collectAsStateWithLifecycle()
    val isSyncingFeed by viewModel.isSyncingFeed.collectAsStateWithLifecycle()
    val syncStatusMessage by viewModel.syncStatusMessage.collectAsStateWithLifecycle()
    val isSendingReply by viewModel.isSendingReply.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showAdminDialog by remember { mutableStateOf(false) }
    var showAdminPinDialog by remember { mutableStateOf(false) }
    var showSecurityCenterDialog by remember { mutableStateOf(false) }

    val activity = context as? Activity
    LaunchedEffect(isScreenPrivacyEnabled) {
        val window = activity?.window ?: return@LaunchedEffect
        if (isScreenPrivacyEnabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    // Hardware / System Back Button Handling
    BackHandler(enabled = currentScreen != AppScreen.HOME) {
        if (!viewModel.navigateBack()) {
            viewModel.navigateTo(AppScreen.HOME)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AppTopHeader(
                currentScreen = currentScreen,
                isAdminMode = isAdminMode,
                onToggleAdmin = {
                    if (isAdminMode) {
                        viewModel.lockAdminMode()
                        Toast.makeText(context, "Mode Petugas dikunci.", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.refreshLockoutStatus()
                        showAdminPinDialog = true
                    }
                },
                onOpenInfo = { viewModel.navigateTo(AppScreen.HOSPITAL_INFO) },
                onOpenSecurityCenter = {
                    viewModel.refreshSecurityAudit()
                    showSecurityCenterDialog = true
                }
            )
        },
        bottomBar = {
            AppBottomNavBar(
                currentScreen = currentScreen,
                onNavigate = { screen -> viewModel.navigateTo(screen) }
            )
        }
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)

        when (currentScreen) {
            AppScreen.HOME -> {
                HomeScreen(
                    complaints = allComplaints,
                    onNavigate = { screen -> viewModel.navigateTo(screen) },
                    onSelectComplaint = { ticket ->
                        viewModel.selectTicket(ticket)
                    },
                    onSelectCategory = { cat ->
                        viewModel.setCategoryFilter(cat)
                    },
                    isSyncingFeed = isSyncingFeed,
                    syncStatusMessage = syncStatusMessage,
                    onRefreshFeed = {
                        viewModel.refreshFeed { _, msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = contentModifier
                )
            }

            AppScreen.DASHBOARD_EVALUASI -> {
                DashboardEvaluasiScreen(
                    stats = dashboardStats,
                    pivotRows = pivotData.first,
                    grandPivot = pivotData.second,
                    appsScriptUrl = appsScriptUrl,
                    onUrlChange = { viewModel.setAppsScriptUrl(it) },
                    onSyncAppsScript = { url, cb -> viewModel.syncWithAppsScript(url, cb) },
                    onRunAutomation = { cb -> viewModel.runAutomation(cb) },
                    modifier = contentModifier
                )
            }

            AppScreen.CREATE_COMPLAINT -> {
                CreateComplaintScreen(
                    formState = formState,
                    onFormChange = { title, category, location, urgency, name, phone, email, mrn, anon, desc, note ->
                        viewModel.updateForm(
                            title = title,
                            category = category,
                            location = location,
                            urgency = urgency,
                            reporterName = name,
                            reporterPhone = phone,
                            reporterEmail = email,
                            medicalRecordNumber = mrn,
                            isAnonymous = anon,
                            description = desc,
                            evidenceNote = note
                        )
                    },
                    onSubmit = { onSuccess ->
                        viewModel.submitComplaint(onSuccess)
                    },
                    onNavigate = { screen -> viewModel.navigateTo(screen) },
                    onResetForm = { viewModel.resetForm() },
                    modifier = contentModifier
                )
            }

            AppScreen.TRACK_TICKET, AppScreen.COMPLAINT_DETAIL -> {
                TrackComplaintScreen(
                    complaint = selectedComplaint,
                    discussions = selectedDiscussions,
                    trackingInput = trackingInput,
                    onInputChange = { viewModel.setTrackingInput(it) },
                    onSearchTicket = { ticket -> viewModel.selectTicket(ticket) },
                    chatInput = chatInput,
                    onChatInputChange = { viewModel.setChatMessageInput(it) },
                    onSendMessage = { isStaff ->
                        viewModel.sendDiscussionMessage(isStaff) { _, msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    isSendingReply = isSendingReply,
                    availableTickets = allComplaints.take(5).map { it.ticketNumber },
                    isAdminMode = isAdminMode,
                    onOpenAdminDialog = { showAdminDialog = true },
                    onSubmitRating = { rating, review ->
                        selectedTicket?.let { ticket ->
                            viewModel.submitSatisfactionSurvey(ticket, rating, review)
                        }
                    },
                    modifier = contentModifier
                )
            }

            AppScreen.MY_COMPLAINTS -> {
                ComplaintListScreen(
                    complaints = filteredComplaints,
                    searchQuery = searchFilter,
                    onSearchChange = { viewModel.setSearchFilter(it) },
                    selectedCategory = categoryFilter,
                    onCategorySelect = { viewModel.setCategoryFilter(it) },
                    selectedStatus = statusFilter,
                    onStatusSelect = { viewModel.setStatusFilter(it) },
                    selectedBulanTahun = bulanTahunFilter,
                    onBulanTahunSelect = { viewModel.setBulanTahunFilter(it) },
                    availableBulanTahunList = availableBulanTahunList,
                    archiveTabFilter = archiveTabFilter,
                    onArchiveTabChange = { viewModel.setArchiveTabFilter(it) },
                    onSelectComplaint = { ticket -> viewModel.selectTicket(ticket) },
                    onNavigate = { screen -> viewModel.navigateTo(screen) },
                    isSyncingFeed = isSyncingFeed,
                    onRefreshFeed = {
                        viewModel.refreshFeed { _, msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = contentModifier
                )
            }

            AppScreen.HOSPITAL_INFO -> {
                HospitalInfoScreen(
                    onOpenSecurityCenter = {
                        viewModel.refreshSecurityAudit()
                        showSecurityCenterDialog = true
                    },
                    modifier = contentModifier
                )
            }
        }

        // Admin Action Sheet / Dialog
        if (showAdminDialog && selectedComplaint != null) {
            AdminDialog(
                complaint = selectedComplaint!!,
                onDismiss = { showAdminDialog = false },
                onSave = { newStatus, newUnit, responseContent ->
                    selectedComplaint?.let { c ->
                        viewModel.updateComplaintByAdmin(
                            ticketNumber = c.ticketNumber,
                            newStatus = newStatus,
                            newUnit = newUnit,
                            responseContent = responseContent
                        )
                    }
                }
            )
        }

        if (showAdminPinDialog) {
            AdminPinDialog(
                isPinConfigured = isAdminPinConfigured,
                lockoutSeconds = adminLockoutSeconds,
                onConfigurePin = { pin ->
                    val res = viewModel.configureAdminPin(pin)
                    if (res.isSuccess) {
                        Toast.makeText(context, "PIN Petugas disimpan & Mode Petugas aktif.", Toast.LENGTH_SHORT).show()
                    }
                    res
                },
                onVerifyPin = { pin ->
                    val res = viewModel.unlockAdminMode(pin)
                    if (res is com.example.security.PinVerificationResult.Success) {
                        Toast.makeText(context, "Verifikasi berhasil. Mode Petugas aktif.", Toast.LENGTH_SHORT).show()
                    }
                    res
                },
                onDismiss = { showAdminPinDialog = false }
            )
        }

        if (showSecurityCenterDialog) {
            SecurityCenterDialog(
                auditReport = securityAuditReport,
                isScreenPrivacyEnabled = isScreenPrivacyEnabled,
                onToggleScreenPrivacy = { enabled ->
                    viewModel.toggleScreenPrivacy(enabled)
                    Toast.makeText(
                        context,
                        if (enabled) "Anti-Screenshot (FLAG_SECURE) diaktifkan." else "Mode Privasi Layar dimatikan.",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                isAdminPinConfigured = isAdminPinConfigured,
                isAdminMode = isAdminMode,
                onOpenAdminAuth = {
                    if (isAdminMode) {
                        viewModel.lockAdminMode()
                        Toast.makeText(context, "Mode Petugas dikunci.", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.refreshLockoutStatus()
                        showAdminPinDialog = true
                    }
                },
                onRefreshAudit = {
                    viewModel.refreshSecurityAudit()
                    Toast.makeText(context, "Audit perlindungan siber diperbarui.", Toast.LENGTH_SHORT).show()
                },
                onDismiss = { showSecurityCenterDialog = false }
            )
        }
    }
}
