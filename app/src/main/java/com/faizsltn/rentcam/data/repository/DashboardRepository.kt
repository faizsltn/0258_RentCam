package com.faizsltn.rentcam.data.repository

import com.faizsltn.rentcam.data.model.Dashboard
import com.faizsltn.rentcam.data.remote.ApiService
import com.faizsltn.rentcam.data.remote.panggilApi

interface DashboardRepository {
    suspend fun getDashboard(): Result<Dashboard>
}

class JaringanDashboardRepository(private val api: ApiService) : DashboardRepository {

    // REQ-DSB-01 s.d. REQ-DSB-03
    override suspend fun getDashboard(): Result<Dashboard> =
        panggilApi { api.getDashboard() }.map { it.data }
}