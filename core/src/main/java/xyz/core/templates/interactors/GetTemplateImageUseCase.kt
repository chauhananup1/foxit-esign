package xyz.core.templates.interactors

import xyz.core.templates.data.TemplatesRepository

class GetTemplateImageUseCase(private val repository: TemplatesRepository) {
    suspend operator fun invoke(esignToken: String, templateId: Int) = repository.getPageImage(esignToken,templateId)
}

