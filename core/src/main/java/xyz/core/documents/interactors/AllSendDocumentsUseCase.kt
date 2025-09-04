package xyz.core.documents.interactors

import xyz.core.documents.data.GetDocumentsRepository

class AllSendDocumentsUseCase(private val repository: GetDocumentsRepository) {

    suspend operator fun invoke(startIndex: Int, esignToken: String) =
        repository.getAllSentDocuments(startIndex, esignToken)
}

