package xyz.core.templates.domain

data class SendTemplateParams(
    val editEmailTemplate: ArrayList<SendTemplateLocalModel>,
    val folderName: String,
    val inPersonEnable: Boolean,
    val parties: ArrayList<SendTempatePartyModel>,
    val sendNow: Boolean,
    val senderEmail: String,
    val signInSequence: Boolean,
    val templateIds: ArrayList<Int>,
)
