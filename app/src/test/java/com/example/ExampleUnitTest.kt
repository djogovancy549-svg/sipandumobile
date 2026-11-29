package com.example

import com.example.data.remote.AppsScriptClient
import org.junit.Assert.assertEquals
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
}
