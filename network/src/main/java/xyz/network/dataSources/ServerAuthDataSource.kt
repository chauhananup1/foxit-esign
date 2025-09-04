package xyz.network.dataSources

import xyz.core.auth.data.AuthDataSource
import xyz.core.auth.domain.*
import xyz.core.domain.Either
import xyz.core.domain.Failure
import xyz.database.SharedPreferenceManager
import xyz.network.adapter.NetworkResponse
import xyz.network.retrofit.ApiService
import xyz.network.retrofit.ApiServiceEsign

class ServerAuthDataSource(
    private val apiService: ApiService,
//    private val apiServiceEsign: ApiServiceEsign,
    private val preferenceManager: SharedPreferenceManager
) : AuthDataSource {



    override suspend fun getToken(
        code: String
    ): Either<Failure, AccessTokenData> {
        return when (val response = apiService.getToken(
            "authorization_code",
            "d8bd1402-1328-4f8e-b0b7-67faec39cdfc",
            "420f49de-75c3-4164-862f-8b336d7d238c",
            "FoxiteSign://login",
            code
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

    override suspend fun getEsignToken(foxitToken: String): Either<Failure, EsignAccessTokenData> {
        TODO("Not yet implemented")
    }





}