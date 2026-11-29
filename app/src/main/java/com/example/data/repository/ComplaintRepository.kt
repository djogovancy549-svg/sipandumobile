package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.ComplaintDao
import com.example.data.local.ComplaintEntity
import com.example.data.local.DiscussionEntity
import com.example.data.remote.AppsScriptClient
import com.example.data.remote.SubmitComplaintResponse
import kotlinx.coroutines.flow.Flow

class ComplaintRepository(private val complaintDao: ComplaintDao) {

    val allComplaints: Flow<List<ComplaintEntity>> = complaintDao.getAllComplaints()
    val archivedComplaints: Flow<List<ComplaintEntity>> = complaintDao.getArchivedComplaints()
    val activeComplaints: Flow<List<ComplaintEntity>> = complaintDao.getActiveComplaints()

    fun getComplaintByTicket(ticketNumber: String): Flow<ComplaintEntity?> {
        return complaintDao.getComplaintByTicket(ticketNumber)
    }

    fun searchComplaints(query: String): Flow<List<ComplaintEntity>> {
        return complaintDao.searchComplaints(query)
    }

    fun getDiscussions(ticketNumber: String): Flow<List<DiscussionEntity>> {
        return complaintDao.getDiscussions(ticketNumber)
    }

    suspend fun insertComplaint(complaint: ComplaintEntity) {
        complaintDao.insertComplaint(complaint)
    }

    suspend fun insertComplaints(complaints: List<ComplaintEntity>) {
        complaintDao.insertComplaints(complaints)
    }

    suspend fun updateComplaint(complaint: ComplaintEntity) {
        complaintDao.updateComplaint(complaint)
    }

    suspend fun deleteComplaint(ticketNumber: String) {
        complaintDao.deleteComplaint(ticketNumber)
    }

    suspend fun submitSatisfactionReview(ticketNumber: String, rating: Int, review: String) {
        val existing = complaintDao.getComplaintByTicketSync(ticketNumber) ?: return
        val updated = existing.copy(
            rating = rating,
            feedbackReview = review,
            updatedAt = System.currentTimeMillis()
        )
        complaintDao.updateComplaint(updated)
    }

    suspend fun sendDiscussionMessage(
        ticketNumber: String,
        senderName: String,
        isHospitalStaff: Boolean,
        message: String
    ) {
        val discussion = DiscussionEntity(
            ticketNumber = ticketNumber,
            senderName = senderName,
            isHospitalStaff = isHospitalStaff,
            message = message,
            timestamp = System.currentTimeMillis()
        )
        complaintDao.insertDiscussion(discussion)
    }

    suspend fun replyToSheet(
        webAppUrl: String,
        ticketNumber: String,
        senderName: String,
        isHospitalStaff: Boolean,
        message: String
    ): Result<String> {
        val remoteResult = AppsScriptClient.replyComplaint(
            webAppUrl = webAppUrl,
            id = ticketNumber,
            pesan = message
        )
        return remoteResult.mapCatching { serverMsg ->
            sendDiscussionMessage(ticketNumber, senderName, isHospitalStaff, message)
            syncFeedFromAppsScript(webAppUrl)
            serverMsg
        }
    }

    suspend fun submitComplaintToSheet(
        webAppUrl: String,
        complaint: ComplaintEntity
    ): Result<SubmitComplaintResponse> {
        val fullDetail = buildString {
            if (complaint.title.isNotBlank() &&
                !complaint.description.startsWith(complaint.title, ignoreCase = true)
            ) {
                append(complaint.title)
                append(" - ")
            }
            append(complaint.description)
            if (complaint.evidenceNote.isNotBlank() &&
                complaint.evidenceNote != "Foto resep / kartu antrean"
            ) {
                append("\n(Lampiran: ${complaint.evidenceNote})")
            }
        }.trim()

        val remoteResult = AppsScriptClient.submitComplaint(
            webAppUrl = webAppUrl,
            nama = if (complaint.isAnonymous) "Anonim" else complaint.reporterName,
            kategori = complaint.category,
            ruangan = complaint.location,
            detail = fullDetail
        )

        return remoteResult.onSuccess { response ->
            val savedComplaint = if (!response.aiReply.isNullOrBlank()) {
                complaint.copy(officialResponse = response.aiReply)
            } else {
                complaint
            }
            complaintDao.insertComplaint(savedComplaint)
            syncFeedFromAppsScript(webAppUrl)
        }
    }

    suspend fun ensureSeedData() {
        if (complaintDao.countComplaints() == 0) {
            AppDatabase.populateInitialData(complaintDao)
        }
    }

    // Automation: arsipkanSetelah14Hari() & hapusPermanenSetelah6Tahun()
    suspend fun runAutomationTasks(): Pair<Int, Int> {
        val now = System.currentTimeMillis()
        val dayMillis = 86_400_000L
        val fourteenDaysMillis = 14 * dayMillis
        val sixYearsMillis = 6L * 365L * dayMillis

        val activeAnswered = complaintDao.getAnsweredActiveComplaints()
        var archivedCount = 0
        for (item in activeAnswered) {
            val selisih = now - item.timeStamp
            if (selisih >= fourteenDaysMillis) {
                complaintDao.updateComplaint(item.copy(isArchived = true, updatedAt = now))
                archivedCount++
            }
        }

        val cutoffTime = now - sixYearsMillis
        val deletedCount = complaintDao.deleteArchivedOlderThan(cutoffTime)

        return Pair(archivedCount, deletedCount)
    }

    // Sync active feed (?action=getFeed) from Google Apps Script
    suspend fun syncFeedFromAppsScript(webAppUrl: String): Result<Int> {
        val fetchResult = AppsScriptClient.fetchFeed(webAppUrl)
        return fetchResult.mapCatching { feedResult ->
            if (feedResult.complaints.isNotEmpty()) {
                complaintDao.deleteSampleActivePlaceholders()
                complaintDao.insertComplaints(feedResult.complaints)
                val groupedDiscussions = feedResult.discussions.groupBy { it.ticketNumber }
                for ((ticketId, discussions) in groupedDiscussions) {
                    complaintDao.deleteDiscussionsForTicket(ticketId)
                    complaintDao.insertDiscussions(discussions)
                }
            }
            feedResult.complaints.size
        }
    }

    // Sync archive dashboard data from Google Apps Script
    suspend fun syncWithAppsScript(webAppUrl: String): Result<Int> {
        val feedCount = syncFeedFromAppsScript(webAppUrl).getOrElse { -1 }
        val fetchResult = AppsScriptClient.fetchDashboardData(webAppUrl)
        return fetchResult.fold(
            onSuccess = { fetchedList ->
                if (fetchedList.isNotEmpty()) {
                    complaintDao.insertComplaints(fetchedList)
                }
                Result.success(fetchedList.size + if (feedCount > 0) feedCount else 0)
            },
            onFailure = { err ->
                if (feedCount >= 0) {
                    Result.success(feedCount)
                } else {
                    Result.failure(err)
                }
            }
        )
    }
}
