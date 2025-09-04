package xyz.network.dataSources

import xyz.core.auth.data.AuthDataSourceEsign
import xyz.core.auth.domain.AuthFailure
import xyz.core.auth.domain.EsignAccessTokenData
import xyz.core.domain.Either
import xyz.core.domain.Failure
import xyz.database.SharedPreferenceManager
import xyz.network.adapter.NetworkResponse
import xyz.network.retrofit.ApiServiceEsign

class ServerAuthDataSourceEsign(
    private val apiServiceEsign: ApiServiceEsign,
    private val preferenceManager: SharedPreferenceManager
) : AuthDataSourceEsign {


    override suspend fun getEsignToken(
        foxitToken: String
    ): Either<Failure, EsignAccessTokenData> {
        return when (val response = apiServiceEsign.getEsignToken(

            foxitToken
        )) {
            is NetworkResponse.Success -> {
                return Either.Right(
                    response.body
                )
            }
            is NetworkResponse.ApiError -> Either.Left(AuthFailure.UnknownError(response.body.error))
            is NetworkResponse.NetworkError -> Either.Left(Failure.NetworkConnection)
            is NetworkResponse.UnknownError -> Either.Left(Failure.ServerError)
        }
    }
}