package com.khaga.mobile.bakikhata.api.model

data class LoginResponse(
    val token: String,
    val userName: String,
    val role: String
)

