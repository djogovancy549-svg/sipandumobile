package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ComplaintDao {
    @Query("SELECT * FROM complaints ORDER BY createdAt DESC")
    fun getAllComplaints(): Flow<List<ComplaintEntity>>

    @Query("SELECT * FROM complaints WHERE isArchived = 1 ORDER BY timeStamp DESC")
    fun getArchivedComplaints(): Flow<List<ComplaintEntity>>

    @Query("SELECT * FROM complaints WHERE isArchived = 0 ORDER BY createdAt DESC")
    fun getActiveComplaints(): Flow<List<ComplaintEntity>>

    @Query("SELECT * FROM complaints WHERE ticketNumber = :ticketNumber LIMIT 1")
    fun getComplaintByTicket(ticketNumber: String): Flow<ComplaintEntity?>

    @Query("SELECT * FROM complaints WHERE ticketNumber = :ticketNumber LIMIT 1")
    suspend fun getComplaintByTicketSync(ticketNumber: String): ComplaintEntity?

    @Query("SELECT * FROM complaints WHERE ticketNumber LIKE '%' || :query || '%' OR title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' OR reporterName LIKE '%' || :query || '%' ORDER BY createdAt DESC")
    fun searchComplaints(query: String): Flow<List<ComplaintEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComplaint(complaint: ComplaintEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComplaints(complaints: List<ComplaintEntity>)

    @Update
    suspend fun updateComplaint(complaint: ComplaintEntity)

    @Query("DELETE FROM complaints WHERE ticketNumber = :ticketNumber")
    suspend fun deleteComplaint(ticketNumber: String)

    @Query("SELECT COUNT(*) FROM complaints")
    suspend fun countComplaints(): Int

    @Query("SELECT * FROM discussions WHERE ticketNumber = :ticketNumber ORDER BY timestamp ASC")
    fun getDiscussions(ticketNumber: String): Flow<List<DiscussionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiscussion(discussion: DiscussionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiscussions(discussions: List<DiscussionEntity>)

    @Query("DELETE FROM discussions WHERE ticketNumber = :ticketNumber")
    suspend fun deleteDiscussionsForTicket(ticketNumber: String)

    @Query("SELECT * FROM complaints ORDER BY createdAt DESC")
    suspend fun getAllComplaintsSync(): List<ComplaintEntity>

    @Query("DELETE FROM complaints")
    suspend fun deleteAllComplaints()

    @Query("DELETE FROM discussions")
    suspend fun deleteAllDiscussions()

    @Query("DELETE FROM complaints WHERE isArchived = 0")
    suspend fun deleteActiveComplaints()

    // Automation Queries
    @Query("SELECT * FROM complaints WHERE isArchived = 0 AND responseType != '' AND timeStamp > 0")
    suspend fun getAnsweredActiveComplaints(): List<ComplaintEntity>

    @Query("DELETE FROM complaints WHERE isArchived = 1 AND timeStamp < :cutoffTime")
    suspend fun deleteArchivedOlderThan(cutoffTime: Long): Int
}
