package xyz.core.auth.data

import xyz.core.auth.domain.*
import xyz.core.domain.Either
import xyz.core.domain.Failure

interface AuthDataSource {

    suspend fun getToken(code: String): Either<Failure, AccessTokenData>
    suspend fun getEsignToken(foxitToken: String): Either<Failure, EsignAccessTokenData>
}
