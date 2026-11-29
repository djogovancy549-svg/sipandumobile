package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "discussions")
data class DiscussionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val ticketNumber: String,
    val senderName: String,
    val isHospitalStaff: Boolean,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)
