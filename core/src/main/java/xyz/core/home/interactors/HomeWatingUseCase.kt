package xyz.core.home.interactors

import xyz.core.home.data.HomeRepository

class HomeWatingUseCase(private val repository: HomeRepository) {
    suspend operator fun invoke(esignToken:String) = repository.getWaitingForMySignature(esignToken)
}

