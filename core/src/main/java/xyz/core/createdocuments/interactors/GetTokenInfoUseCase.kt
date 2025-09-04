package xyz.core.createdocuments.interactors

import xyz.core.createdocuments.data.CreateDocumentsRepository

class GetTokenInfoUseCase(private val repository: CreateDocumentsRepository) {
    suspend operator fun invoke(esignToken: String) = repository.getTokenInfo(esignToken)
}

