package com.foxitesign.presentation.models

import android.os.Parcel
import android.os.Parcelable
import android.util.Log

data class DependentFieldsModel(
    var parentFieldValue: String?,
    var dependentFieldName: String?,
    var options: String?,
    var parentFieldName: String?,

    ) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString()

    )

    override fun writeToParcel(dest: Parcel?, flags: Int) {
    }

    override fun describeContents(): Int {
        Log.e("", "")
        return 0
    }

    companion object CREATOR : Parcelable.Creator<DependentFieldsModel> {
        override fun createFromParcel(parcel: Parcel): DependentFieldsModel {
            return DependentFieldsModel(parcel)
        }

        override fun newArray(size: Int): Array<DependentFieldsModel?> {
            return arrayOfNulls(size)
        }
    }
}