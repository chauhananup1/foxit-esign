package xyz.core.templates.interactors

import xyz.core.templates.data.TemplatesRepository

class MyTemplatesUseCase(private val repository: TemplatesRepository) {
    suspend operator fun invoke(esignToken: String, templateId: Int) = repository.getMyTemplate(esignToken,templateId)
}

