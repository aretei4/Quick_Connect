package com.khaga.mobile.bakikhata.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "TransactionDetails" )
data class TransactionDetailsDb(
    @ColumnInfo(name = "accId") val accId: Int?,
    @ColumnInfo(name = "accName") val accName: String?,
    @ColumnInfo(name = "accGiven") val accGiven: Double?,
    @ColumnInfo(name = "accTaken") val accTaken: Double?,
    @ColumnInfo(name = "prevBalance") val prevBalance: Double?,
    @ColumnInfo(name = "accMobile") val accMobile: String?,
    @ColumnInfo(name = "lastUpdate") val lastUpdate: String?,
    @ColumnInfo(name = "roi") val roi: Double?,
    @ColumnInfo(name = "transComm") val transComm: String?,
    @ColumnInfo(name = "ledgerId") val ledgerId: String?,
    @ColumnInfo(name = "modeTrans") val modeTrans: String?
){
    @PrimaryKey(autoGenerate = true)
    var id: Int = 0
}

