package com.faizsltn.rentcam.data.model

// Respons daftar dari backend: {"data": [ ... ]}
data class DaftarResponse<T>(
    val data: List<T>
)

// Respons satu data dari backend: {"data": { ... }}
data class DataResponse<T>(
    val data: T
)