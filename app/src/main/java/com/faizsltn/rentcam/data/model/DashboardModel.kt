package com.faizsltn.rentcam.data.model

import com.google.gson.annotations.SerializedName

// Respons GET /dashboard (SRS 3.2)
data class Dashboard(
    @SerializedName("ringkasan_status") val ringkasanStatus: Map<String, Int>,
    @SerializedName("total_unit_disewa") val totalUnitDisewa: Int,
    @SerializedName("stok_menipis") val stokMenipis: List<StokMenipis>
)
