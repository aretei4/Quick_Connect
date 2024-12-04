package com.khaga.mobile.bakikhata.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "AccountDetails" )
data class AccountDetailsDb(
    @ColumnInfo(name = "accName") val accName: String?,
    @ColumnInfo(name = "accGiven") val accGiven: Double?,
    @ColumnInfo(name = "accTaken") val accTaken: Double?,
    @ColumnInfo(name = "prevBalance") val prevBalance: Double?,
    @ColumnInfo(name = "accMobile") val accMobile: String?,
    @ColumnInfo(name = "loginId") val loginId: Int?,
    @ColumnInfo(name = "lastUpdate") val lastUpdate: String?
){
    @PrimaryKey(autoGenerate = true)
    var id: Int = 0
}

