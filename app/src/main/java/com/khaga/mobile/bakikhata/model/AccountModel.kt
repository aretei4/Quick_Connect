package com.khaga.mobile.bakikhata.model

import android.os.Parcel
import android.os.Parcelable

data class AccountModel(
    var accId: Int?,
    val accName: String?,
    val accMobileNo: String?,
    var accGiven: Double?,
    var accTaken: Double?,
    var prevBalance: Double?
) : Parcelable {

    constructor(parcel: Parcel) : this(
        parcel.readValue(Int::class.java.classLoader) as? Int,
        parcel.readString(),
        parcel.readString(),
        parcel.readValue(Double::class.java.classLoader) as? Double,
        parcel.readValue(Double::class.java.classLoader) as? Double,
        parcel.readValue(Double::class.java.classLoader) as? Double
    ) {
    }



    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeValue(accId)
        parcel.writeString(accName)
        parcel.writeString(accMobileNo)
        parcel.writeValue(accGiven)
        parcel.writeValue(accTaken)
        parcel.writeValue(prevBalance)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<AccountModel> {
        override fun createFromParcel(parcel: Parcel): AccountModel {
            return AccountModel(parcel)
        }

        override fun newArray(size: Int): Array<AccountModel?> {
            return arrayOfNulls(size)
        }
    }

}