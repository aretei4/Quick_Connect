package com.khaga.mobile.quick.distr.dayend

import com.google.gson.annotations.SerializedName

data class PamtReturnItem(
    @SerializedName("direId")     val direId:     Long,
    @SerializedName("returnAmt")  val returnAmt:  Double,
    @SerializedName("custDesc")   val custDesc:   String?,
    @SerializedName("invoiceNo")  val invoiceNo:  String?,
    @SerializedName("picklistNo") val picklistNo: String?,
    @SerializedName("customerNo") val customerNo: String?,
    @SerializedName("netValue")   val netValue:   Double?
)
