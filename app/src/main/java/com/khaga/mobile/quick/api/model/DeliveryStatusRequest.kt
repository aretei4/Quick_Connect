package com.khaga.mobile.quick.api.model

import com.google.gson.annotations.SerializedName

data class DeliveryStatusRequest(
    @SerializedName("delivery_id")  val delivery_id:  String,
    @SerializedName("direId")       val direId:       Long,
    @SerializedName("paymentModes") val paymentModes: List<PaymentModeEntry>,
    @SerializedName("otp")          val otp:          Boolean,
    @SerializedName("delivered")    val delivered:    Boolean,
    @SerializedName("reason")       val reason:       String?,
    @SerializedName("lat")          val lat:          Double,
    @SerializedName("lon")          val lon:          Double
)
