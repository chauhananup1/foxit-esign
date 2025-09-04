package xyz.network.dataSources

import xyz.core.auth.domain.AuthFailure
import xyz.core.domain.Either
import xyz.core.domain.Failure
import xyz.core.home.data.HomeDataSource
import xyz.core.home.domain.HomeData
import xyz.database.SharedPreferenceManager
import xyz.network.adapter.NetworkResponse
import xyz.network.retrofit.ApiServiceEsignSecond

class ServerHomeDataSourceEsign(
    private val apiServiceEsignSecond: ApiServiceEsignSecond
) : HomeDataSource {


    override suspend fun getWaitingForMySignature(esignToken: String): Either<Failure, HomeData> {
        return when (val response =
            apiServiceEsignSecond.getWaitingForMySignature("application/json","Bearer $esignToken")) {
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
    override suspend fun getWaitingForOtherSignature(esignToken: String): Either<Failure, HomeData> {
        return when (val response =
            apiServiceEsignSecond.getWaitingForOtherSignature("application/json","Bearer $esignToken")) {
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
    override suspend fun getDraft(esignToken: String): Either<Failure, HomeData> {
        return when (val response =
            apiServiceEsignSecond.getDraft("application/json","Bearer $esignToken")) {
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

    override suspend fun getExecuted(esignToken: String): Either<Failure, HomeData> {
        return when (val response =
            apiServiceEsignSecond.getExecuted("application/json","Bearer $esignToken")) {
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