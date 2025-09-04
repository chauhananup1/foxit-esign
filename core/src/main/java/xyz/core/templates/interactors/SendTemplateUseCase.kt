package xyz.core.templates.interactors

import xyz.core.templates.data.TemplatesRepository
import xyz.core.templates.domain.SendTemplateParams
import xyz.core.templates.domain.ValidateSignFieldParams

class SendTemplateUseCase(private val repository: TemplatesRepository) {
    suspend operator fun invoke(params: SendTemplateParams) =
        repository.sendTemplate(params)
}

