package xyz.core.templates.domain

data class MyTemplateData(
    val allfields: List<Allfield>,
    val result: String,
    val template: Template,
)

data class Allfield(
    val allowEdit: Boolean,
    val allowEmptyParentTagValue: Boolean,
    val checkParentTagValueContains: Boolean,
    val companyId: Int,
    val conditionResult: Any,
    val contractId: Int,
    val coordinateXRatio: Double,
    val coordinateYRatio: Double,
    val createdBy: Int,
    val createdDate: Any,
    val customFieldName: Any,
    val dependent: Boolean,
    val docFieldId: String,
    val documentPageNumber: Int,
    val elementHeightRatio: Double,
    val elementWidthRatio: Double,
    val fieldTagId: Int,
    val fieldType: String,
    val parentTagId: String,
    val parentTagValueToCompare: String,
    val parentTagValueisBlank: Boolean,
    val partyResponsible: Int,
    val partyResponsibleSequence: Int,
    val required: Boolean,
    val shareAll: Boolean,
    val signatureId: Any,
    val tabOrder: Any,
    val templateId: Int,
    val versionId: Int,
)

data class Template(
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
    val templatePartyPermissions: List<TemplatePartyPermission>,
    val templateType: Any,
    val totalPages: Int,
)


data class TemplatePartyPermission(
    val partyId: Int,
    val partySequence: Int,
    val templateId: Int,
    val templatePermissions: String,
    val template_party_id: Int,

    )