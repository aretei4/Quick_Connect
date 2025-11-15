package com.khaga.mobile.bakikhata.api


data class PicklistItemResponse(
    val picklistNo: String,
    val salesOrderNo: String,
    val customerNo: String,
    val custDesc: String,
    val salesRepNo: String,
    val salesRepName: String,
    val route: String,
    val routeName: String,
    val billingDate: Long,
    val warehouse: String,
    val netValue: Double,
    val updateDate: Long,
    val buId: Int
)

