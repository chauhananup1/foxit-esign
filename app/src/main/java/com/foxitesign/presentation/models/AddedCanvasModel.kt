package com.foxitesign.presentation.models

import com.foxitesign.presentation.createDocuments.preparedocument.adapter.CustomCanvasItem

data class AddedCanvasModel(
    var canvasIndex: Int?,
    var canvasItems: CustomCanvasItem,
)