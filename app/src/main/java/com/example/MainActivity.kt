package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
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
import com.example.ui.screens.ComplaintListScreen
import com.example.ui.screens.CreateComplaintScreen
import com.example.ui.screens.DashboardEvaluasiScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HospitalInfoScreen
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
    val isSyncingFeed by viewModel.isSyncingFeed.collectAsStateWithLifecycle()
    val syncStatusMessage by viewModel.syncStatusMessage.collectAsStateWithLifecycle()
    val isSendingReply by viewModel.isSendingReply.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showAdminDialog by remember { mutableStateOf(false) }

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
                onToggleAdmin = { viewModel.toggleAdminMode() },
                onOpenInfo = { viewModel.navigateTo(AppScreen.HOSPITAL_INFO) }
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
                HospitalInfoScreen(modifier = contentModifier)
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
    }
}
