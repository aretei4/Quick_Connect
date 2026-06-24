package com.khaga.mobile.quick.api.model

data class DayStartRequest(
    val deliveryId: Long,
    val date: String,      // "dd-MM-yyyy"
    val lat: Double = 0.0,
    val lon: Double = 0.0
)
