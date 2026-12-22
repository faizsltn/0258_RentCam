package com.faizsltn.rentcam.data.remote

import com.faizsltn.rentcam.data.repository.SessionManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // 10.0.2.2 = alamat komputer (localhost) dilihat dari emulator
    const val BASE_URL = "http://10.0.2.2:3000/"

    private fun logging() = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private fun buatRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    fun buatApiService(session: SessionManager): ApiService {
        // Klien khusus refresh token, tanpa authenticator supaya tidak berulang
        val apiTanpaAuth = buatRetrofit(
            OkHttpClient.Builder().addInterceptor(logging()).build()
        ).create(ApiService::class.java)

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(session))
            .authenticator(TokenAuthenticator(session, apiTanpaAuth))
            .addInterceptor(logging())
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        return buatRetrofit(client).create(ApiService::class.java)
    }

    // Mengubah "/uploads/xxx.png" dari backend menjadi URL lengkap
    fun urlLengkap(path: String?): String? =
        if (path.isNullOrBlank()) null
        else if (path.startsWith("http")) path
        else BASE_URL.trimEnd('/') + path
}