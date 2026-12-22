package com.faizsltn.rentcam.data.remote

import com.faizsltn.rentcam.data.model.RefreshTokenRequest
import com.faizsltn.rentcam.data.repository.SessionManager
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.IOException

// Memperbarui access token otomatis saat backend membalas 401 (REQ-AUTH-04)
class TokenAuthenticator(
    private val session: SessionManager,
    private val apiTanpaAuth: ApiService
) : Authenticator {
