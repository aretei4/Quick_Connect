package com.khaga.mobile.quick.api

import com.google.gson.annotations.SerializedName

data class PicklistItem(
    @SerializedName("direId")       val direId:       Long   = 0L,
    @SerializedName("invoiceNo")    val invoiceNo:    String = "",
    @SerializedName("picklistNo")   val picklistNo:   String = "",
    @SerializedName("customerNo")   val customerNo:   String = "",
    @SerializedName("custDesc")     val custDesc:     String = "",
    @SerializedName("salesRepNo")   val salesRepNo:   String = "",
    @SerializedName("salesRepName") val salesRepName: String = "",
    @SerializedName("route")        val route:        String = "",
    @SerializedName("routeName")    val routeName:    String = "",
    @SerializedName("billingDate")  val billingDate:  Long   = 0L,
    @SerializedName("warehouse")    val warehouse:    String = "",
    @SerializedName("netValue")     val netValue:     Double = 0.0,
    @SerializedName("updateDate")   val updateDate:   Long   = 0L,
    @SerializedName("buId")         val buId:         Int    = 0,
    @SerializedName("custMobile")   val custMobile:   String = "",
    @SerializedName("assignStatus") val assignStatus: Int    = 0   // 0=PENDING, 1=FAILED, 2=DELIVERED
)
