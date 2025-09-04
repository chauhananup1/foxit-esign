package xyz.core.auth.data

import xyz.core.auth.domain.*
import xyz.core.domain.Either
import xyz.core.domain.Failure

class AuthRepositoryEsign(private val dataSource: AuthDataSourceEsign) {


    suspend fun getEsignToken(foxitToken: String,): Either<Failure, EsignAccessTokenData> =
        dataSource.getEsignToken(foxitToken)
}