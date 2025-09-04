package xyz.core.home.interactors

import xyz.core.home.data.HomeRepository

class HomeSentUseCase(private val repository: HomeRepository) {
    suspend operator fun invoke(esignToken:String) = repository.getWaitingForOtherSignature(esignToken)
}

