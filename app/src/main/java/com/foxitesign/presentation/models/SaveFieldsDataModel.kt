package com.foxitesign.presentation.models

import android.annotation.SuppressLint
import android.graphics.RectF
import android.os.Parcel
import android.os.Parcelable

@SuppressLint("ParcelCreator")
data class SaveFieldsDataModel(
    var fieldTitle: String?,
    var index: Int?,
    var rectF: RectF,
    var properties: ArrayList<Any>,
    var fieldView: Any,
    var pageNumber: Int?,
    var canvasIndex: Int?,
    var documentNumber:Int?
) : Parcelable {
    override fun describeContents(): Int {
        TODO("Not yet implemented")
    }

    override fun writeToParcel(dest: Parcel?, flags: Int) {
        TODO("Not yet implemented")
    }
}

class Properties(
    var title: String,
    var value: Any,
    var otherInfo: Any,
)

class MarkDependentField(
    var selectNameOfParentField: String,
    var selectNameOfParentFieldValue: String,
    var containsType: String,
    var containsValue: String,
    var checkDoubleButton: String,
    var checkDoubleButtonValue: Boolean,
)

class TextAlignmentAndSize(
    var fontSize: String,
    var fontSizeValue: String,
)

class CheckboxGroup(

    var allowCheckingOnlyOneCheckbox: String,
    var allowCheckingOnlyOneCheckboxValue: Boolean,
    var allowCheckingMultipleCheckbox: String,
    var allowCheckingMultipleCheckboxValue: Boolean,
    var checkboxGroupMandatory: String,
    var checkboxGroupMandatoryValue: Boolean,
)

class RadioButtonGroup(
    var radioButtonGroupMandatory: String,
    var radioButtonGroupMandatoryValue: Boolean,
)
