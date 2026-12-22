package com.faizsltn.rentcam.data.model

import com.google.gson.annotations.SerializedName

// Body POST /auth/login
data class LoginRequest(
    val email: String,
    val password: String
)
