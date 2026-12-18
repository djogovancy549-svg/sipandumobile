package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.ComplaintEntity
import com.example.data.local.DiscussionEntity
import com.example.data.local.UserProfileManager
import com.example.data.model.UserProfile
import com.example.data.model.ComplaintStatus
import com.example.data.model.DashboardStats
import com.example.data.model.PivotRow
import com.example.data.model.SipanduPresets
import com.example.data.model.UrgencyLevel
import com.example.data.remote.AppsScriptClient
import com.example.data.repository.ComplaintRepository
import com.example.security.AdminSecurityManager
import com.example.security.PinVerificationResult
import com.example.security.SecurityAuditReport
import com.example.security.SecurityGuard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.random.Random

enum class AppScreen {
    WELCOME,
    HOME,
    CREATE_COMPLAINT,
    TRACK_TICKET,
    MY_COMPLAINTS,
    DASHBOARD_EVALUASI,
    HOSPITAL_INFO,
    COMPLAINT_DETAIL,
    EDIT_PROFILE
}

data class CreateFormState(
    val title: String = "",
    val category: String = SipanduPresets.primaryCategories.first(),
    val location: String = "IGD",
    val urgency: String = UrgencyLevel.SEDANG.displayName,
    val incidentDate: String = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date()),
    val incidentTime: String = SimpleDateFormat("HH:mm 'WIB'", Locale("id", "ID")).format(Date()),
    val reporterName: String = "",
    val reporterPhone: String = "",
    val reporterEmail: String = "",
    val medicalRecordNumber: String = "",
    val isAnonymous: Boolean = false,
    val description: String = "",
    val evidenceNote: String = "",
    val errors: Map<String, String> = emptyMap(),
    val isSubmitting: Boolean = false,
    val submitError: String? = null,
    val submitSuccessMessage: String? = null,
    val aiReply: String? = null,
    val createdTicket: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class ComplaintViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ComplaintRepository
    private val securityManager = AdminSecurityManager(application)
    private val profileManager = UserProfileManager(application)
    private val themePreferencesManager = com.example.data.local.ThemePreferencesManager(application)

    // User Profile & Personal Complaints
    private val _userProfile = MutableStateFlow(profileManager.getUserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _userTicketNumbers = MutableStateFlow(profileManager.getUserTicketNumbers())
    val userTicketNumbers: StateFlow<Set<String>> = _userTicketNumbers.asStateFlow()

    // Theme & Dark Mode Settings
    private val _themeMode = MutableStateFlow(themePreferencesManager.getThemeMode())
    val themeMode: StateFlow<com.example.data.model.AppThemeMode> = _themeMode.asStateFlow()

    private val _colorPalette = MutableStateFlow(themePreferencesManager.getColorPalette())
    val colorPalette: StateFlow<com.example.data.model.ColorPaletteStyle> = _colorPalette.asStateFlow()

    fun setThemeMode(mode: com.example.data.model.AppThemeMode) {
        themePreferencesManager.setThemeMode(mode)
        _themeMode.value = mode
    }

    fun setColorPalette(palette: com.example.data.model.ColorPaletteStyle) {
        themePreferencesManager.setColorPalette(palette)
        _colorPalette.value = palette
    }

    // Google Apps Script Connection URL tertanam langsung di kode (tidak ditampilkan ke pengguna)
    private val embeddedAppsScriptUrl: String = AppsScriptClient.DEFAULT_APPS_SCRIPT_URL

    private val _isSyncingFeed = MutableStateFlow(false)
    val isSyncingFeed: StateFlow<Boolean> = _isSyncingFeed.asStateFlow()

    private val _syncStatusMessage = MutableStateFlow<String?>(null)
    val syncStatusMessage: StateFlow<String?> = _syncStatusMessage.asStateFlow()

    private val _isScreenPrivacyEnabled = MutableStateFlow(securityManager.isScreenPrivacyEnabled())
    val isScreenPrivacyEnabled: StateFlow<Boolean> = _isScreenPrivacyEnabled.asStateFlow()

    private val _securityAuditReport = MutableStateFlow(
        SecurityGuard.runSecurityAudit(
            context = application,
            isScreenPrivacyEnabled = securityManager.isScreenPrivacyEnabled()
        )
    )
    val securityAuditReport: StateFlow<SecurityAuditReport> = _securityAuditReport.asStateFlow()

    private val _lastComplaintTimeMs = MutableStateFlow(profileManager.getLastComplaintTime())
    private val _cooldownRemainingMillis = MutableStateFlow(profileManager.getRemainingCooldownMillis())
    val cooldownRemainingMillis: StateFlow<Long> = _cooldownRemainingMillis.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application, viewModelScope)
        repository = ComplaintRepository(database.complaintDao())
        viewModelScope.launch(Dispatchers.IO) {
            val ownTickets = profileManager.getUserTicketNumbers()
            repository.retainOnlyUserTickets(ownTickets)
            if (ownTickets.isNotEmpty()) {
                refreshFeedInternal(silent = true)
            }
        }
        // Live 1-second ticker for the 12-hour anti-spam cooldown
        viewModelScope.launch {
            _lastComplaintTimeMs.collectLatest { lastTime ->
                if (lastTime <= 0L) {
                    _cooldownRemainingMillis.value = 0L
                } else {
                    while (true) {
                        val remaining = computeRemainingCooldown(lastTime)
                        _cooldownRemainingMillis.value = remaining
                        if (remaining <= 0L) break
                        delay(1000L)
                    }
                }
            }
        }
        // Restore cooldown anchor if user tickets exist within the last 12 hours
        viewModelScope.launch(Dispatchers.IO) {
            repository.allComplaints.collectLatest { list ->
                val userTickets = profileManager.getUserTicketNumbers()
                val now = System.currentTimeMillis()
                val latestUserSubmitTime = list
                    .filter { userTickets.contains(it.ticketNumber) }
                    .maxOfOrNull { maxOf(it.createdAt, it.timeStamp) }
                    ?: 0L
                if (latestUserSubmitTime > _lastComplaintTimeMs.value &&
                    (now - latestUserSubmitTime) in 0L until UserProfileManager.COOLDOWN_DURATION_MILLIS
                ) {
                    profileManager.setLastComplaintTime(latestUserSubmitTime)
                    _lastComplaintTimeMs.value = latestUserSubmitTime
                }
            }
        }
    }

    private fun computeRemainingCooldown(lastTimeMs: Long): Long {
        if (lastTimeMs <= 0L) return 0L
        val elapsed = System.currentTimeMillis() - lastTimeMs
        if (elapsed < 0L) return UserProfileManager.COOLDOWN_DURATION_MILLIS
        val remaining = UserProfileManager.COOLDOWN_DURATION_MILLIS - elapsed
        return if (remaining > 0L) remaining else 0L
    }

    // Navigation Stack / Screen
    private val _currentScreen = MutableStateFlow(AppScreen.WELCOME)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val screenHistory = mutableListOf<AppScreen>()

    fun navigateTo(screen: AppScreen) {
        if (_currentScreen.value != screen) {
            screenHistory.add(_currentScreen.value)
            _currentScreen.value = screen
        }
    }

    fun navigateBack(): Boolean {
        if (screenHistory.isNotEmpty()) {
            _currentScreen.value = screenHistory.removeAt(screenHistory.size - 1)
            return true
        }
        return false
    }

    // Complaints list
    val allComplaints: StateFlow<List<ComplaintEntity>> = repository.allComplaints
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val archivedComplaints: StateFlow<List<ComplaintEntity>> = repository.archivedComplaints
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtering & Search
    private val _searchFilter = MutableStateFlow("")
    val searchFilter: StateFlow<String> = _searchFilter.asStateFlow()

    private val _categoryFilter = MutableStateFlow<String?>(null)
    val categoryFilter: StateFlow<String?> = _categoryFilter.asStateFlow()

    private val _statusFilter = MutableStateFlow<String?>(null)
    val statusFilter: StateFlow<String?> = _statusFilter.asStateFlow()

    private val _bulanTahunFilter = MutableStateFlow<String?>(null)
    val bulanTahunFilter: StateFlow<String?> = _bulanTahunFilter.asStateFlow()

    private val _archiveTabFilter = MutableStateFlow("ALL") // "ALL", "ARCHIVE", "ACTIVE"
    val archiveTabFilter: StateFlow<String> = _archiveTabFilter.asStateFlow()

    val userComplaints: StateFlow<List<ComplaintEntity>> = combine(
        allComplaints,
        _userTicketNumbers
    ) { list, tickets ->
        if (tickets.isEmpty()) emptyList()
        else list.filter { item -> tickets.contains(item.ticketNumber) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availableBulanTahunList: StateFlow<List<String>> = userComplaints.map { list ->
        list.map { it.bulanTahun }.filter { it.isNotBlank() }.distinct()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private data class FilterState(
        val search: String,
        val category: String?,
        val status: String?,
        val bulanTahun: String?,
        val tab: String
    )

    private val filterState = combine(
        combine(_searchFilter, _categoryFilter) { s, c -> Pair(s, c) },
        combine(_statusFilter, _bulanTahunFilter) { st, bt -> Pair(st, bt) },
        _archiveTabFilter
    ) { (s, c), (st, bt), tab ->
        FilterState(s, c, st, bt, tab)
    }

    val filteredComplaints: StateFlow<List<ComplaintEntity>> = combine(
        userComplaints,
        filterState
    ) { list, filter ->
        list.filter { item ->
            val matchesTab = when (filter.tab) {
                "ARCHIVE" -> item.isArchived
                "ACTIVE" -> !item.isArchived
                else -> true
            }

            val matchesSearch = filter.search.isBlank() ||
                item.ticketNumber.contains(filter.search, ignoreCase = true) ||
                item.title.contains(filter.search, ignoreCase = true) ||
                item.description.contains(filter.search, ignoreCase = true) ||
                item.reporterName.contains(filter.search, ignoreCase = true) ||
                item.category.contains(filter.search, ignoreCase = true) ||
                item.location.contains(filter.search, ignoreCase = true)

            val matchesCategory = filter.category == null || item.category.equals(filter.category, ignoreCase = true)
            val matchesStatus = filter.status == null || item.status.contains(filter.status, ignoreCase = true)
            val matchesBulanTahun = filter.bulanTahun == null || item.bulanTahun == filter.bulanTahun

            matchesTab && matchesSearch && matchesCategory && matchesStatus && matchesBulanTahun
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchFilter(query: String) { _searchFilter.value = query }
    fun setCategoryFilter(category: String?) { _categoryFilter.value = if (_categoryFilter.value == category) null else category }
    fun setStatusFilter(status: String?) { _statusFilter.value = if (_statusFilter.value == status) null else status }
    fun setBulanTahunFilter(bt: String?) { _bulanTahunFilter.value = if (_bulanTahunFilter.value == bt) null else bt }
    fun setArchiveTabFilter(tab: String) { _archiveTabFilter.value = tab }

    // Dashboard Analytics & Stats (khusus data riwayat milik pengguna sendiri)
    val dashboardStats: StateFlow<DashboardStats> = userComplaints.map { list ->
        val bulanNama = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
        val bulananMap = bulanNama.associateWith { 0 }.toMutableMap()
        val triwulanMap = mutableMapOf("Q1" to 0, "Q2" to 0, "Q3" to 0, "Q4" to 0)
        val tahunanMap = mutableMapOf<String, Int>()
        val kategoriMap = mutableMapOf<String, Int>()

        val cal = Calendar.getInstance()
        list.forEach { item ->
            cal.timeInMillis = item.tanggalRaw
            val m = cal.get(Calendar.MONTH)
            val y = cal.get(Calendar.YEAR).toString()

            val bName = bulanNama.getOrElse(m) { "Jan" }
            bulananMap[bName] = (bulananMap[bName] ?: 0) + 1

            when (m) {
                in 0..2 -> triwulanMap["Q1"] = (triwulanMap["Q1"] ?: 0) + 1
                in 3..5 -> triwulanMap["Q2"] = (triwulanMap["Q2"] ?: 0) + 1
                in 6..8 -> triwulanMap["Q3"] = (triwulanMap["Q3"] ?: 0) + 1
                in 9..11 -> triwulanMap["Q4"] = (triwulanMap["Q4"] ?: 0) + 1
            }

            tahunanMap[y] = (tahunanMap[y] ?: 0) + 1
            val kat = item.category.ifBlank { "Lainnya" }
            kategoriMap[kat] = (kategoriMap[kat] ?: 0) + 1
        }

        val maxBulan = bulananMap.maxByOrNull { it.value }
        val maxBulanStr = if (maxBulan != null && maxBulan.value > 0) "${maxBulan.key} (${maxBulan.value})" else "-"

        val maxTriwulan = triwulanMap.maxByOrNull { it.value }
        val maxTriwulanStr = if (maxTriwulan != null && maxTriwulan.value > 0) "${maxTriwulan.key} (${maxTriwulan.value})" else "-"

        DashboardStats(
            total = list.size,
            bulanan = bulananMap,
            triwulan = triwulanMap,
            tahunan = tahunanMap,
            kategori = kategoriMap,
            bulanTertinggi = maxBulanStr,
            triwulanTertinggi = maxTriwulanStr
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

    // Pivot Table Matrix (Kategori x Q1..Q4)
    val pivotTableData: StateFlow<Pair<List<PivotRow>, PivotRow>> = userComplaints.map { list ->
        val cal = Calendar.getInstance()
        val kategoriSet = list.map { it.category.ifBlank { "Lainnya" } }.distinct().sorted()

        val rows = mutableListOf<PivotRow>()
        var grandQ1 = 0
        var grandQ2 = 0
        var grandQ3 = 0
        var grandQ4 = 0

        kategoriSet.forEach { kat ->
            var q1 = 0; var q2 = 0; var q3 = 0; var q4 = 0
            list.filter { (it.category.ifBlank { "Lainnya" }) == kat }.forEach { item ->
                cal.timeInMillis = item.tanggalRaw
                when (cal.get(Calendar.MONTH)) {
                    in 0..2 -> q1++
                    in 3..5 -> q2++
                    in 6..8 -> q3++
                    in 9..11 -> q4++
                }
            }
            val total = q1 + q2 + q3 + q4
            grandQ1 += q1; grandQ2 += q2; grandQ3 += q3; grandQ4 += q4
            rows.add(PivotRow(kat, q1, q2, q3, q4, total))
        }

        val grandTotal = grandQ1 + grandQ2 + grandQ3 + grandQ4
        val grandRow = PivotRow("Total Keseluruhan", grandQ1, grandQ2, grandQ3, grandQ4, grandTotal)

        Pair(rows, grandRow)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Pair(emptyList(), PivotRow("", 0, 0, 0, 0, 0)))

    private suspend fun refreshFeedInternal(silent: Boolean): Result<Int> {
        val ownTickets = profileManager.getUserTicketNumbers()
        if (ownTickets.isEmpty()) {
            _syncStatusMessage.value = if (!silent) "Belum ada pengaduan yang Anda catat." else null
            return Result.success(0)
        }
        _isSyncingFeed.value = true
        val result = repository.syncFeedFromAppsScript(embeddedAppsScriptUrl, ownTickets)
        _isSyncingFeed.value = false
        result.fold(
            onSuccess = { count ->
                _syncStatusMessage.value = if (count > 0) {
                    "Pembaruan status $count pengaduan Anda dimuat"
                } else {
                    "Riwayat pengaduan Anda sudah terbaru"
                }
            },
            onFailure = { err ->
                if (!silent) {
                    _syncStatusMessage.value = "Gagal memuat pembaruan: ${err.message ?: "Periksa koneksi internet"}"
                }
            }
        )
        return result
    }

    fun refreshFeed(onResult: ((Boolean, String) -> Unit)? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            val ownTickets = profileManager.getUserTicketNumbers()
            if (ownTickets.isEmpty()) {
                withContext(Dispatchers.Main) {
                    onResult?.invoke(true, "Belum ada pengaduan yang Anda buat di perangkat ini.")
                }
                return@launch
            }
            val result = refreshFeedInternal(silent = false)
            withContext(Dispatchers.Main) {
                result.fold(
                    onSuccess = { count ->
                        val msg = if (count > 0) {
                            "Berhasil memperbarui status $count pengaduan milik Anda."
                        } else {
                            "Data pengaduan Anda sudah paling baru."
                        }
                        onResult?.invoke(true, msg)
                    },
                    onFailure = { err ->
                        onResult?.invoke(false, "Gagal memuat pembaruan: ${err.message ?: "Periksa koneksi internet"}")
                    }
                )
            }
        }
    }

    // Automation Runner
    fun runAutomation(onComplete: (archivedCount: Int, deletedCount: Int) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val (archived, deleted) = repository.runAutomationTasks()
            withContext(Dispatchers.Main) {
                onComplete(archived, deleted)
            }
        }
    }

    // Apps Script Sync (hanya untuk tiket milik pengguna sendiri)
    fun syncWithAppsScript(onResult: (Boolean, String) -> Unit) {
        val ownTickets = profileManager.getUserTicketNumbers()
        if (ownTickets.isEmpty()) {
            onResult(true, "Belum ada pengaduan milik Anda untuk disinkronkan.")
            return
        }
        val validatedUrl = SecurityGuard.validateAppsScriptUrl(embeddedAppsScriptUrl).getOrElse { err ->
            onResult(false, err.message ?: "Konfigurasi koneksi server tidak valid.")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val result = repository.syncWithAppsScript(validatedUrl, ownTickets)
            withContext(Dispatchers.Main) {
                result.fold(
                    onSuccess = { count ->
                        onResult(true, "Berhasil menyinkronkan $count pembaruan pengaduan Anda.")
                    },
                    onFailure = { err ->
                        onResult(false, "Sinkronisasi data gagal: ${err.message ?: "Periksa koneksi internet Anda"}")
                    }
                )
            }
        }
    }

    // Ticket Selection & Tracking
    private val _selectedTicketNumber = MutableStateFlow<String?>(null)
    val selectedTicketNumber: StateFlow<String?> = _selectedTicketNumber.asStateFlow()

    private val _trackingInput = MutableStateFlow("")
    val trackingInput: StateFlow<String> = _trackingInput.asStateFlow()

    fun setTrackingInput(input: String) { _trackingInput.value = input }
    fun selectTicket(ticket: String) {
        _selectedTicketNumber.value = ticket
        _trackingInput.value = ticket
    }

    val selectedComplaint: StateFlow<ComplaintEntity?> = combine(
        _selectedTicketNumber,
        _userTicketNumbers
    ) { ticket, ownTickets ->
        if (ticket.isNullOrBlank() || !ownTickets.contains(ticket)) null else ticket
    }.flatMapLatest { ticket ->
        if (ticket == null) flowOf(null)
        else repository.getComplaintByTicket(ticket)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val selectedDiscussions: StateFlow<List<DiscussionEntity>> = combine(
        _selectedTicketNumber,
        _userTicketNumbers
    ) { ticket, ownTickets ->
        if (ticket.isNullOrBlank() || !ownTickets.contains(ticket)) null else ticket
    }.flatMapLatest { ticket ->
        if (ticket == null) flowOf(emptyList())
        else repository.getDiscussions(ticket)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Chat / Reply to Google Sheet
    private val _chatMessageInput = MutableStateFlow("")
    val chatMessageInput: StateFlow<String> = _chatMessageInput.asStateFlow()

    private val _isSendingReply = MutableStateFlow(false)
    val isSendingReply: StateFlow<Boolean> = _isSendingReply.asStateFlow()

    fun setChatMessageInput(text: String) { _chatMessageInput.value = text }

    fun sendDiscussionMessage(
        isStaff: Boolean = false,
        onResult: ((Boolean, String) -> Unit)? = null
    ) {
        val ticket = _selectedTicketNumber.value ?: return
        val sanitizedMessage = SecurityGuard.sanitizeForSheet(
            _chatMessageInput.value,
            SecurityGuard.MAX_REPLY_LENGTH
        )
        if (sanitizedMessage.isBlank() || _isSendingReply.value) return

        SecurityGuard.checkReplyRateLimit().onFailure { err ->
            onResult?.invoke(false, err.message ?: "Tunggu beberapa saat sebelum membalas.")
            return
        }

        val complaint = selectedComplaint.value
        val sender = if (isStaff) "Petugas UPM RSUD" else (complaint?.reporterName?.ifBlank { "Pelapor" } ?: "Pelapor")

        _isSendingReply.value = true
        viewModelScope.launch(Dispatchers.IO) {
            val result = repository.replyToSheet(
                webAppUrl = embeddedAppsScriptUrl,
                ticketNumber = ticket,
                senderName = sender,
                isHospitalStaff = isStaff,
                message = sanitizedMessage
            )
            _isSendingReply.value = false
            withContext(Dispatchers.Main) {
                result.fold(
                    onSuccess = { msg ->
                        SecurityGuard.recordReplySuccess()
                        _chatMessageInput.value = ""
                        onResult?.invoke(true, msg)
                    },
                    onFailure = { err ->
                        onResult?.invoke(false, "Gagal mengirim balasan ke Google Sheet: ${err.message ?: "Cek koneksi internet"}")
                    }
                )
            }
        }
    }

    // Create Form
    private val _formState = MutableStateFlow(
        CreateFormState(
            reporterName = profileManager.getUserProfile().fullName,
            reporterPhone = profileManager.getUserProfile().phone,
            reporterEmail = profileManager.getUserProfile().email
        )
    )
    val formState: StateFlow<CreateFormState> = _formState.asStateFlow()

    fun updateForm(
        title: String? = null,
        category: String? = null,
        location: String? = null,
        urgency: String? = null,
        reporterName: String? = null,
        reporterPhone: String? = null,
        reporterEmail: String? = null,
        medicalRecordNumber: String? = null,
        isAnonymous: Boolean? = null,
        description: String? = null,
        evidenceNote: String? = null
    ) {
        _formState.value = _formState.value.copy(
            title = title ?: _formState.value.title,
            category = category ?: _formState.value.category,
            location = location ?: _formState.value.location,
            urgency = urgency ?: _formState.value.urgency,
            reporterName = reporterName ?: _formState.value.reporterName,
            reporterPhone = reporterPhone ?: _formState.value.reporterPhone,
            reporterEmail = reporterEmail ?: _formState.value.reporterEmail,
            medicalRecordNumber = medicalRecordNumber ?: _formState.value.medicalRecordNumber,
            isAnonymous = isAnonymous ?: _formState.value.isAnonymous,
            description = description ?: _formState.value.description,
            evidenceNote = evidenceNote ?: _formState.value.evidenceNote,
            errors = emptyMap(),
            submitError = null
        )
    }

    fun getRemainingCooldownMillis(): Long {
        val memRemaining = computeRemainingCooldown(_lastComplaintTimeMs.value)
        val prefRemaining = profileManager.getRemainingCooldownMillis()
        return maxOf(memRemaining, prefRemaining)
    }

    fun submitComplaint(onSuccess: (String) -> Unit) {
        val current = _formState.value
        if (current.isSubmitting) return

        val remainingCooldown = getRemainingCooldownMillis()
        if (remainingCooldown > 0L) {
            _cooldownRemainingMillis.value = remainingCooldown
            val totalSeconds = (remainingCooldown + 999L) / 1000L
            val hours = totalSeconds / 3600
            val minutes = (totalSeconds % 3600) / 60
            val seconds = totalSeconds % 60
            _formState.value = current.copy(
                submitError = "Harap tunggu ${hours} jam ${minutes} menit ${seconds} detik lagi sebelum membuat pengaduan baru (Jeda ${UserProfileManager.COOLDOWN_HOURS} jam untuk mencegah spam)."
            )
            return
        }

        SecurityGuard.checkSubmitRateLimit().onFailure { err ->
            _formState.value = current.copy(submitError = err.message)
            return
        }

        val cleanDescription = SecurityGuard.sanitizeText(current.description, SecurityGuard.MAX_DESCRIPTION_LENGTH)
        val cleanPhone = SecurityGuard.sanitizeText(current.reporterPhone, SecurityGuard.MAX_PHONE_LENGTH)

        val errors = mutableMapOf<String, String>()
        if (cleanDescription.length < 5) {
            errors["description"] = "Pesan / detail keluhan minimal 5 karakter"
        }
        if (cleanPhone.isNotBlank() && cleanPhone.length < 9) {
            errors["reporterPhone"] = "Nomor kontak minimal 9 digit"
        }

        if (errors.isNotEmpty()) {
            _formState.value = current.copy(errors = errors, submitError = null)
            return
        }

        val datePrefix = SimpleDateFormat("yyyyMM", Locale.getDefault()).format(Date())
        val randomSuffix = Random.nextInt(1000, 9999)
        val generatedTicket = "RSUD-$datePrefix-$randomSuffix"

        val cleanReporterName = SecurityGuard.sanitizeForSheet(current.reporterName, SecurityGuard.MAX_NAME_LENGTH)
        val isEffectivelyAnonymous = current.isAnonymous || cleanReporterName.isBlank()
        val effectiveName = if (isEffectivelyAnonymous) "Anonim" else cleanReporterName
        val cleanTitleInput = SecurityGuard.sanitizeText(current.title, SecurityGuard.MAX_TITLE_LENGTH)
        val effectiveTitle = cleanTitleInput.ifBlank {
            val firstLine = cleanDescription.lines().firstOrNull { it.isNotBlank() } ?: cleanDescription
            if (firstLine.length > 65) firstLine.take(62) + "..." else firstLine
        }

        val bulanNama = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
        val cal = Calendar.getInstance()
        val currentBulanTahun = "${bulanNama[cal.get(Calendar.MONTH)]} ${cal.get(Calendar.YEAR)}"

        val newComplaint = ComplaintEntity(
            ticketNumber = generatedTicket,
            reporterName = effectiveName,
            category = SecurityGuard.sanitizeForSheet(current.category, SecurityGuard.MAX_TITLE_LENGTH),
            title = effectiveTitle,
            description = cleanDescription,
            responseType = "",
            officialResponse = "Laporan telah berhasil masuk ke server Google Sheet RSUD Aeramo dan sedang diproses petugas.",
            timeStamp = System.currentTimeMillis(),
            bulanTahun = currentBulanTahun,
            isArchived = false,
            location = SecurityGuard.sanitizeText(current.location, SecurityGuard.MAX_LOCATION_LENGTH).ifBlank { "Tidak Disebutkan" },
            urgency = current.urgency,
            incidentDate = current.incidentDate,
            incidentTime = current.incidentTime,
            reporterPhone = cleanPhone,
            reporterEmail = SecurityGuard.sanitizeText(current.reporterEmail, 80),
            medicalRecordNumber = SecurityGuard.sanitizeText(current.medicalRecordNumber, SecurityGuard.MAX_MRN_LENGTH),
            isAnonymous = isEffectivelyAnonymous,
            evidenceNote = SecurityGuard.sanitizeText(current.evidenceNote, SecurityGuard.MAX_EVIDENCE_LENGTH),
            status = ComplaintStatus.SEDANG_DIPROSES.displayName,
            assignedUnit = "Unit Pengaduan Masyarakat (UPM) RSUD",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )

        _formState.value = current.copy(isSubmitting = true, submitError = null)

        viewModelScope.launch(Dispatchers.IO) {
            val result = repository.submitComplaintToSheet(embeddedAppsScriptUrl, newComplaint)
            withContext(Dispatchers.Main) {
                result.fold(
                    onSuccess = { response ->
                        val submittedAt = System.currentTimeMillis()
                        SecurityGuard.recordSubmitSuccess()
                        profileManager.addUserTicketNumber(generatedTicket)
                        profileManager.setLastComplaintTime(submittedAt)
                        _lastComplaintTimeMs.value = submittedAt
                        _cooldownRemainingMillis.value = UserProfileManager.COOLDOWN_DURATION_MILLIS
                        _userTicketNumbers.value = profileManager.getUserTicketNumbers()
                        _formState.value = CreateFormState(
                            reporterName = _userProfile.value.fullName,
                            reporterPhone = _userProfile.value.phone,
                            reporterEmail = _userProfile.value.email,
                            createdTicket = generatedTicket,
                            submitSuccessMessage = response.message,
                            aiReply = response.aiReply
                        )
                        selectTicket(generatedTicket)
                        onSuccess(generatedTicket)
                    },
                    onFailure = { err ->
                        _formState.value = current.copy(
                            isSubmitting = false,
                            submitError = "Gagal mengirim laporan ke Google Sheet: ${err.message ?: "Periksa koneksi internet Anda"}"
                        )
                    }
                )
            }
        }
    }

    fun resetForm() {
        val prof = _userProfile.value
        _formState.value = CreateFormState(
            reporterName = prof.fullName,
            reporterPhone = prof.phone,
            reporterEmail = prof.email
        )
    }

    fun updateUserProfile(profile: UserProfile) {
        profileManager.saveUserProfile(profile)
        _userProfile.value = profile
        if (_formState.value.reporterName.isBlank() || _formState.value.reporterName == "Anonim") {
            _formState.value = _formState.value.copy(
                reporterName = profile.fullName,
                reporterPhone = profile.phone,
                reporterEmail = profile.email
            )
        }
    }

    fun submitSatisfactionSurvey(ticketNumber: String, rating: Int, review: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.submitSatisfactionReview(ticketNumber, rating, review)
        }
    }

    // Cyber Security & Screen Privacy Controls
    fun toggleScreenPrivacy(enabled: Boolean) {
        securityManager.setScreenPrivacyEnabled(enabled)
        _isScreenPrivacyEnabled.value = enabled
        refreshSecurityAudit()
    }

    fun refreshSecurityAudit() {
        _securityAuditReport.value = SecurityGuard.runSecurityAudit(
            context = getApplication(),
            isScreenPrivacyEnabled = securityManager.isScreenPrivacyEnabled()
        )
    }
}
