package com.khaga.mobile.bakikhata.api.model

data class DeliveryStatusRequest(
    val delivery_id: String,
    val picklistNo: String,
    val paymentAmount: Double,
    val paymentMode: String,
    val otp: Boolean,
    val delivered: Boolean,
    val reason: String?,
    val lat: Double,
    val lon: Double
)
