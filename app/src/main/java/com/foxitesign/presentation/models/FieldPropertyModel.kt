package com.foxitesign.presentation.models

import android.os.Parcel
import android.os.Parcelable
import android.util.Log

data class FieldPropertyModel(
    var name: String?,
    var textfieldName: String?,
    var type: String?,
    var textAlignment: String?,
    var fontColor: String?,
    var dateFormat: String?,
    var characterLimit: Int?,
    var documentNumber: Int?,
    var fieldTagId: Int?,
    var fontSize: Int?,
    var height: Int?,
    var width: Int?,
    var pageNumber: Int?,
    var party: Int?,
    var readOnly: Boolean?,
    var required: Boolean?,
    var systemField: Int?,
    var tabOrder: Int?,
    var x: Int?,
    var y: Int?,
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readInt(),
        parcel.readInt(),
        parcel.readInt(),
        parcel.readInt(),
        parcel.readInt(),
        parcel.readInt(),
        parcel.readInt(),
        parcel.readInt(),
        parcel.readBoolean(),
        parcel.readBoolean(),
        parcel.readInt(),
        parcel.readInt(),
        parcel.readInt(),
        parcel.readInt()
    )

    override fun writeToParcel(dest: Parcel?, flags: Int) {
    }

    override fun describeContents(): Int {
        Log.e("", "")
        return 0
    }

    companion object CREATOR : Parcelable.Creator<FieldPropertyModel> {
        override fun createFromParcel(parcel: Parcel): FieldPropertyModel {
            return FieldPropertyModel(parcel)
        }

        override fun newArray(size: Int): Array<FieldPropertyModel?> {
            return arrayOfNulls(size)
        }
    }
}