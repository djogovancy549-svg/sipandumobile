package com.example

import android.app.Activity
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.ui.Alignment
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import com.example.ui.components.AppBottomNavBar
import com.example.ui.components.AppSideDrawer
import com.example.ui.components.AppTopHeader
import com.example.ui.screens.ComplaintListScreen
import com.example.ui.screens.CreateComplaintScreen
import com.example.ui.screens.DashboardEvaluasiScreen
import com.example.ui.screens.EditProfileScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HospitalInfoScreen
import com.example.ui.screens.SecurityCenterDialog
import com.example.ui.screens.ThemeSettingsDialog
import com.example.ui.screens.TrackComplaintScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.ComplaintViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: ComplaintViewModel = viewModel()
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val colorPalette by viewModel.colorPalette.collectAsStateWithLifecycle()

            MyApplicationTheme(
                themeMode = themeMode,
                colorPalette = colorPalette
            ) {
                MainApp(viewModel = viewModel)
            }
        }
    }
}


@OptIn(ExperimentalLayoutApi::class)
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

    val selectedTicket by viewModel.selectedTicketNumber.collectAsStateWithLifecycle()
    val selectedComplaint by viewModel.selectedComplaint.collectAsStateWithLifecycle()
    val selectedDiscussions by viewModel.selectedDiscussions.collectAsStateWithLifecycle()
    val trackingInput by viewModel.trackingInput.collectAsStateWithLifecycle()
    val chatInput by viewModel.chatMessageInput.collectAsStateWithLifecycle()

    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val isScreenPrivacyEnabled by viewModel.isScreenPrivacyEnabled.collectAsStateWithLifecycle()
    val securityAuditReport by viewModel.securityAuditReport.collectAsStateWithLifecycle()
    val isSyncingFeed by viewModel.isSyncingFeed.collectAsStateWithLifecycle()
    val syncStatusMessage by viewModel.syncStatusMessage.collectAsStateWithLifecycle()
    val isSendingReply by viewModel.isSendingReply.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val userComplaints by viewModel.userComplaints.collectAsStateWithLifecycle()
    val cooldownRemainingMillis by viewModel.cooldownRemainingMillis.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val colorPalette by viewModel.colorPalette.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    var showSecurityCenterDialog by remember { mutableStateOf(false) }
    var showThemeSettingsDialog by remember { mutableStateOf(false) }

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
    BackHandler(enabled = drawerState.isOpen) {
        coroutineScope.launch { drawerState.close() }
    }

    BackHandler(enabled = currentScreen != AppScreen.WELCOME && !drawerState.isOpen) {
        if (!viewModel.navigateBack()) {
            viewModel.navigateTo(AppScreen.WELCOME)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = currentScreen != AppScreen.WELCOME,
        drawerContent = {
            AppSideDrawer(
                currentScreen = currentScreen,
                userProfile = userProfile,
                userComplaintCount = userComplaints.size,
                onNavigate = { screen ->
                    coroutineScope.launch { drawerState.close() }
                    viewModel.navigateTo(screen)
                },
                onOpenEditProfile = {
                    coroutineScope.launch { drawerState.close() }
                    viewModel.navigateTo(AppScreen.EDIT_PROFILE)
                },
                onOpenSecurityCenter = {
                    coroutineScope.launch { drawerState.close() }
                    viewModel.refreshSecurityAudit()
                    showSecurityCenterDialog = true
                },
                onOpenThemeSettings = {
                    coroutineScope.launch { drawerState.close() }
                    showThemeSettingsDialog = true
                }
            )
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                if (currentScreen != AppScreen.WELCOME && currentScreen != AppScreen.EDIT_PROFILE) {
                    AppTopHeader(
                        currentScreen = currentScreen,
                        onOpenDrawer = {
                            coroutineScope.launch { drawerState.open() }
                        },
                        onReturnToWelcome = {
                            viewModel.navigateTo(AppScreen.WELCOME)
                        },
                        onOpenProfile = {
                            viewModel.navigateTo(AppScreen.EDIT_PROFILE)
                        },
                        onOpenInfo = { viewModel.navigateTo(AppScreen.HOSPITAL_INFO) },
                        onOpenSecurityCenter = {
                            viewModel.refreshSecurityAudit()
                            showSecurityCenterDialog = true
                        }
                    )
                }
            },
        bottomBar = {
            if (currentScreen != AppScreen.WELCOME && currentScreen != AppScreen.EDIT_PROFILE) {
                AppBottomNavBar(
                    currentScreen = currentScreen,
                    onNavigate = { screen -> viewModel.navigateTo(screen) }
                )
            }
        }
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding)
            .imePadding()

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
        when (currentScreen) {
            AppScreen.WELCOME -> {
                WelcomeScreen(
                    onEnterApp = { viewModel.navigateTo(AppScreen.HOME) },
                    onOpenInfo = { viewModel.navigateTo(AppScreen.HOSPITAL_INFO) },
                    onOpenSecurityCenter = {
                        viewModel.refreshSecurityAudit()
                        showSecurityCenterDialog = true
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            AppScreen.HOME -> {
                HomeScreen(
                    complaints = userComplaints,
                    onNavigate = { screen -> viewModel.navigateTo(screen) },
                    onSelectComplaint = { ticket ->
                        viewModel.selectTicket(ticket)
                    },
                    onSelectCategory = { cat ->
                        viewModel.setCategoryFilter(cat)
                    },
                    onPrefillComplaint = { cat, loc, title ->
                        viewModel.updateForm(
                            category = cat,
                            location = loc,
                            title = title
                        )
                        viewModel.navigateTo(AppScreen.CREATE_COMPLAINT)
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
                    onSyncData = { cb -> viewModel.syncWithAppsScript(cb) },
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
                    cooldownRemainingMillis = cooldownRemainingMillis,
                    modifier = contentModifier.widthIn(max = 840.dp)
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
                    availableTickets = userComplaints.take(5).map { it.ticketNumber },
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

            AppScreen.EDIT_PROFILE -> {
                EditProfileScreen(
                    profile = userProfile,
                    onSaveProfile = { updated ->
                        viewModel.updateUserProfile(updated)
                    },
                    onNavigateBack = {
                        if (!viewModel.navigateBack()) {
                            viewModel.navigateTo(AppScreen.HOME)
                        }
                    },
                    onNavigateHome = {
                        viewModel.navigateTo(AppScreen.WELCOME)
                    },
                    modifier = Modifier.fillMaxSize().widthIn(max = 840.dp)
                )
            }
        }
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
                onRefreshAudit = {
                    viewModel.refreshSecurityAudit()
                    Toast.makeText(context, "Audit perlindungan siber diperbarui.", Toast.LENGTH_SHORT).show()
                },
                onDismiss = { showSecurityCenterDialog = false }
            )
        }

        if (showThemeSettingsDialog) {
            ThemeSettingsDialog(
                currentThemeMode = themeMode,
                currentColorPalette = colorPalette,
                onSelectThemeMode = { mode ->
                    viewModel.setThemeMode(mode)
                },
                onSelectColorPalette = { palette ->
                    viewModel.setColorPalette(palette)
                },
                onDismiss = { showThemeSettingsDialog = false }
            )
        }
    }
}
}
