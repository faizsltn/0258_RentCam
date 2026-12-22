package com.faizsltn.rentcam.data.remote

import com.faizsltn.rentcam.data.model.LoginRequest
import com.faizsltn.rentcam.data.model.LoginResponse
import com.faizsltn.rentcam.data.model.MessageResponse
import com.faizsltn.rentcam.data.model.RefreshResponse
import com.faizsltn.rentcam.data.model.RefreshTokenRequest
import com.faizsltn.rentcam.data.model.RegisterRequest
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {

    // ===== Autentikasi =====
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<MessageResponse>

    @POST("auth/logout")
    suspend fun logout(@Body body: RefreshTokenRequest): Response<MessageResponse>

    // Dipakai TokenAuthenticator (sinkron, bukan suspend)
    @POST("auth/refresh")
    fun refreshToken(@Body body: RefreshTokenRequest): Call<RefreshResponse>
}