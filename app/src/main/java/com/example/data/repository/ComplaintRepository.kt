package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.ComplaintDao
import com.example.data.local.ComplaintEntity
import com.example.data.local.DiscussionEntity
import com.example.data.remote.AppsScriptClient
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

        // 1. arsipkanSetelah14Hari
        val activeAnswered = complaintDao.getAnsweredActiveComplaints()
        var archivedCount = 0
        for (item in activeAnswered) {
            val selisih = now - item.timeStamp
            if (selisih >= fourteenDaysMillis) {
                complaintDao.updateComplaint(item.copy(isArchived = true, updatedAt = now))
                archivedCount++
            }
        }

        // 2. hapusPermanenSetelah6Tahun
        val cutoffTime = now - sixYearsMillis
        val deletedCount = complaintDao.deleteArchivedOlderThan(cutoffTime)

        return Pair(archivedCount, deletedCount)
    }

    // Sync with Google Apps Script
    suspend fun syncWithAppsScript(webAppUrl: String): Result<Int> {
        val fetchResult = AppsScriptClient.fetchDashboardData(webAppUrl)
        return fetchResult.mapCatching { fetchedList ->
            if (fetchedList.isNotEmpty()) {
                complaintDao.insertComplaints(fetchedList)
            }
            fetchedList.size
        }
    }
}
