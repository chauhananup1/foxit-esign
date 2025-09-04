package xyz.core.templates.domain

data class TemplatesListData(
    val result: String,
    val templatesList: ArrayList<Templates>,
    val total_templates: Int
)

data class Templates(
    var isChecked: Boolean,
    val companyId: Int,
    val editable: Boolean,
    val numberOfParties: Int,
    val shareAll: Boolean,
    val templateCreatedBy: TemplateCreatedBy,
    val templateCreationDate: Long,
    val templateCustomName: String,
    val templateDesc: Any,
    val templateId: Int,
    val templateLastUpdateDate: Long,
    val templateLastUpdatedBy: TemplateLastUpdatedBy,
    val templateName: String,
    val templatePartyPermissions: List<Any>,
    val templateType: Any,
    val totalPages: Int
)

data class TemplateCreatedBy(
    val active: Boolean,
    val address: Any,
    val authenticationLevel: String,
    val companyId: Int,
    val dateCreated: Any,
    val department: Any,
    val dialingCode: String,
    val docDateFilter: Any,
    val docStatusFilter: Any,
    val emailId: String,
    val expandSidebar: Boolean,
    val firstName: String,
    val lastName: String,
    val loginCount: Any,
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
    val uniquePartyId: Any,
    val userRole: Any,
    val userSecureFieldAccess: Boolean
)

data class TemplateLastUpdatedBy(
    val active: Boolean,
    val address: Any,
    val authenticationLevel: String,
    val companyId: Int,
    val dateCreated: Any,
    val department: Any,
    val dialingCode: String,
    val docDateFilter: Any,
    val docStatusFilter: Any,
    val emailId: String,
    val expandSidebar: Boolean,
    val firstName: String,
    val lastName: String,
    val loginCount: Any,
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
    val uniquePartyId: Any,
    val userRole: Any,
    val userSecureFieldAccess: Boolean
)