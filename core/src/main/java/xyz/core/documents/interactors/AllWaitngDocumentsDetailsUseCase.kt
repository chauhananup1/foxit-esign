package xyz.core.documents.interactors

import xyz.core.documents.data.GetDocumentsRepository

class AllWaitngDocumentsDetailsUseCase(private val repository: GetDocumentsRepository) {

    suspend operator fun invoke(folderids: String, esignToken: String) =
        repository.getAllWaitingDocumentsDetails(folderids, esignToken)
}

