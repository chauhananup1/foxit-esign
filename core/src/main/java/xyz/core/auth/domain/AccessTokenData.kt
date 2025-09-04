package xyz.core.auth.domain

data class AccessTokenData(
    val access_token: String,
    val expires_in: Int,
    val jti: String,
    val refresh_token: String,
    val scope: String,
    val token_type: String
)