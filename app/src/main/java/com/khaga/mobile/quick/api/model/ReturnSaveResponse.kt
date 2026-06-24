package com.khaga.mobile.quick.api.model

import com.google.gson.annotations.SerializedName

data class ReturnSaveResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("dirId")   val dirId:   Long?,
    @SerializedName("saved")   val saved:   Int?,
    @SerializedName("message") val message: String?
)
