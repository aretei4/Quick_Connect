package com.khaga.mobile.quick.api.model

import com.google.gson.annotations.SerializedName

data class CompanyResponse(
    @SerializedName("id")      val id:      Long,
    @SerializedName("name")    val name:    String,
    @SerializedName("code")    val code:    String,
    @SerializedName("baseUrl") val baseUrl: String
)
