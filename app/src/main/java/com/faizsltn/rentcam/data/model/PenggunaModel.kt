package com.faizsltn.rentcam.data.model

import com.google.gson.annotations.SerializedName

// Data akun dari GET /users dan GET /users/me (SRS 3.6)
data class Pengguna(
    @SerializedName("id_user") val idUser: Int,
    @SerializedName("nama_lengkap") val namaLengkap: String,
    val email: String,
    @SerializedName("no_telepon") val noTelepon: String?,
    val alamat: String?,
    val role: String,
    @SerializedName("status_akun") val statusAkun: String,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("jumlah_transaksi") val jumlahTransaksi: Int = 0
)

// Body PUT /users/me (REQ-USR-03)
data class ProfilRequest(
    @SerializedName("nama_lengkap") val namaLengkap: String,
    @SerializedName("no_telepon") val noTelepon: String,
    val alamat: String?
)

// Body POST /users (REQ-USR-01)
data class TambahPenggunaRequest(
    @SerializedName("nama_lengkap") val namaLengkap: String,
    val email: String,
    val password: String,
    @SerializedName("no_telepon") val noTelepon: String,
    val alamat: String?,
    val role: String
)

// Body PUT /users/:id/status (REQ-USR-03)
data class StatusAkunRequest(
    @SerializedName("status_akun") val statusAkun: String
)