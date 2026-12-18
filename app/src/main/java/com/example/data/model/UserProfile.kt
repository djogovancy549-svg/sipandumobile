package com.example.data.model

data class UserProfile(
    val fullName: String = "",
    val phone: String = "",
    val email: String = "",
    val nik: String = "",
    val noBpjs: String = "",
    val address: String = "",
    val gender: String = "",
    val bloodType: String = "",
    val avatarColorHex: Long = 0xFF0B4F6C
)
