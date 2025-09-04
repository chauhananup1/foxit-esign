package xyz.core.home.interactors

import xyz.core.home.data.HomeRepository

class HomeExecutedUseCase(private val repository: HomeRepository) {
    suspend operator fun invoke(esignToken:String) = repository.getExecuted(esignToken)
}

