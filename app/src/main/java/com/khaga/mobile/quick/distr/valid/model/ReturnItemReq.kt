package com.khaga.mobile.quick.distr.valid.model

import com.google.gson.annotations.SerializedName

data class ReturnItemReq(
    @SerializedName("serial")      val serial:      String?,
    @SerializedName("description") val description: String?,
    @SerializedName("billQty")     val billQty:     Double?,
    @SerializedName("billAmt")     val billAmt:     Double?,
    @SerializedName("returnQty")   val returnQty:   Double?,
    @SerializedName("returnAmt")   val returnAmt:   Double?,
    @SerializedName("reason")      val reason:      String?,
    @SerializedName("custom")      val custom:      Boolean = false
)
