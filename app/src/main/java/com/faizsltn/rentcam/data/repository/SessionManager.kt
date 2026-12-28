package com.faizsltn.rentcam.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.faizsltn.rentcam.data.model.LoginResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "rentcam_session")

// Menyimpan token dan role pengguna di DataStore (REQ-AUTH-03)
class SessionManager(private val context: Context) {

    companion object {
        private val ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val ID_USER = intPreferencesKey("id_user")
        private val NAMA_LENGKAP = stringPreferencesKey("nama_lengkap")
        private val ROLE = stringPreferencesKey("role")
    }

    val accessToken: Flow<String?> = context.dataStore.data.map { it[ACCESS_TOKEN] }
    val refreshToken: Flow<String?> = context.dataStore.data.map { it[REFRESH_TOKEN] }
    val role: Flow<String?> = context.dataStore.data.map { it[ROLE] }
    val namaLengkap: Flow<String?> = context.dataStore.data.map { it[NAMA_LENGKAP] }
    val idUser: Flow<Int?> = context.dataStore.data.map { it[ID_USER] }

    // Dipanggil setelah login berhasil
    suspend fun simpanSesi(login: LoginResponse) {
        context.dataStore.edit {
            it[ACCESS_TOKEN] = login.accessToken
            it[REFRESH_TOKEN] = login.refreshToken
            it[ID_USER] = login.user.idUser
            it[NAMA_LENGKAP] = login.user.namaLengkap
            it[ROLE] = login.user.role
        }
    }

    // Dipanggil setelah access token diperbarui dengan refresh token
    suspend fun perbaruiAccessToken(token: String) {
        context.dataStore.edit { it[ACCESS_TOKEN] = token }
    }

    // Dipanggil setelah profil diubah supaya nama di aplikasi ikut berubah
    suspend fun perbaruiNama(nama: String) {
        context.dataStore.edit { it[NAMA_LENGKAP] = nama }
    }

    suspend fun ambilAccessToken(): String? = accessToken.first()

    suspend fun ambilRefreshToken(): String? = refreshToken.first()

    // Dipanggil saat logout atau refresh token tidak berlaku lagi
    suspend fun hapusSesi() {
        context.dataStore.edit { it.clear() }
    }
}