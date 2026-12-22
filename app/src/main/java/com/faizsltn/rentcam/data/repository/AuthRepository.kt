package com.faizsltn.rentcam.data.repository

import com.faizsltn.rentcam.data.model.LoginRequest
import com.faizsltn.rentcam.data.model.RefreshTokenRequest
import com.faizsltn.rentcam.data.model.RegisterRequest
import com.faizsltn.rentcam.data.model.User
import com.faizsltn.rentcam.data.remote.ApiService
import com.faizsltn.rentcam.data.remote.PESAN_TIDAK_TERHUBUNG
import com.faizsltn.rentcam.data.remote.pesanGalat
import java.io.IOException

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<User>
    suspend fun register(data: RegisterRequest): Result<String>
    suspend fun logout()
}

class JaringanAuthRepository(
    private val api: ApiService,
    private val session: SessionManager
) : AuthRepository {

    // REQ-AUTH-02 dan REQ-AUTH-03: login lalu simpan token dan role di DataStore
    override suspend fun login(email: String, password: String): Result<User> = try {
        val res = api.login(LoginRequest(email.trim(), password))
        val body = res.body()
        if (res.isSuccessful && body != null) {
            session.simpanSesi(body)
            Result.success(body.user)
        } else {
            Result.failure(Exception(res.pesanGalat()))
        }
    } catch (e: IOException) {
        Result.failure(Exception(PESAN_TIDAK_TERHUBUNG))
    }

    // REQ-AUTH-01: registrasi penyewa
    override suspend fun register(data: RegisterRequest): Result<String> = try {
        val res = api.register(data)
        val body = res.body()
        if (res.isSuccessful && body != null) {
            Result.success(body.message)
        } else {
            Result.failure(Exception(res.pesanGalat()))
        }
    } catch (e: IOException) {
        Result.failure(Exception(PESAN_TIDAK_TERHUBUNG))
    }

    // REQ-AUTH-06: hapus refresh token di server dan seluruh token di perangkat
    override suspend fun logout() {
        val refreshToken = session.ambilRefreshToken()
        try {
            if (refreshToken != null) api.logout(RefreshTokenRequest(refreshToken))
        } catch (e: IOException) {
            // Tetap logout di perangkat walaupun server tidak terjangkau
        } finally {
            session.hapusSesi()
        }
    }
}