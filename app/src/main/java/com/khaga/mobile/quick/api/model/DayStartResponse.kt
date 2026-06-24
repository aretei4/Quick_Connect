package com.khaga.mobile.quick.api.model

data class DayStartResponse(
    val success: Boolean,
    val message: String?,
    val startTime: String?,          // "09:23 AM"
    val alreadyStarted: Boolean = false
)
