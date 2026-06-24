package com.khaga.mobile.quick.api.model

import com.google.gson.annotations.SerializedName

data class DeliverySummary(
    @SerializedName("totalDeliveries")  val totalDeliveries:  Int    = 0,
    @SerializedName("delivered")        val delivered:        Int    = 0,
    @SerializedName("pending")          val pending:          Int    = 0,
    @SerializedName("cancelled")        val cancelled:        Int    = 0,
    @SerializedName("todayTotal")       val todayTotal:       Int    = 0,
    @SerializedName("todayDelivered")   val todayDelivered:   Int    = 0,
    @SerializedName("todayPending")     val todayPending:     Int    = 0,
    @SerializedName("todayCancelled")   val todayCancelled:   Int    = 0,
    @SerializedName("todayNetValue")    val todayNetValue:    Double = 0.0,
    @SerializedName("totalNetValue")    val totalNetValue:    Double = 0.0,
    @SerializedName("todayCollected")   val todayCollected:   Double = 0.0,
    @SerializedName("totalCollected")   val totalCollected:   Double = 0.0
)
