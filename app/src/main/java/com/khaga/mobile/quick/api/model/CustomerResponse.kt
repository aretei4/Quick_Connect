package com.khaga.mobile.quick.api.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize


data class CustomerResponse(
    val custNo: String?,
    val custDesc: String?,
    val custMobile: String?,
    val address: String?,
    val pin: String?,
    val lat: Double?,
    val lon: Double?
)


