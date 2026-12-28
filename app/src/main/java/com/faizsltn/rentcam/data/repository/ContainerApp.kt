package com.faizsltn.rentcam.data.repository

import android.app.Application
import android.content.Context
import com.faizsltn.rentcam.data.remote.ApiService
import com.faizsltn.rentcam.data.remote.RetrofitClient

interface ContainerApp {
    val sessionManager: SessionManager
    val authRepository: AuthRepository
    val kategoriRepository: KategoriRepository
    val produkRepository: ProdukRepository
    val transaksiRepository: TransaksiRepository
    val penyimpananBukti: PenyimpananBukti
    val penggunaRepository: PenggunaRepository
    val ulasanRepository: UlasanRepository
    val dashboardRepository: DashboardRepository
}

class DefaultContainerApp(context: Context) : ContainerApp {

    override val sessionManager: SessionManager by lazy { SessionManager(context) }

    private val retrofitService: ApiService by lazy {
        RetrofitClient.buatApiService(sessionManager)
    }

    override val authRepository: AuthRepository by lazy {
        JaringanAuthRepository(retrofitService, sessionManager)
    }

    override val kategoriRepository: KategoriRepository by lazy {
        JaringanKategoriRepository(retrofitService)
    }

    override val produkRepository: ProdukRepository by lazy {
        JaringanProdukRepository(retrofitService)

    }

    override val transaksiRepository: TransaksiRepository by lazy {
        JaringanTransaksiRepository(retrofitService)
    }

    override val penyimpananBukti: PenyimpananBukti by lazy { PenyimpananBukti(context) }

    override val penggunaRepository: PenggunaRepository by lazy {
        JaringanPenggunaRepository(retrofitService, sessionManager)
    }

    override val ulasanRepository: UlasanRepository by lazy {
        JaringanUlasanRepository(retrofitService)
    }

    override val dashboardRepository: DashboardRepository by lazy {
        JaringanDashboardRepository(retrofitService)
    }
}

class AplikasiRentCam : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        this.container = DefaultContainerApp(this)
    }
}