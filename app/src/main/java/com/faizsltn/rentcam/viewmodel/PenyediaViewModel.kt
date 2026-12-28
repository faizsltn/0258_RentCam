package com.faizsltn.rentcam.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.faizsltn.rentcam.data.repository.AplikasiRentCam

fun CreationExtras.aplikasiRentCam(): AplikasiRentCam =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiRentCam

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            SesiViewModel(
                aplikasiRentCam().container.sessionManager,
                aplikasiRentCam().container.authRepository
            )
        }
        initializer {
            LoginViewModel(aplikasiRentCam().container.authRepository)
        }
        initializer {
            RegisterViewModel(aplikasiRentCam().container.authRepository)
        }
        initializer {
            KategoriViewModel(aplikasiRentCam().container.kategoriRepository)
        }
        initializer {
            ProdukViewModel(
                aplikasiRentCam().container.produkRepository,
                aplikasiRentCam().container.kategoriRepository
            )
        }
        initializer {
            DetailProdukViewModel(
                this.createSavedStateHandle(),
                aplikasiRentCam().container.produkRepository
            )
        }
        initializer {
            FormProdukViewModel(
                this.createSavedStateHandle(),
                aplikasiRentCam().container.produkRepository,
                aplikasiRentCam().container.kategoriRepository
            )
        }
        initializer {
            DaftarSewaViewModel(aplikasiRentCam().container.transaksiRepository)
        }
        initializer {
            TransaksiViewModel(aplikasiRentCam().container.transaksiRepository)
        }
        initializer {
            DetailTransaksiViewModel(
                this.createSavedStateHandle(),
                aplikasiRentCam().container.transaksiRepository,
                aplikasiRentCam().container.penyimpananBukti,
                aplikasiRentCam().container.ulasanRepository
            )
        }
        initializer {
            ProfilViewModel(aplikasiRentCam().container.penggunaRepository)
        }
        initializer {
            PenggunaViewModel(
                aplikasiRentCam().container.penggunaRepository,
                aplikasiRentCam().container.sessionManager
            )
        }
        initializer {
            UlasanViewModel(
                this.createSavedStateHandle(),
                aplikasiRentCam().container.ulasanRepository,
                aplikasiRentCam().container.sessionManager
            )
        }
        initializer {
            DashboardViewModel(aplikasiRentCam().container.dashboardRepository)
        }
    }
}