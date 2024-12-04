package com.khaga.mobile.bakikhata.model

import android.os.Parcel
import android.os.Parcelable

data class TotalModel(
    var accId: String?,
    var given: Double?,
    var taken: Double?
) : Parcelable {

    constructor(parcel: Parcel) : this(
        parcel.readString(),
        parcel.readValue(Double::class.java.classLoader) as? Double,
        parcel.readValue(Double::class.java.classLoader) as? Double
    ) {
    }

    constructor() :this(null,null,null)

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(accId)
        parcel.writeValue(given)
        parcel.writeValue(taken)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<TotalModel> {
        override fun createFromParcel(parcel: Parcel): TotalModel {
            return TotalModel(parcel)
        }

        override fun newArray(size: Int): Array<TotalModel?> {
            return arrayOfNulls(size)
        }
    }

}