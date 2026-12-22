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

    override fun authenticate(route: Route?, response: Response): Request? {
        // Request ke /auth/... (login, refresh) tidak perlu diulang
        if (response.request.url.encodedPath.contains("/auth/")) return null
        // Sudah dicoba ulang sekali dan tetap 401
        if (response.priorResponse != null) return null

        synchronized(this) {
            val tokenLama = response.request.header("Authorization")?.removePrefix("Bearer ")
            val tokenSekarang = runBlocking { session.ambilAccessToken() }

            // Token sudah diperbarui oleh request lain
            if (!tokenSekarang.isNullOrBlank() && tokenSekarang != tokenLama) {
                return ulangiDenganToken(response, tokenSekarang)
            }

            val refreshToken = runBlocking { session.ambilRefreshToken() } ?: return null
            val hasil = try {
                apiTanpaAuth.refreshToken(RefreshTokenRequest(refreshToken)).execute()
            } catch (e: IOException) {
                return null
            }

            val tokenBaru = hasil.body()?.accessToken
            if (!hasil.isSuccessful || tokenBaru == null) {
                // Refresh token tidak berlaku, sesi dihapus dan pengguna diarahkan ke Login
                runBlocking { session.hapusSesi() }
                return null
            }

            runBlocking { session.perbaruiAccessToken(tokenBaru) }
            return ulangiDenganToken(response, tokenBaru)
        }
    }

    private fun ulangiDenganToken(response: Response, token: String): Request =
        response.request.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()
}