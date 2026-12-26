package com.faizsltn.rentcam.data.remote

import com.faizsltn.rentcam.data.model.DaftarResponse
import com.faizsltn.rentcam.data.model.Kategori
import com.faizsltn.rentcam.data.model.KategoriRequest
import com.faizsltn.rentcam.data.model.LoginRequest
import com.faizsltn.rentcam.data.model.LoginResponse
import com.faizsltn.rentcam.data.model.MessageResponse
import com.faizsltn.rentcam.data.model.RefreshResponse
import com.faizsltn.rentcam.data.model.RefreshTokenRequest
import com.faizsltn.rentcam.data.model.RegisterRequest
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import com.faizsltn.rentcam.data.model.DataResponse
import com.faizsltn.rentcam.data.model.DetailProduk
import com.faizsltn.rentcam.data.model.Produk
import com.faizsltn.rentcam.data.model.ProdukRequest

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

    // ===== Kategori Alat (SRS 3.3) =====
    @GET("kategori")
    suspend fun getKategori(@Query("q") kataKunci: String?): Response<DaftarResponse<Kategori>>

    @POST("kategori")
    suspend fun tambahKategori(@Body body: KategoriRequest): Response<MessageResponse>

    @PUT("kategori/{id}")
    suspend fun ubahKategori(
        @Path("id") id: Int,
        @Body body: KategoriRequest
    ): Response<MessageResponse>

    @DELETE("kategori/{id}")
    suspend fun hapusKategori(@Path("id") id: Int): Response<MessageResponse>

    // ===== Produk Alat (SRS 3.4) =====
    @GET("produk")
    suspend fun getProduk(
        @Query("q") kataKunci: String?,
        @Query("kategori") idKategori: Int?
    ): Response<DaftarResponse<Produk>>

    @GET("produk/{id}")
    suspend fun getDetailProduk(@Path("id") id: Int): Response<DataResponse<DetailProduk>>

    @POST("produk")
    suspend fun tambahProduk(@Body body: ProdukRequest): Response<MessageResponse>

    @PUT("produk/{id}")
    suspend fun ubahProduk(
        @Path("id") id: Int,
        @Body body: ProdukRequest
    ): Response<MessageResponse>

    @DELETE("produk/{id}")
    suspend fun hapusProduk(@Path("id") id: Int): Response<MessageResponse>
}