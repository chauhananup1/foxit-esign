package xyz.core.auth.data

import xyz.core.auth.domain.*
import xyz.core.domain.Either
import xyz.core.domain.Failure

class AuthRepository(private val dataSource: AuthDataSource) {


    suspend fun getToken(code: String,): Either<Failure, AccessTokenData> =
        dataSource.getToken(code)

}