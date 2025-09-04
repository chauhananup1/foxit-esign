package xyz.core.createdocuments.domain

data class GetAllRecipientsData(
    val recepients_list: List<Recepients>,
    val result: String,
    val total_recepients: Int
)

data class Recepients(
    val active: Boolean,
    val address: String,
    val authenticationLevel: String,
    val companyId: Int,
    val dateCreated: Long,
    val department: Any,
    val dialingCode: String,
    val docDateFilter: String,
    val docStatusFilter: String,
    val emailId: String,
    val expandSidebar: Boolean,
    val firstName: String,
    val lastName: String,
    val loginCount: Int,
    val managerId: Any,
    val mobileNumber: String,
    val optOutEmails: Boolean,
    val partyId: Int,
    val passwordUpdateDate: Any,
    val passwordUpdateStatus: Boolean,
    val placeholder: Boolean,
    val requestLocale: String,
    val sendMailForPasswordReset: Boolean,
    val share_among_department: Boolean,
    val title: Any,
    val uniquePartyId: String,
    val userRole: String,
    val userSecureFieldAccess: Boolean
)