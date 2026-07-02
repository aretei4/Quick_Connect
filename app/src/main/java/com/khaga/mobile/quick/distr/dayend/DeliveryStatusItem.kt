package com.khaga.mobile.quick.distr.dayend

import com.google.gson.annotations.SerializedName
import com.khaga.mobile.quick.api.model.PaymentModeEntry

data class DeliveryStatusItem(
    @SerializedName("delivery_id")    val delivery_id:    String?,
    @SerializedName("direId")         val direId:         Long?,
    @SerializedName("picklist_no")    val picklist_no:    String?,
    @SerializedName("invoiceNo")      val invoiceNo:      String?,
    @SerializedName("status")         val status:         String?,   // "DELIVERED" | "FAILED" | "PENDING"
    @SerializedName("otp")            val otp:            Boolean,
    @SerializedName("payment_amount") val payment_amount: Double,
    @SerializedName("paymentModes")   val paymentModes:   List<PaymentModeEntry>?,
    @SerializedName("reason")         val reason:         String?,
    @SerializedName("delivery_date")  val delivery_date:  String?
) {
    val delivered: Boolean get() = status == "DELIVERED"
}
