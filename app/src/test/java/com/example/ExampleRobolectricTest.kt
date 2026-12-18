package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.security.AdminSecurityManager
import com.example.security.PinVerificationResult
import com.example.security.SecurityGuard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("e-Pengaduan RSUD", appName)
    }

    @Test
    fun `admin pin rejects weak patterns hashes strong pin and enforces lockout`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = AdminSecurityManager(context)

        assertFalse(manager.isPinConfigured())
        assertTrue(manager.configurePin("123456").isFailure)
        assertTrue(manager.configurePin("111111").isFailure)
        assertTrue(manager.configurePin("123").isFailure)

        assertTrue(manager.configurePin("849205").isSuccess)
        assertTrue(manager.isPinConfigured())

        assertEquals(PinVerificationResult.Success, manager.verifyPin("849205", nowMs = 1_000L))

        for (attempt in 1..4) {
            val res = manager.verifyPin("000000", nowMs = 2_000L + attempt)
            assertEquals(PinVerificationResult.Failed(5 - attempt), res)
        }

        val locked = manager.verifyPin("000000", nowMs = 3_000L)
        assertTrue(locked is PinVerificationResult.LockedOut)

        val stillLocked = manager.verifyPin("849205", nowMs = 4_000L)
        assertTrue(stillLocked is PinVerificationResult.LockedOut)

        assertEquals(PinVerificationResult.Success, manager.verifyPin("849205", nowMs = 70_000L))
    }

    @Test
    fun `security audit evaluates manifest backup flag and pin configuration`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val report = SecurityGuard.runSecurityAudit(
            context = context,
            isAdminPinConfigured = true,
            isScreenPrivacyEnabled = true
        )
        assertTrue(report.checks.isNotEmpty())
        assertTrue(report.overallScorePercent >= 80)
    }

    @Test
    fun `user profile manager enforces 12 hour complaint cooldown`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val profileManager = com.example.data.local.UserProfileManager(context)

        assertEquals(12, com.example.data.local.UserProfileManager.COOLDOWN_HOURS)
        assertEquals(12L * 60L * 60L * 1000L, com.example.data.local.UserProfileManager.COOLDOWN_DURATION_MILLIS)

        // Initially no cooldown
        profileManager.setLastComplaintTime(0L)
        assertEquals(0L, profileManager.getRemainingCooldownMillis(nowMillis = 1_000_000L))

        // Immediately after submitting at t = 1_000_000L
        val submittedAt = 1_000_000L
        profileManager.setLastComplaintTime(submittedAt)

        // After 6 hours, 6 hours remain
        val sixHoursMs = 6L * 60L * 60L * 1000L
        assertEquals(sixHoursMs, profileManager.getRemainingCooldownMillis(nowMillis = submittedAt + sixHoursMs))

        // After 11 hours 59 minutes, 1 minute remains
        val elevenHours59MinMs = (11L * 60L + 59L) * 60L * 1000L
        assertEquals(60_000L, profileManager.getRemainingCooldownMillis(nowMillis = submittedAt + elevenHours59MinMs))

        // After exactly 12 hours, cooldown expires
        val twelveHoursMs = 12L * 60L * 60L * 1000L
        assertEquals(0L, profileManager.getRemainingCooldownMillis(nowMillis = submittedAt + twelveHoursMs))
    }

    @Test
    fun `fresh user profile has no personal info and clears legacy developer defaults`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val profileManager = com.example.data.local.UserProfileManager(context)
        profileManager.clearProfile()

        val fresh = profileManager.getUserProfile()
        assertEquals("", fresh.fullName)
        assertEquals("", fresh.phone)
        assertEquals("", fresh.email)
        assertEquals("", fresh.nik)
        assertEquals("", fresh.noBpjs)
        assertEquals("", fresh.address)
        assertEquals("", fresh.gender)
        assertEquals("", fresh.bloodType)
        assertTrue(profileManager.getUserTicketNumbers().isEmpty())

        // Simulate legacy persisted developer defaults being cleared
        profileManager.saveUserProfile(
            com.example.data.model.UserProfile(
                fullName = "Legacy Tester",
                phone = "081234567890",
                email = "djogovancy549@gmail.com",
                nik = "5316012304950001"
            )
        )
        val migrated = profileManager.getUserProfile()
        assertEquals("", migrated.fullName)
        assertEquals("", migrated.phone)
        assertEquals("", migrated.email)
        assertEquals("", migrated.nik)
    }
}
