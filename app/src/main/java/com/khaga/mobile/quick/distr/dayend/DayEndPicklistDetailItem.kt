package com.khaga.mobile.quick.distr.dayend

import com.khaga.mobile.quick.api.model.PaymentModeEntry

data class DayEndPicklistDetailItem(
    val direId: Long?,
    val invoiceNo: String?,
    val picklistNo: String?,
    val custDesc: String?,
    val delivered: Boolean?,
    val netValue: Double?,
    val paymentAmount: Double?,
    val paymentModes: List<PaymentModeEntry>?,
    val reason: String?
)
