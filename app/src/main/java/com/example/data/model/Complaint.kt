package com.example.data.model

enum class ComplaintStatus(val displayName: String) {
    MENUNGGU_VERIFIKASI("Menunggu Verifikasi"),
    SEDANG_DIPROSES("Sedang Diproses"),
    DITERUSKAN_KE_UNIT("Diteruskan ke Unit"),
    SELESAI("Selesai Ditindaklanjuti"),
    DITOLAK("Tidak Memenuhi Kriteria")
}

enum class UrgencyLevel(val displayName: String, val slaDescription: String) {
    RENDAH("Rendah (Saran/Kritik)", "Respon maksimal 7 hari kerja"),
    SEDANG("Sedang (Kendala Layanan)", "Respon maksimal 3 hari kerja"),
    DARURAT_TINGGI("Darurat / Tinggi (Keselamatan Pasien)", "Respon maksimal 1x24 jam")
}

enum class HospitalCategory(val displayName: String, val iconName: String) {
    FASILITAS_GEDUNG("Fasilitas Gedung", "Domain"),
    MOBILISASI("Mobilisasi", "LocalShipping"),
    PELAYANAN("Pelayanan", "SupportAgent"),
    PELAYANAN_MEDIS("Pelayanan Medis & Dokter", "MedicalServices"),
    PERAWAT_BIDAN("Perawat & Tenaga Kesehatan", "LocalHospital"),
    FARMASI_OBAT("Farmasi & Apotek", "Medication"),
    LOKET_BPJS_PENDAFTARAN("Loket BPJS & Pendaftaran", "Badge"),
    FASILITAS_KEBERSIHAN("Fasilitas & Kebersihan Kamar", "CleaningServices"),
    KASIR_TAGIHAN("Kasir & Biaya Administrasi", "Payments"),
    KEAMANAN_PARKIR("Keamanan & Parkir", "LocalParking"),
    LAINNYA("Layanan Lainnya", "MoreHoriz")
}

object SipanduPresets {
    const val VIDEO_PANDUAN_URL = "https://videopengaduan.pages.dev"

    val primaryCategories = listOf(
        "Fasilitas Gedung",
        "Mobilisasi",
        "Pelayanan"
    )

    val ruanganList = listOf(
        "IGD",
        "Poliklinik Rawat Jalan",
        "Klinik Fisioterapi",
        "Apotek",
        "Pendaftaran",
        "Radiologi",
        "Laboratorium",
        "Bangsal Anggrek",
        "Bangsal Cemara",
        "Bangsal Flamboyan",
        "Bangsal Asoka",
        "Kamar bersalin",
        "Ruangan Bayi",
        "ICU"
    )

    val templateMasalah: Map<String, List<String>> = mapOf(
        "Fasilitas Gedung" to listOf(
            "Ruangan kotor / kamar mandi bau / seprai tidak ganti",
            "AC tidak dingin / terlalu dingin, lampu mati",
            "Kebisingan dari pasien lain, TV, lorong",
            "Makanan RS tidak enak / porsi kecil / telat datang",
            "Parkir susah dan mahal, lift lama",
            "Lainnya..."
        ),
        "Pelayanan" to listOf(
            "Antrian panjang di pendaftaran, kasir, farmasi",
            "Sistem ruwet/ribet BPJS vs umum, syarat tidak jelas",
            "Petugas kurang ramah / jutek / tidak informatif",
            "Data pasien salah / kartu berulang kali diminta",
            "Lama verifikasi BPJS dan sering ditolak",
            "Dokter datang terlambat / tidak sesuai jadwal praktek",
            "Dokter terburu-buru, kurang menjelaskan diagnosa & obat",
            "Susah dapat info kondisi pasien dari dokter",
            "Ganti-ganti dokter jaga, tidak ada kesinambungan",
            "Kesalahan diagnosa atau tindakan medis",
            "Perawat lama respon saat pasien pencet bel",
            "Sikap kurang empati / galak ke pasien & keluarga",
            "Infus lepas/telat ganti tidak langsung ditangani",
            "Kurang komunikasi saat ganti shift",
            "Obat kosong / disuruh beli di luar",
            "Antrian farmasi lama banget 1-2 jam",
            "Hasil lab/radiologi lama keluar",
            "Biaya tidak transparan, ada biaya tersembunyi",
            "Tagihan membengkak tidak sesuai estimasi awal",
            "Susah klaim asuransi/BPJS dipersulit",
            "Perbedaan tarif antara yang dijelaskan awal vs di akhir",
            "Lama ditangani saat kondisi gawat di IGD",
            "IGD penuh, pasien di lorong",
            "Alat kurang lengkap / harus rujuk",
            "Lainnya..."
        ),
        "Mobilisasi" to listOf(
            "Respon Ambulans rujukan lama",
            "Layanan Bahagia Kita kurang responsif",
            "Driver tidak komunikatif / Ugal-ugalan",
            "Lainnya..."
        )
    )
}
