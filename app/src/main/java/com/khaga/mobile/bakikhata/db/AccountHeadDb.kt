package com.khaga.mobile.bakikhata.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "AccountHead" )
data class AccountHeadDb(
    @ColumnInfo(name = "accHeadName") val accName: String?,
    @ColumnInfo(name = "accHeadCreation") val accHeadCreation: String?,
    @ColumnInfo(name = "lastUpdate") val lastUpdate: String?
){
    @PrimaryKey(autoGenerate = true)
    var achId: Int = 0
}

