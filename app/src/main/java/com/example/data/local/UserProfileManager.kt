package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.UserProfile

class UserProfileManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun getUserProfile(): UserProfile {
        val rawFullName = prefs.getString(KEY_FULL_NAME, "") ?: ""
        val rawPhone = prefs.getString(KEY_PHONE, "") ?: ""
        val rawEmail = prefs.getString(KEY_EMAIL, "") ?: ""
        val rawNik = prefs.getString(KEY_NIK, "") ?: ""
        val rawNoBpjs = prefs.getString(KEY_NO_BPJS, "") ?: ""
        val rawAddress = prefs.getString(KEY_ADDRESS, "") ?: ""

        // One-time cleanup if legacy developer default profile was previously persisted
        if (rawEmail.equals("djogovancy549@gmail.com", ignoreCase = true) &&
            rawNik == "5316012304950001"
        ) {
            clearProfile()
            return UserProfile()
        }

        return UserProfile(
            fullName = rawFullName,
            phone = rawPhone,
            email = rawEmail,
            nik = rawNik,
            noBpjs = rawNoBpjs,
            address = rawAddress,
            gender = prefs.getString(KEY_GENDER, "") ?: "",
            bloodType = prefs.getString(KEY_BLOOD_TYPE, "") ?: "",
            avatarColorHex = prefs.getLong(KEY_AVATAR_COLOR, 0xFF0B4F6C)
        )
    }

    fun clearProfile() {
        prefs.edit()
            .remove(KEY_FULL_NAME)
            .remove(KEY_PHONE)
            .remove(KEY_EMAIL)
            .remove(KEY_NIK)
            .remove(KEY_NO_BPJS)
            .remove(KEY_ADDRESS)
            .remove(KEY_GENDER)
            .remove(KEY_BLOOD_TYPE)
            .commit()
    }

    fun saveUserProfile(profile: UserProfile) {
        prefs.edit()
            .putString(KEY_FULL_NAME, profile.fullName.trim())
            .putString(KEY_PHONE, profile.phone.trim())
            .putString(KEY_EMAIL, profile.email.trim())
            .putString(KEY_NIK, profile.nik.trim())
            .putString(KEY_NO_BPJS, profile.noBpjs.trim())
            .putString(KEY_ADDRESS, profile.address.trim())
            .putString(KEY_GENDER, profile.gender)
            .putString(KEY_BLOOD_TYPE, profile.bloodType)
            .putLong(KEY_AVATAR_COLOR, profile.avatarColorHex)
            .apply()
    }

    fun getUserTicketNumbers(): Set<String> {
        return prefs.getStringSet(KEY_USER_TICKETS, emptySet()) ?: emptySet()
    }

    fun addUserTicketNumber(ticket: String) {
        if (ticket.isBlank()) return
        val current = getUserTicketNumbers().toMutableSet()
        current.add(ticket)
        prefs.edit().putStringSet(KEY_USER_TICKETS, current).commit()
    }

    fun isUserTicket(ticket: String): Boolean {
        return getUserTicketNumbers().contains(ticket)
    }

    fun getLastComplaintTime(): Long {
        return prefs.getLong(KEY_LAST_COMPLAINT_TIME, 0L)
    }

    fun setLastComplaintTime(timeMillis: Long) {
        prefs.edit().putLong(KEY_LAST_COMPLAINT_TIME, timeMillis).commit()
    }

    fun getRemainingCooldownMillis(nowMillis: Long = System.currentTimeMillis()): Long {
        val lastTime = getLastComplaintTime()
        if (lastTime <= 0L) return 0L
        val elapsed = nowMillis - lastTime
        if (elapsed < 0L) {
            return COOLDOWN_DURATION_MILLIS
        }
        val remaining = COOLDOWN_DURATION_MILLIS - elapsed
        return if (remaining > 0L) remaining else 0L
    }

    companion object {
        const val COOLDOWN_HOURS = 12
        const val COOLDOWN_DURATION_MILLIS = 12L * 60L * 60L * 1000L // 12 Jam

        private const val PREF_NAME = "rsud_aeramo_user_profile_prefs"
        private const val KEY_FULL_NAME = "user_full_name"
        private const val KEY_PHONE = "user_phone"
        private const val KEY_EMAIL = "user_email"
        private const val KEY_NIK = "user_nik"
        private const val KEY_NO_BPJS = "user_no_bpjs"
        private const val KEY_ADDRESS = "user_address"
        private const val KEY_GENDER = "user_gender"
        private const val KEY_BLOOD_TYPE = "user_blood_type"
        private const val KEY_AVATAR_COLOR = "user_avatar_color"
        private const val KEY_USER_TICKETS = "user_submitted_tickets"
        private const val KEY_LAST_COMPLAINT_TIME = "user_last_complaint_time"
    }
}
