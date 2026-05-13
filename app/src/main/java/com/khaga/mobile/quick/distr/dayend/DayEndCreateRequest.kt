package com.khaga.mobile.quick.distr.dayend

data class DayEndCreateRequest(
    val date: String,           // "14-04-2026"
    val deliveryId: Int,
    val totalAmount: Double
)
