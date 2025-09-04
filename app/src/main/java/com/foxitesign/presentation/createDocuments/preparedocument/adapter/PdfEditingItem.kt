package com.foxitesign.presentation.createDocuments.preparedocument.adapter

import android.graphics.Bitmap
import com.foxitesign.dragutils.MyCustomCanvas

class PdfEditingItem(
    var bitmap: Bitmap,
    var canvasItems: ArrayList<CustomCanvasItem>,
)

class CustomCanvasItem(
    var itemType: String,
    var canvasItem: MyCustomCanvas,
    var x: Int,
    var y: Int,
)

enum class ViewType {
    SignatureField, InitialsField, SignerNameField, DateSigned, TextBox, ImageField, CheckboxField,
    RadioButton,AttachmentField, Default
}