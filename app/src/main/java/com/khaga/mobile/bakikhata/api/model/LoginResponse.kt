package com.khaga.mobile.quick.api.model

data class LoginResponse(
    val token: String,
    val userName: String,
    val role: String
)

