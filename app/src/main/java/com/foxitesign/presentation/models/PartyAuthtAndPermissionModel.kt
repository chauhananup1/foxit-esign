package com.foxitesign.presentation.models

import android.os.Parcel
import android.os.Parcelable
import android.util.Log

data class PartyAuthtAndPermissionModel(
    var authType: String?,

    var permissionType: String?
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString(),
        parcel.readString()
    )

    override fun writeToParcel(dest: Parcel?, flags: Int) {
    }

    override fun describeContents(): Int {
        Log.e("","")
        return 0
    }

    companion object CREATOR : Parcelable.Creator<PartyAuthtAndPermissionModel> {
        override fun createFromParcel(parcel: Parcel): PartyAuthtAndPermissionModel {
            return PartyAuthtAndPermissionModel(parcel)
        }

        override fun newArray(size: Int): Array<PartyAuthtAndPermissionModel?> {
            return arrayOfNulls(size)
        }
    }
}