package com.foxitesign.presentation.models

import android.os.Parcel
import android.os.Parcelable
import android.util.Log

data class AddedViewModel(
    var selectedTitle: String?,
    var width: Int?,
    var height: Int?,
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString(),
        parcel.readInt(),
        parcel.readInt()
    )

    override fun writeToParcel(dest: Parcel?, flags: Int) {
    }

    override fun describeContents(): Int {
        Log.e("", "")
        return 0
    }

    companion object CREATOR : Parcelable.Creator<AddedViewModel> {
        override fun createFromParcel(parcel: Parcel): AddedViewModel {
            return AddedViewModel(parcel)
        }

        override fun newArray(size: Int): Array<AddedViewModel?> {
            return arrayOfNulls(size)
        }
    }
}