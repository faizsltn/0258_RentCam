package com.faizsltn.rentcam.data.model

import com.google.gson.annotations.SerializedName

// Body POST /auth/login
data class LoginRequest(
    val email: String,
    val password: String
)

// Body POST /auth/register (REQ-AUTH-01)
data class RegisterRequest(
    @SerializedName("nama_lengkap") val namaLengkap: String,
    val email: String,
    val password: String,
    @SerializedName("no_telepon") val noTelepon: String,
    val alamat: String?
)

// Body POST /auth/refresh dan POST /auth/logout
data class RefreshTokenRequest(
    @SerializedName("refresh_token") val refreshToken: String
)
