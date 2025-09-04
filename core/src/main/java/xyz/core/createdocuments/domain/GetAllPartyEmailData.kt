package xyz.core.createdocuments.domain

 data class GetAllPartyEmailData(
    val allActiveUsers: Int,
    val allInactiveUsers: Int,
    val usersList: List<Users>
)

data class Users(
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
    val mobileNumber: Any,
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