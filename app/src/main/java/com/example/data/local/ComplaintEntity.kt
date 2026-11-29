package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "complaints")
data class ComplaintEntity(
    @PrimaryKey
    val ticketNumber: String, // ID Pengaduan (row[0])
    val reporterName: String = "", // Nama Pengadu (row[1])
    val category: String = "", // Jenis / Kategori Aduan (row[2])
    val title: String = "", // Hal / Perihal (row[3])
    val description: String = "", // Isi Pengaduan (row[4])
    val responseType: String = "", // Jenis Jawaban (row[5]) (e.g. "Klarifikasi Tertulis", "Tindakan Korektif", "Selesai")
    val officialResponse: String = "", // Jawaban Resmi (row[6])
    val timeStamp: Long = System.currentTimeMillis(), // TimeStamp Arsip/Jawab (row[7])
    val bulanTahun: String = "", // Bulan & Tahun (e.g. "Nov 2026")
    val isArchived: Boolean = false, // True jika berada di Master_Arsip (>14 hari setelah dijawab)
    val location: String = "Poliklinik Rawat Jalan",
    val urgency: String = "Sedang (Kendala Layanan)",
    val incidentDate: String = "",
    val incidentTime: String = "",
    val reporterPhone: String = "",
    val reporterEmail: String = "",
    val medicalRecordNumber: String = "",
    val isAnonymous: Boolean = false,
    val evidenceNote: String = "",
    val status: String = "Menunggu Verifikasi",
    val assignedUnit: String = "Unit Pengaduan Masyarakat (UPM) RSUD",
    val rating: Int = 0,
    val feedbackReview: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    // Convenient getters matching Google Apps Script schema
    val id: String get() = ticketNumber
    val nama: String get() = reporterName
    val jenisAduan: String get() = category
    val hal: String get() = title
    val isi: String get() = description
    val jenisJawaban: String get() = responseType
    val jawaban: String get() = officialResponse
    val tanggalRaw: Long get() = if (timeStamp > 0) timeStamp else createdAt
}
