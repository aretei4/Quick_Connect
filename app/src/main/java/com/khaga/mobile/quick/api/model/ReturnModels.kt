package com.khaga.mobile.quick.api.model

import com.google.gson.annotations.SerializedName

/** A single editable row in the partial-return table (UI state only — not sent to API). */
data class ReturnItem(
    val id: Long            = System.nanoTime(),
    var serial:    String   = "",
    var desc:      String   = "",
    var billQty:   String   = "",
    var billAmt:   String   = "",
    var returnQty: String   = "",
    var returnAmt: String   = "",
    var reason:    String   = ""
)

/** One serialised row sent to /api/dan/returns */
data class ReturnItemDto(
    @SerializedName("serial")    val serial:    String,
    @SerializedName("desc")      val desc:      String,
    @SerializedName("billQty")   val billQty:   Double,
    @SerializedName("billAmt")   val billAmt:   Double,
    @SerializedName("returnQty") val returnQty: Double,
    @SerializedName("returnAmt") val returnAmt: Double,
    @SerializedName("reason")    val reason:    String
)

/** Request body for POST /api/dan/returns */
data class ReturnRequest(
    @SerializedName("deliveryId")  val deliveryId:  String,
    @SerializedName("direId")      val direId:      Long,
    @SerializedName("ndType")      val ndType:      String,   // "full" | "partial"
    @SerializedName("reason")      val reason:      String,
    @SerializedName("items")       val items:       List<ReturnItemDto>
)
