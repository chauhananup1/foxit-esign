package xyz.core.templates.domain

data class ValidateSignFieldData(
    val allSigningWithParties: AllSigningWithParties,
    val result: String,
    val totalSignField: Int,
)

data class AllSigningWithParties(
    val `1`: Int,
    val `2`: Int,
)