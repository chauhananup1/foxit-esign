package com.foxitesign.presentation.models

data class AddedGroupModel(
    var allowNameChange: Boolean?,
    var allowSingleSignerInBulk: Boolean?,
    var emailGroupId: String?,
    var partyIsEmailGroup: Boolean?,
    var permission: String?,
    var sequence: Int?,
    var signerAuthLevel: String?,
    var workflowSequence: Int?,

    ) /*: Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readBoolean(),
        parcel.readString(),
        parcel.readString(),
        parcel.readInt(),
        parcel.readString(),
        parcel.readInt(),
        parcel.readString()

    )

    override fun writeToParcel(dest: Parcel?, flags: Int) {
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<FinalAddPartyModel> {
        override fun createFromParcel(parcel: Parcel): FinalAddPartyModel {
            return FinalAddPartyModel(parcel)
        }

        override fun newArray(size: Int): Array<FinalAddPartyModel?> {
            return arrayOfNulls(size)
        }
    }
}*/