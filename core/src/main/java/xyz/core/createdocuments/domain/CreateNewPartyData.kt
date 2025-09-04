package xyz.core.createdocuments.domain

data class CreateNewPartyData(
    val partyAdded: PartyAdded,
    val partyId: Int,
    val result: String
)

data class PartyAdded(
    val address: Any,
    val authenticationLevel: String,
    val companyId: Int,
    val dateCreated: Any,
    val dialingCode: String,
    val emailId: String,
    val firstName: String,
    val lastName: String,
    val mobileNumber: String,
    val optOutEmails: Boolean,
    val partyId: Int,
    val passwordUpdateDate: Any,
    val passwordUpdateStatus: Boolean,
    val placeholder: Boolean,
    val subcAddedDate: Long,
    val subcontractorDescription: Any,
    val subcontractorOrganization: Any,
    val uniquePartyId: String
)