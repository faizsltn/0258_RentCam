package com.faizsltn.rentcam.data.repository

import android.app.Application
import android.content.Context
import com.faizsltn.rentcam.data.remote.ApiService
import com.faizsltn.rentcam.data.remote.RetrofitClient

interface ContainerApp {
    val sessionManager: SessionManager
    val authRepository: AuthRepository
}
