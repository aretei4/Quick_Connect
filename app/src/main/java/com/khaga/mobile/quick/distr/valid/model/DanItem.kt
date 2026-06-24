package com.khaga.mobile.quick.distr.valid.model

import com.google.gson.annotations.SerializedName

data class DanItem(
    @SerializedName("danId")     val danId:     Long,
    @SerializedName("danCode")   val danCode:   String,
    @SerializedName("date")      val date:      String?,
    @SerializedName("agentId")   val agentId:   String?,
    @SerializedName("agentName") val agentName: String?,
    @SerializedName("agentCode") val agentCode: String?,
    @SerializedName("picklists") val picklists: List<DanPicklist>?
)

data class DanPicklist(
    @SerializedName("no")          val no:          Int?,
    @SerializedName("direId")      val direId:      Long,
    @SerializedName("invoiceNo")   val invoiceNo:   String?,
    @SerializedName("picklistNo")  val picklistNo:  String?,
    @SerializedName("custName")    val custName:    String?,
    @SerializedName("custNo")      val custNo:      String?,
    @SerializedName("netValue")    val netValue:    Double?
)
