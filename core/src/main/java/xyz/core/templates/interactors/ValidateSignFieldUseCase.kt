package xyz.core.templates.interactors

import xyz.core.templates.data.TemplatesRepository
import xyz.core.templates.domain.ValidateSignFieldParams

class ValidateSignFieldUseCase(private val repository: TemplatesRepository) {
    suspend operator fun invoke(params: ValidateSignFieldParams) =
        repository.validateSignField(params)
}

