package com.khaga.mobile.quick.distr.dayend

import com.khaga.mobile.quick.api.model.PaymentModeEntry

data class DeliveryStatusItem(
    val delivery_id: String?,
    val picklist_no: String?,
    val delivered: Boolean,
    val otp: Boolean,
    val payment_amount: Double,
    val paymentModes: List<PaymentModeEntry>?,
    val reason: String?,
    val delivery_date: String?
)
