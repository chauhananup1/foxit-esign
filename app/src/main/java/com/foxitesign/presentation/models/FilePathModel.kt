package com.foxitesign.presentation.models

import android.os.Parcel
import android.os.Parcelable
import android.util.Log

data class FilePathModel(
    var filePath: String?,
    var thumbNailPath: String?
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

    companion object CREATOR : Parcelable.Creator<FilePathModel> {
        override fun createFromParcel(parcel: Parcel): FilePathModel {
            return FilePathModel(parcel)
        }

        override fun newArray(size: Int): Array<FilePathModel?> {
            return arrayOfNulls(size)
        }
    }
}