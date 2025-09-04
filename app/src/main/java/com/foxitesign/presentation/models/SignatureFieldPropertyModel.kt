package com.foxitesign.presentation.models

import android.os.Parcel
import android.os.Parcelable
import android.util.Log

data class SignatureFieldPropertyModel(
    var characterLimit: Int?,
    var documentNumber: Int?,
    var fieldTagId: Int?,
    var height: Int?,
    var pageNumber: Int?,
    var party: Int?,
    var readOnly: Boolean?,
    var required: Boolean?,
    var multicheck: Boolean?,
    var systemField: Boolean?,
    var tabOrder: Int?,
    var type: String?,
    var width: Int?,
    var x: Int?,
    var y: Int?,
    var fontColor: String?,
    var textAlignment: String?,
    var name: String?,
    var textfieldName: String?,
    var fontSize: Int?,
    var value: String?,
    var dateFormat: String?,
    var validation: String?,
    var inputType: String?,
    var url: String?,
    var charToDisplay: Int?,
    var fieldTag: String?,
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readInt(),
        parcel.readInt(),
        parcel.readInt(),
        parcel.readInt(),
        parcel.readInt(),
        parcel.readInt(),
        parcel.readBoolean(),
        parcel.readBoolean(),
        parcel.readBoolean(),
        parcel.readBoolean(),
        parcel.readInt(),
        parcel.readString(),
        parcel.readInt(),
        parcel.readInt(),
        parcel.readInt(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readInt(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readInt(),
        parcel.readString(),

        )

    override fun writeToParcel(dest: Parcel?, flags: Int) {
    }

    override fun describeContents(): Int {
        Log.e("", "")
        return 0
    }

    companion object CREATOR : Parcelable.Creator<SignatureFieldPropertyModel> {
        override fun createFromParcel(parcel: Parcel): SignatureFieldPropertyModel {
            return SignatureFieldPropertyModel(parcel)
        }

        override fun newArray(size: Int): Array<SignatureFieldPropertyModel?> {
            return arrayOfNulls(size)
        }
    }
}