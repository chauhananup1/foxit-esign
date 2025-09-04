package com.foxitesign.presentation.models

import xyz.core.templates.domain.TemplatePartyPermission

data class DownloadedTemplateModel(
    var templateName: String?,

    var numberOfPages: Int?,
    var templateId: Int?,
    var ImageBitmap: String?,
    val templatePartyPermissions: ArrayList<TemplatePartyPermission>,


//    ) : Parcelable {
//    constructor(parcel: Parcel) : this(
//
//        parcel.readString(),
//        parcel.readInt(),
//        parcel.readInt(),
//        parcel.readString()
//
//    )
//
//    override fun writeToParcel(dest: Parcel?, flags: Int) {
//    }
//
//    override fun describeContents(): Int {
//        return 0
//    }
//
//    companion object CREATOR : Parcelable.Creator<DownloadedTemplateModel> {
//        override fun createFromParcel(parcel: Parcel): DownloadedTemplateModel {
//            return DownloadedTemplateModel(parcel)
//        }
//
//        override fun newArray(size: Int): Array<DownloadedTemplateModel?> {
//            return arrayOfNulls(size)
//        }
//    }

//}
)