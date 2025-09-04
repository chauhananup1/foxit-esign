package xyz.core.auth.data

import xyz.core.auth.domain.*
import xyz.core.domain.Either
import xyz.core.domain.Failure

interface AuthDataSourceEsign {

    suspend fun getEsignToken(foxitToken: String): Either<Failure, EsignAccessTokenData>
   }
