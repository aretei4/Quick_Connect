package com.khaga.mobile.bakikhata.model

import android.os.Parcel
import android.os.Parcelable

data class TransModel(
    var id: String?,
    val mobileNo: String?,
    var transDate: String?,
    var transGave: Double?,
    var transGot: Double?,
    val transComment: String?,
    var transInterest: Double?,
    var interestDate: String?
) : Parcelable {

    constructor(parcel: Parcel) : this(
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readValue(Double::class.java.classLoader) as? Double,
        parcel.readValue(Double::class.java.classLoader) as? Double,
        parcel.readString(),
        parcel.readValue(Double::class.java.classLoader) as? Double,
        parcel.readString()
    ) {
    }

    constructor() :this(null,null,null,null,null,null,null,null)

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(id)
        parcel.writeString(mobileNo)
        parcel.writeString(transDate)
        parcel.writeValue(transGave)
        parcel.writeValue(transGot)
        parcel.writeString(transComment)
        parcel.writeValue(transInterest)
        parcel.writeString(interestDate)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<TransModel> {
        override fun createFromParcel(parcel: Parcel): TransModel {
            return TransModel(parcel)
        }

        override fun newArray(size: Int): Array<TransModel?> {
            return arrayOfNulls(size)
        }
    }

}