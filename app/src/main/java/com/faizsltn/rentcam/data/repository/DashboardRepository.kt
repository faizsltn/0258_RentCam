package com.faizsltn.rentcam.data.repository

import com.faizsltn.rentcam.data.model.Dashboard
import com.faizsltn.rentcam.data.remote.ApiService
import com.faizsltn.rentcam.data.remote.panggilApi

interface DashboardRepository {
    suspend fun getDashboard(): Result<Dashboard>
}
