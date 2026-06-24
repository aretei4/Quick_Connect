package com.khaga.mobile.quick.distr.valid.model

/** UI model for a single payment mode entry within a picklist */
data class PaymentMode(
    val mode:     String = "CASH",
    val amt:      Double = 0.0,
    val ref:      String = "",
    val chequeNo: String = "",
    val bank:     String = ""
)

/** UI model for a return row in the EditReturnSheet */
data class ReturnRow(
    val id:        Long    = System.currentTimeMillis() + (Math.random() * 1000).toLong(),
    var serial:    String  = "",
    var desc:      String  = "",
    var billQty:   String  = "",
    var billAmt:   String  = "",
    var returnQty: String  = "",
    var returnAmt: String  = "",
    var reason:    String  = "",
    var selected:  Boolean = true
)

/** Per-picklist state held in SettleReturns tab */
data class PicklistReturnState(
    val picklist:  DanPicklist,
    var rows:      MutableList<ReturnRow> = mutableListOf(ReturnRow()),
    var approved:  Boolean = false
)

/** Per-picklist state held in SettlePayment tab */
data class PicklistPaymentState(
    val picklist:  DanPicklist,
    var modes:     MutableList<PaymentMode> = mutableListOf(PaymentMode()),
    var saved:     Boolean = false
)
