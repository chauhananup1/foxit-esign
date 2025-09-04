package com.foxitesign.presentation.models

import android.os.Parcel
import android.os.Parcelable

data class AddPartyRecipientDetailsModel(
    var name: String?,
    var emailId: String?,
    var partyId: String?,
    var permission: String?,
    var isPerSonSigner: Boolean,
    var signInSequence: Boolean,
    var isNameUpdate: Boolean,
    var isSinglePerSonSigner: Boolean,
    var inPersonSignerEmail: String?,
    var sequence: Int?,
    var IsGroup: Boolean,
    var typeOfAuthentication: String?,
    var partyRole: String?,
    var mobileNo: String?,
    var bulkId: String?,
    var dialingCode: String?,
    var mobileNumber: String?,
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readBoolean(),
        parcel.readBoolean(),
        parcel.readBoolean(),
        parcel.readBoolean(),
        parcel.readString(),
        parcel.readInt(),
        parcel.readBoolean(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString()
    )

    override fun writeToParcel(dest: Parcel?, flags: Int) {
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<AddPartyRecipientDetailsModel> {
        override fun createFromParcel(parcel: Parcel): AddPartyRecipientDetailsModel {
            return AddPartyRecipientDetailsModel(parcel)
        }

        override fun newArray(size: Int): Array<AddPartyRecipientDetailsModel?> {
            return arrayOfNulls(size)
        }
    }
}