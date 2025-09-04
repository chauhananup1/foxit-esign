package xyz.core.documents.interactors

import xyz.core.documents.data.GetDocumentsRepository
import xyz.core.templates.data.TemplatesRepository

class DownloadDocumentUseCase(private val repository: GetDocumentsRepository) {
    suspend operator fun invoke(esignToken: String, folderId: Int) = repository.downloadDocumentPdf(folderId,esignToken,)
}

