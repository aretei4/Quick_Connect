package com.khaga.mobile.bakikhata.api.model

data class UpdateCustomerRequest(
    val custNo: String,
    val custDesc: String,
    val custMobile: String,
    val lat: Double,
    val address: String,
    val lon: Double
)

