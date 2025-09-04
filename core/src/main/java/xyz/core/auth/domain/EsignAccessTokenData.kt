package xyz.core.auth.domain

data class EsignAccessTokenData(
    val access_token: String,
    val expires_in: Int,
    val instance_url: String,
    val refresh_token: String,
    val result: String,
    val token_type: String
)