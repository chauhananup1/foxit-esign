package xyz.core.templates.domain

data class CreateTemplateData(
    val allfields: List<Allfield>,
    val message: String,
    val result: String,
    val template: Template
)

