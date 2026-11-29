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
    PELAYANAN_MEDIS("Pelayanan Medis & Dokter", "MedicalServices"),
    PERAWAT_BIDAN("Perawat & Tenaga Kesehatan", "LocalHospital"),
    FARMASI_OBAT("Farmasi & Apotek", "Medication"),
    LOKET_BPJS_PENDAFTARAN("Loket BPJS & Pendaftaran", "Badge"),
    FASILITAS_KEBERSIHAN("Fasilitas & Kebersihan Kamar", "CleaningServices"),
    KASIR_TAGIHAN("Kasir & Biaya Administrasi", "Payments"),
    KEAMANAN_PARKIR("Keamanan & Parkir", "LocalParking"),
    LAINNYA("Layanan Lainnya", "MoreHoriz")
}
