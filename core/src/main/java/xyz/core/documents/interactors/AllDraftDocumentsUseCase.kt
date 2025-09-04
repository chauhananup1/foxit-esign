package xyz.core.documents.interactors

import xyz.core.documents.data.GetDocumentsRepository

class AllDraftDocumentsUseCase(private val repository: GetDocumentsRepository) {

    suspend operator fun invoke(startIndex: Int, esignToken: String) =
        repository.getAllDraftDocuments(startIndex, esignToken)
}

