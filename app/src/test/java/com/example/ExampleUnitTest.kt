package com.example

import com.example.data.remote.AppsScriptClient
import com.example.security.SecurityGuard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun `extractLocationAndMessage parses lokasi prefix from main dart format`() {
        val raw = "[Lokasi: Bangsal Anggrek]\n\nAC tidak dingin di ruangan Bangsal Anggrek"
        val (location, body) = AppsScriptClient.extractLocationAndMessage(raw)
        assertEquals("Bangsal Anggrek", location)
        assertEquals("AC tidak dingin di ruangan Bangsal Anggrek", body)
    }

    @Test
    fun `parseDiscussionsFromJawaban splits multi-entry sheet responses`() {
        val raw = "[29/11/2026 10:15] Tim IPSRS sedang mengecek AC | IMG: https://example.com/a.jpg\\n\\n[29/11/2026 12:00] Sudah diperbaiki"
        val discussions = AppsScriptClient.parseDiscussionsFromJawaban("12", raw)
        assertEquals(2, discussions.size)
        assertEquals("Tanggapan RS (29/11/2026 10:15)", discussions[0].senderName)
        assertEquals("Tim IPSRS sedang mengecek AC", discussions[0].message)
        assertEquals("Sudah diperbaiki", discussions[1].message)
    }

    @Test
    fun `mapSheetStatus maps sheet statuses accurately`() {
        assertEquals("Selesai Ditindaklanjuti", AppsScriptClient.mapSheetStatus("SELESAI"))
        assertEquals("Sedang Diproses", AppsScriptClient.mapSheetStatus("PROSES"))
        assertEquals("Menunggu Verifikasi", AppsScriptClient.mapSheetStatus("MENUNGGU"))
        assertEquals("Tidak Memenuhi Kriteria", AppsScriptClient.mapSheetStatus("DITOLAK"))
        assertTrue(AppsScriptClient.DEFAULT_APPS_SCRIPT_URL.contains("AKfycbzrzPJj76qLWu3d_7nFrVIPpeRSe5NrAbxeTkQqskBzboKvLZqMoXbA_aZkxaEijGmY"))
    }

    @Test
    fun `validateAppsScriptUrl allows official HTTPS script endpoint and blocks unsafe URLs`() {
        assertTrue(SecurityGuard.validateAppsScriptUrl(AppsScriptClient.DEFAULT_APPS_SCRIPT_URL).isSuccess)
        assertTrue(SecurityGuard.validateAppsScriptUrl("http://script.google.com/macros/s/abc/exec").isFailure)
        assertTrue(SecurityGuard.validateAppsScriptUrl("https://127.0.0.1/macros/s/abc/exec").isFailure)
        assertTrue(SecurityGuard.validateAppsScriptUrl("https://169.254.169.254/latest/meta-data").isFailure)
        assertTrue(SecurityGuard.validateAppsScriptUrl("https://localhost:8080/test").isFailure)
        assertTrue(SecurityGuard.validateAppsScriptUrl("https://evil.example.com/macros/s/abc/exec").isFailure)
        assertTrue(SecurityGuard.validateAppsScriptUrl("javascript:alert(1)").isFailure)
    }

    @Test
    fun `validateExternalUrl allows trusted channels and blocks unsafe schemes`() {
        assertTrue(SecurityGuard.validateExternalUrl("https://videopengaduan.pages.dev").isSuccess)
        assertTrue(SecurityGuard.validateExternalUrl("https://www.lapor.go.id").isSuccess)
        assertTrue(SecurityGuard.validateExternalUrl("tel:119").isSuccess)
        assertTrue(SecurityGuard.validateExternalUrl("mailto:pengaduan@rsud-sehat.go.id").isSuccess)

        assertTrue(SecurityGuard.validateExternalUrl("http://videopengaduan.pages.dev").isFailure)
        assertTrue(SecurityGuard.validateExternalUrl("javascript:alert(1)").isFailure)
        assertTrue(SecurityGuard.validateExternalUrl("file:///etc/passwd").isFailure)
        assertTrue(SecurityGuard.validateExternalUrl("https://untrusted.attacker.test").isFailure)
    }

    @Test
    fun `sanitizeForSheet neutralizes spreadsheet formulas and strips script payloads`() {
        val formulaInput = "=HYPERLINK(\"http://evil.test\",\"Klik\")"
        val sanitizedFormula = SecurityGuard.sanitizeForSheet(formulaInput)
        assertTrue(sanitizedFormula.startsWith("'="))

        assertTrue(SecurityGuard.sanitizeForSheet("+cmd|' /C calc'!A0").startsWith("'+"))
        assertTrue(SecurityGuard.sanitizeForSheet("-1+1").startsWith("'-"))
        assertTrue(SecurityGuard.sanitizeForSheet("@SUM(1+1)").startsWith("'@"))

        val xssInput = "Keluhan <script>alert(1)</script> onclick=hack() javascript:evil()\u0000"
        val sanitizedText = SecurityGuard.sanitizeText(xssInput)
        assertFalse(sanitizedText.contains("<script>", ignoreCase = true))
        assertFalse(sanitizedText.contains("javascript:", ignoreCase = true))
        assertFalse(sanitizedText.contains("onclick=", ignoreCase = true))
        assertFalse(sanitizedText.contains('\u0000'))
    }

    @Test
    fun `rate limit blocks rapid duplicate submissions and allows after cooldown`() {
        SecurityGuard.resetRateLimitsForTest()
        assertTrue(SecurityGuard.checkSubmitRateLimit(10_000L).isSuccess)
        SecurityGuard.recordSubmitSuccess(10_000L)

        assertTrue(SecurityGuard.checkSubmitRateLimit(15_000L).isFailure)
        assertTrue(SecurityGuard.checkSubmitRateLimit(26_000L).isSuccess)

        assertTrue(SecurityGuard.checkReplyRateLimit(50_000L).isSuccess)
        SecurityGuard.recordReplySuccess(50_000L)
        assertTrue(SecurityGuard.checkReplyRateLimit(52_000L).isFailure)
        assertTrue(SecurityGuard.checkReplyRateLimit(56_000L).isSuccess)
        SecurityGuard.resetRateLimitsForTest()
    }
}
