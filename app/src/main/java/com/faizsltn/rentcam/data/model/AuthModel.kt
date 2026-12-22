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

// Data pengguna yang dikirim backend
data class User(
    @SerializedName("id_user") val idUser: Int,
    @SerializedName("nama_lengkap") val namaLengkap: String,
    val email: String,
    @SerializedName("no_telepon") val noTelepon: String?,
    val alamat: String?,
    val role: String
)

// Respons POST /auth/login
data class LoginResponse(
    val message: String,
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    val user: User
)

// Respons POST /auth/refresh
data class RefreshResponse(
    @SerializedName("access_token") val accessToken: String
)

// Respons yang hanya berisi pesan (register, logout, galat)
data class MessageResponse(
    val message: String
)