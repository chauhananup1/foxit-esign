package xyz.core.createdocuments.interactors

import xyz.core.createdocuments.data.CreateDocumentsRepository

class GetEmailTemplateUseCase(private val repository: CreateDocumentsRepository) {
    suspend operator fun invoke(esignToken: String) = repository.getEmailTemplate(esignToken)
}

