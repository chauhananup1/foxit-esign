package xyz.core.home.data

import xyz.core.home.domain.HomeData
import xyz.core.domain.Either
import xyz.core.domain.Failure

interface HomeDataSource {
    suspend fun getWaitingForMySignature(esignToken: String): Either<Failure, HomeData>
    suspend fun getWaitingForOtherSignature(esignToken: String): Either<Failure, HomeData>
    suspend fun getDraft(esignToken: String): Either<Failure, HomeData>
    suspend fun getExecuted(esignToken: String): Either<Failure, HomeData>
}