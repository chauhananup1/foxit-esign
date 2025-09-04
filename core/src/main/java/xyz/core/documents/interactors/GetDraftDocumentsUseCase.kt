package xyz.core.documents.interactors

import xyz.core.documents.data.GetDocumentsRepository

class GetDraftDocumentsUseCase(private val repository: GetDocumentsRepository) {

    suspend operator fun invoke(folderId: Int, esignToken: String) =
        repository.getDraftDocumentDetails(folderId, esignToken)
}

