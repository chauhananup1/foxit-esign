package xyz.core.documents.interactors

import xyz.core.documents.data.GetDocumentsRepository

class AllWaitingDocumentsUseCase(private val repository: GetDocumentsRepository) {

    suspend operator fun invoke(startIndex: Int, esignToken: String) =
        repository.getAllWaitingDocuments(startIndex, esignToken)
}

