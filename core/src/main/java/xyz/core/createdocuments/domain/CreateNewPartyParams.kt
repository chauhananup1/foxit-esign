package xyz.core.createdocuments.domain

data class CreateNewPartyParams(
    val allowAdvancedEmailValidation: Boolean,
    val inPersonEnable: Boolean,
    val dialingCode: String,
    val firstName: String,
    val lastName: String,
    val hostEmailId: String,
    val partyEmailId: String,
    val mobileNumber: Long,
)
