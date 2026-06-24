package com.khaga.mobile.quick.distr.valid.model

import com.google.gson.annotations.SerializedName

data class DanPaymentReq(
    @SerializedName("delivered")      val delivered:      Boolean,
    @SerializedName("paymentAmount")  val paymentAmount:  Double,
    @SerializedName("paymentMode")    val paymentMode:    String,  // JSON array string
    @SerializedName("reason")         val reason:         String?
)
