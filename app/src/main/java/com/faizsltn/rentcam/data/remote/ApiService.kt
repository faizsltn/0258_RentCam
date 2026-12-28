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
import com.faizsltn.rentcam.data.model.AjukanTransaksiResponse
import com.faizsltn.rentcam.data.model.DetailTransaksi
import com.faizsltn.rentcam.data.model.StatusRequest
import com.faizsltn.rentcam.data.model.Transaksi
import com.faizsltn.rentcam.data.model.TransaksiRequest
import okhttp3.MultipartBody
import retrofit2.http.Multipart
import retrofit2.http.Part
import com.faizsltn.rentcam.data.model.Pengguna
import com.faizsltn.rentcam.data.model.ProfilRequest
import com.faizsltn.rentcam.data.model.StatusAkunRequest
import com.faizsltn.rentcam.data.model.TambahPenggunaRequest
import com.faizsltn.rentcam.data.model.UbahUlasanRequest
import com.faizsltn.rentcam.data.model.Ulasan
import com.faizsltn.rentcam.data.model.UlasanRequest
import com.faizsltn.rentcam.data.model.Dashboard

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

    // ===== Transaksi Sewa (SRS 3.5) =====
    @GET("transaksi")
    suspend fun getTransaksi(
        @Query("q") kataKunci: String?,
        @Query("status") status: String?
    ): Response<DaftarResponse<Transaksi>>

    @GET("transaksi/{id}")
    suspend fun getDetailTransaksi(@Path("id") id: Int): Response<DataResponse<DetailTransaksi>>

    @POST("transaksi")
    suspend fun ajukanTransaksi(@Body body: TransaksiRequest): Response<AjukanTransaksiResponse>

    // REQ-TRX-03: multipart/form-data dengan field "bukti"
    @Multipart
    @POST("transaksi/{id}/bukti")
    suspend fun uploadBukti(
        @Path("id") id: Int,
        @Part bukti: MultipartBody.Part
    ): Response<MessageResponse>

    @PUT("transaksi/{id}/status")
    suspend fun ubahStatusTransaksi(
        @Path("id") id: Int,
        @Body body: StatusRequest
    ): Response<MessageResponse>

    @DELETE("transaksi/{id}")
    suspend fun batalTransaksi(@Path("id") id: Int): Response<MessageResponse>

    // ===== Pengguna (SRS 3.6) =====
    @GET("users/me")
    suspend fun getProfil(): Response<DataResponse<Pengguna>>

    @PUT("users/me")
    suspend fun ubahProfil(@Body body: ProfilRequest): Response<MessageResponse>

    @GET("users")
    suspend fun getPengguna(@Query("q") kataKunci: String?): Response<DaftarResponse<Pengguna>>

    @POST("users")
    suspend fun tambahPengguna(@Body body: TambahPenggunaRequest): Response<MessageResponse>

    @PUT("users/{id}/status")
    suspend fun ubahStatusAkun(
        @Path("id") id: Int,
        @Body body: StatusAkunRequest
    ): Response<MessageResponse>

    @DELETE("users/{id}")
    suspend fun hapusPengguna(@Path("id") id: Int): Response<MessageResponse>

    // ===== Ulasan & Rating (SRS 3.7) =====
    @GET("produk/{id}/ulasan")
    suspend fun getUlasanProduk(
        @Path("id") idProduk: Int,
        @Query("q") kataKunci: String?,
        @Query("rating") rating: Int?
    ): Response<DaftarResponse<Ulasan>>

    @POST("ulasan")
    suspend fun tambahUlasan(@Body body: UlasanRequest): Response<MessageResponse>

    @PUT("ulasan/{id}")
    suspend fun ubahUlasan(
        @Path("id") id: Int,
        @Body body: UbahUlasanRequest
    ): Response<MessageResponse>

    @DELETE("ulasan/{id}")
    suspend fun hapusUlasan(@Path("id") id: Int): Response<MessageResponse>

    // ===== Dashboard Admin (SRS 3.2) =====
    @GET("dashboard")
    suspend fun getDashboard(): Response<DataResponse<Dashboard>>
}