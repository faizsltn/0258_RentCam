package com.faizsltn.rentcam.viewmodel

import androidx.lifecycle.ViewModelProvider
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
    }
}