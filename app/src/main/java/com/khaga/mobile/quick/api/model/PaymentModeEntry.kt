package com.khaga.mobile.quick.api.model

data class PaymentModeEntry(
    val mode: String,           // CASH | UPI | CHEQUE | CREDIT | BANK_TRANSFER
    val amount: Double,
    val chequeNo: String? = null,
    val bankName: String? = null,
    val referenceNo: String? = null  // UTR for UPI / ref for Bank Transfer
)
