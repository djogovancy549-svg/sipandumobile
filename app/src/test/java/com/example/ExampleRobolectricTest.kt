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
@Config(sdk = [34])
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
}
