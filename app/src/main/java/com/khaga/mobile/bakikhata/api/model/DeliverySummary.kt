package com.khaga.mobile.bakikhata.api.model

data class DeliverySummary(
    val totalDeliveries: Int,
    val delivered: Int,
    val pending: Int,
    val cancelled: Int,
    val todayTotal: Int,
    val todayDelivered: Int,
    val todayPending: Int,
    val todayCancelled: Int
)
