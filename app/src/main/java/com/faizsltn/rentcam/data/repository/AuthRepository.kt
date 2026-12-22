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
