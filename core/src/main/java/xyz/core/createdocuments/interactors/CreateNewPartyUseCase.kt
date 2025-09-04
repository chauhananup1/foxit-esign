package xyz.core.createdocuments.interactors

import xyz.core.createdocuments.data.CreateDocumentsRepository
import xyz.core.createdocuments.domain.CreateNewPartyParams

class CreateNewPartyUseCase(private val repository: CreateDocumentsRepository) {
    suspend operator fun invoke(params: CreateNewPartyParams) = repository.createNewPartyId(params)
}

