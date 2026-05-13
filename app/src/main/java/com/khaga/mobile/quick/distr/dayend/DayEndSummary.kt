package com.khaga.mobile.quick.distr.dayend


data class DayEndSummary(
    val total: Int,
    val delivered: Int,
    val failed: Int,
    val totalAmount: Double,
    val amountByPaymentMode: Map<String, Double>
)