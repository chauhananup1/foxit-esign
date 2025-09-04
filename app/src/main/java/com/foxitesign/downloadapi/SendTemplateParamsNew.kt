package com.foxitesign.downloadapi

import com.foxitesign.presentation.models.FinalAddPartyModel
import com.foxitesign.presentation.models.TemplateLocalModel
import org.json.JSONObject

data class SendTemplateParamsNew(
    val editEmailTemplate: TemplateLocalModel,
    val folderName: String,
    val inPersonEnable: Boolean,
    val parties: ArrayList<Any>,
    val sendNow: Boolean,
    val senderEmail: String,
    val signInSequence: Boolean,
    val templateIds: ArrayList<Int>,
)
