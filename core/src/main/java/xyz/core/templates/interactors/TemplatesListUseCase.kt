package xyz.core.templates.interactors

import xyz.core.templates.data.TemplatesRepository

class TemplatesListUseCase(private val repository: TemplatesRepository) {
    suspend operator fun invoke(esignToken: String) =
        repository.getTemplatesList(esignToken)
}

