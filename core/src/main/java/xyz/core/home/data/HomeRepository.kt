package xyz.core.home.data

import xyz.core.home.domain.HomeData
import xyz.core.domain.Either
import xyz.core.domain.Failure

class HomeRepository(private val dataSource: HomeDataSource) {
    suspend fun getWaitingForMySignature(esignToken: String): Either<Failure, HomeData> =
        dataSource.getWaitingForMySignature(esignToken)
    suspend fun getWaitingForOtherSignature(esignToken: String): Either<Failure, HomeData> =
        dataSource.getWaitingForOtherSignature(esignToken)
    suspend fun getDraft(esignToken: String): Either<Failure, HomeData> =
        dataSource.getDraft(esignToken)
    suspend fun getExecuted(esignToken: String): Either<Failure, HomeData> =
        dataSource.getExecuted(esignToken)
}