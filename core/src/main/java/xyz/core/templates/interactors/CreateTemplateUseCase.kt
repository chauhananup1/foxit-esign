package xyz.core.templates.interactors

import xyz.core.templates.data.TemplatesRepository

class CreateTemplateUseCase(private val repository: TemplatesRepository) {
    suspend operator fun invoke(data: String, docList: ArrayList<String>) = repository.createTemplate(data, docList)
}

