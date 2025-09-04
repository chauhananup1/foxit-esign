package xyz.core.createdocuments.domain

data class GetEmailTemplateData(
    val emailTemplatesList: List<EmailTemplates>,
    val email_templates: Int,
    val result: String,
)

data class EmailTemplates(
    val companyId: Int,
    val emailDefault: Boolean,
    val emailTemplateCreationDate: String,
    val emailTemplateDesc: String,
    val emailTemplateHtmlBody: String,
    val emailTemplateId: Int,
    val emailTemplateName: String,
    val emailTemplateSubject: String,
)