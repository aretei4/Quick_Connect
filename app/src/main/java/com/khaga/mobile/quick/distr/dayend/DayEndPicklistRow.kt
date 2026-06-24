package com.khaga.mobile.quick.distr.dayend

import com.khaga.mobile.quick.api.model.PaymentModeEntry

data class DayEndPicklistRow(
    val direId: Long,
    val invoiceNo: String,
    val custDesc: String,
    val netValue: Double,
    val delivered: Boolean?,
    val paymentAmount: Double?,
    val paymentModes: List<PaymentModeEntry>?,
    val reason: String?
)
