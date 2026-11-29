package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Database(
    entities = [ComplaintEntity::class, DiscussionEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun complaintDao(): ComplaintDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "epengaduan_rsud_db"
                )
                    .addCallback(DatabaseCallback(scope))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database.complaintDao())
                    }
                }
            }
        }

        suspend fun populateInitialData(dao: ComplaintDao) {
            val now = System.currentTimeMillis()
            val dayMillis = 86_400_000L

            fun formatMonthYear(timestamp: Long): String {
                val cal = java.util.Calendar.getInstance()
                cal.timeInMillis = timestamp
                val bulanNama = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
                val m = cal.get(java.util.Calendar.MONTH)
                val y = cal.get(java.util.Calendar.YEAR)
                return "${bulanNama[m]} $y"
            }

            // Seed complaints for Master_Arsip and active Pengaduan
            val sampleComplaints = listOf(
                // Item 1: Master_Arsip - Farmasi (Nov 2026 - Q4)
                ComplaintEntity(
                    ticketNumber = "RSUD-202611-0012",
                    reporterName = "Budi Santoso",
                    category = "Farmasi & Apotek",
                    title = "Antrean Loket Farmasi Rawat Jalan Lebih dari 2 Jam",
                    description = "Menunggu pengambilan obat kronis sejak pukul 10:30 hingga 13:00. Nomor antrean menumpuk dan lansia kesulitan berdiri lama.",
                    responseType = "Tindakan Korektif",
                    officialResponse = "Kepala Instalasi Farmasi telah membuka jalur fast-track lansia dan menambah 2 peracik obat. Waktu tunggu kini rata-rata 20 menit.",
                    timeStamp = now - (20 * dayMillis), // > 14 hari yang lalu, masuk arsip
                    bulanTahun = formatMonthYear(now - (20 * dayMillis)),
                    isArchived = true,
                    location = "Depo Farmasi Gedung B Lt. 1",
                    urgency = "Sedang (Kendala Layanan)",
                    incidentDate = "09 Nov 2026",
                    incidentTime = "10:30 WIB",
                    reporterPhone = "081234567890",
                    reporterEmail = "budi.santoso@email.com",
                    medicalRecordNumber = "RM-448291",
                    isAnonymous = false,
                    evidenceNote = "Foto tiket antrean No. 142",
                    status = "Selesai Ditindaklanjuti",
                    assignedUnit = "Instalasi Farmasi RSUD",
                    rating = 5,
                    feedbackReview = "Respon sangat cepat dan loket prioritas lansia sudah berjalan.",
                    createdAt = now - (22 * dayMillis),
                    updatedAt = now - (20 * dayMillis)
                ),

                // Item 2: Master_Arsip - Sarana / Fasilitas (Okt 2026 - Q4)
                ComplaintEntity(
                    ticketNumber = "RSUD-202610-0088",
                    reporterName = "Ratna Juwita",
                    category = "Fasilitas & Kebersihan Kamar",
                    title = "Lampu Penerangan Selasar Rawat Inap Melati Berkedip",
                    description = "Lampu di koridor kamar 5 sampai 8 berkedip di malam hari, menimbulkan suara dengung yang mengganggu istirahat pasien.",
                    responseType = "Selesai",
                    officialResponse = "Tim IPSRS telah mengganti trafo dan bohlam LED koridor dengan unit baru pada 12 Oktober 2026.",
                    timeStamp = now - (48 * dayMillis),
                    bulanTahun = formatMonthYear(now - (48 * dayMillis)),
                    isArchived = true,
                    location = "Gedung Melati Lt. 2",
                    urgency = "Rendah (Saran/Kritik)",
                    incidentDate = "11 Okt 2026",
                    incidentTime = "21:00 WIB",
                    reporterPhone = "081987654321",
                    status = "Selesai Ditindaklanjuti",
                    assignedUnit = "Instalasi Pemeliharaan Sarana RS (IPSRS)",
                    rating = 4,
                    feedbackReview = "Sudah terang dan tenang.",
                    createdAt = now - (50 * dayMillis),
                    updatedAt = now - (48 * dayMillis)
                ),

                // Item 3: Master_Arsip - Medis / Dokter (Agu 2026 - Q3)
                ComplaintEntity(
                    ticketNumber = "RSUD-202608-0044",
                    reporterName = "Anonim",
                    category = "Pelayanan Medis & Dokter",
                    title = "Jadwal Visite Dokter Penyakit Dalam Tidak Menentu",
                    description = "Pasien menunggu penjelasan hasil rontgen sejak pagi namun dokter visite baru hadir pukul 17:30 tanpa konfirmasi perawat.",
                    responseType = "Klarifikasi Tertulis",
                    officialResponse = "Komite Medik telah mengklarifikasi bahwa dokter yang bersangkutan melakukan operasi cito pada pagi hari. SOP koordinasi perawat jaga telah diperbaiki.",
                    timeStamp = now - (105 * dayMillis),
                    bulanTahun = formatMonthYear(now - (105 * dayMillis)),
                    isArchived = true,
                    location = "Ruang Rawat Inap Mawar",
                    urgency = "Sedang (Kendala Layanan)",
                    incidentDate = "15 Agu 2026",
                    incidentTime = "09:00 WIB",
                    isAnonymous = true,
                    status = "Selesai Ditindaklanjuti",
                    assignedUnit = "Komite Medik & Keperawatan",
                    rating = 4,
                    feedbackReview = "Terima kasih atas klarifikasinya.",
                    createdAt = now - (110 * dayMillis),
                    updatedAt = now - (105 * dayMillis)
                ),

                // Item 4: Master_Arsip - BPJS / Pendaftaran (Jul 2026 - Q3)
                ComplaintEntity(
                    ticketNumber = "RSUD-202607-0019",
                    reporterName = "Dedi Mulyadi",
                    category = "Loket BPJS & Pendaftaran",
                    title = "Kendala Validasi Fingerprint BPJS di Loket Rawat Jalan",
                    description = "Alat pemindai sidik jari sering gagal mendeteksi sidik jari pasien stroke dan lansia sehingga antrean tersendat.",
                    responseType = "Tindakan Korektif",
                    officialResponse = "Telah disediakan alternatif verifikasi bypass via Surat Elegibilitas Peserta (SEP) manual dengan pendampingan petugas loket.",
                    timeStamp = now - (140 * dayMillis),
                    bulanTahun = formatMonthYear(now - (140 * dayMillis)),
                    isArchived = true,
                    location = "Loket 2 Pendaftaran BPJS",
                    urgency = "Sedang (Kendala Layanan)",
                    incidentDate = "10 Jul 2026",
                    incidentTime = "08:15 WIB",
                    reporterPhone = "085233445566",
                    status = "Selesai Ditindaklanjuti",
                    assignedUnit = "Unit IT & Loket BPJS",
                    rating = 5,
                    feedbackReview = "Sangat membantu pasien lansia.",
                    createdAt = now - (145 * dayMillis),
                    updatedAt = now - (140 * dayMillis)
                ),

                // Item 5: Master_Arsip - Kasir & Tagihan (Mei 2026 - Q2)
                ComplaintEntity(
                    ticketNumber = "RSUD-202605-0062",
                    reporterName = "Dewi Lestari",
                    category = "Kasir & Biaya Administrasi",
                    title = "Penjelasan Rincian Biaya Tambahan Rawat Inap Kurang Transparan",
                    description = "Keluarga pasien memerlukan rincian item obat paten di luar plafon BPJS sebelum melakukan pembayaran di kasir.",
                    responseType = "Klarifikasi Tertulis",
                    officialResponse = "Petugas kasir telah mencetak billing itemized terperinci dan memberikan lembar edukasi biaya persetujuan keluarga.",
                    timeStamp = now - (200 * dayMillis),
                    bulanTahun = formatMonthYear(now - (200 * dayMillis)),
                    isArchived = true,
                    location = "Kasir Utama Lt. 1",
                    urgency = "Rendah (Saran/Kritik)",
                    incidentDate = "12 Mei 2026",
                    incidentTime = "14:00 WIB",
                    reporterPhone = "087788990011",
                    status = "Selesai Ditindaklanjuti",
                    assignedUnit = "Bagian Keuangan & Kasir",
                    rating = 5,
                    createdAt = now - (205 * dayMillis),
                    updatedAt = now - (200 * dayMillis)
                ),

                // Item 6: Master_Arsip - Perawat (Feb 2026 - Q1)
                ComplaintEntity(
                    ticketNumber = "RSUD-202602-0031",
                    reporterName = "Ahmad Rifai",
                    category = "Perawat & Tenaga Kesehatan",
                    title = "Tombol Panggil Perawat (Nurse Call) Kamar 3 Terlambat Direspon",
                    description = "Pasien membutuhkan penggantian cairan infus yang hampir habis pada tengah malam.",
                    responseType = "Tindakan Korektif",
                    officialResponse = "Kepala Ruangan telah mereorganisasi jadwal ronda perawat tiap 2 jam dan mengecek sistem bel sentral nurse station.",
                    timeStamp = now - (290 * dayMillis),
                    bulanTahun = formatMonthYear(now - (290 * dayMillis)),
                    isArchived = true,
                    location = "Ruang Rawat Inap Melati Kamar 3",
                    urgency = "Darurat / Tinggi (Keselamatan Pasien)",
                    incidentDate = "10 Feb 2026",
                    incidentTime = "23:45 WIB",
                    reporterPhone = "081299887766",
                    status = "Selesai Ditindaklanjuti",
                    assignedUnit = "Bidang Keperawatan",
                    rating = 4,
                    createdAt = now - (295 * dayMillis),
                    updatedAt = now - (290 * dayMillis)
                ),

                // Item 7: Active Pengaduan (Sedang Berjalan - belum 14 hari dijawab)
                ComplaintEntity(
                    ticketNumber = "RSUD-202611-0025",
                    reporterName = "Siti Rahmawati",
                    category = "Fasilitas & Kebersihan Kamar",
                    title = "AC dan Kebersihan Kamar Mandi Ruang Rawat Inap Melati Kamar 4",
                    description = "Udara di kamar rawat nomor 4 terasa pengap karena pendingin ruangan (AC) mengeluarkan hembusan hangat dan suara dengung. Kran wastafel menetes.",
                    responseType = "Dalam Tindakan",
                    officialResponse = "Laporan sudah kami terima. Tim teknisi IPSRS saat ini sedang melakukan pembersihan filter AC dan penggantian seal kran wastafel.",
                    timeStamp = now - (2 * dayMillis),
                    bulanTahun = formatMonthYear(now - (2 * dayMillis)),
                    isArchived = false,
                    location = "Gedung Rawat Inap Melati Kamar 4",
                    urgency = "Rendah (Saran/Kritik)",
                    incidentDate = "27 Nov 2026",
                    incidentTime = "14:15 WIB",
                    reporterPhone = "085678901234",
                    reporterEmail = "siti.rahma@email.com",
                    medicalRecordNumber = "RM-512039",
                    isAnonymous = false,
                    evidenceNote = "Foto kran wastafel yang bocor",
                    status = "Sedang Diproses",
                    assignedUnit = "Instalasi Pemeliharaan Sarana RS (IPSRS)",
                    createdAt = now - (2 * dayMillis),
                    updatedAt = now - (1 * dayMillis)
                ),

                // Item 8: Active Pengaduan - Menunggu Verifikasi
                ComplaintEntity(
                    ticketNumber = "RSUD-202611-0041",
                    reporterName = "Hendro Kusumo",
                    category = "Loket BPJS & Pendaftaran",
                    title = "Petugas Loket Pendaftaran BPJS Kurang Ramah saat Jam Sibuk",
                    description = "Saat menanyakan kejelasan antrean rujukan online faskes 1, petugas menjawab dengan nada ketus. Mohon pembinaan berkala.",
                    responseType = "",
                    officialResponse = "Pengaduan baru masuk dan sedang diverifikasi oleh Tim UPM untuk pengecekan jadwal petugas jaga loket 3 sesi pagi.",
                    timeStamp = now - (4 * 3600_000L),
                    bulanTahun = formatMonthYear(now - (4 * 3600_000L)),
                    isArchived = false,
                    location = "Loket 3 Pendaftaran Pasien Rawat Jalan",
                    urgency = "Rendah (Saran/Kritik)",
                    incidentDate = "29 Nov 2026",
                    incidentTime = "07:45 WIB",
                    reporterPhone = "081399887766",
                    reporterEmail = "hendro.k@yahoo.com",
                    medicalRecordNumber = "RM-601928",
                    isAnonymous = false,
                    evidenceNote = "Karcis antrean nomor B-028",
                    status = "Menunggu Verifikasi",
                    assignedUnit = "Unit Pengaduan Masyarakat (UPM) RSUD",
                    createdAt = now - (4 * 3600_000L),
                    updatedAt = now - (4 * 3600_000L)
                )
            )

            dao.insertComplaints(sampleComplaints)
        }
    }
}
