package com.khaga.mobile.quick.model



data class TransModel(
    var id: String?,
    val mobileNo: String?,
    var transDate: String?,
    var transGave: Double?,
    var transGot: Double?,
    val transComment: String?,
    var transInterest: Double?,
    var interestDate: String?,
    var transMode: String?
) {
}