package xyz.core.templates.data

import xyz.core.domain.Either
import xyz.core.domain.Failure
import xyz.core.templates.domain.*

interface TemplatesDataSource {
    suspend fun getTemplatesList(esignToken: String): Either<Failure, TemplatesListData>
    suspend fun getMyTemplate(esignToken: String, templateId: Int): Either<Failure, MyTemplateData>
    suspend fun getPageImage(esignToken: String, templateId: Int): Either<Failure, MyTemplateData>
    suspend fun createTemplate(
        data: String,
        path: ArrayList<String>,
    ): Either<Failure, CreateTemplateData>

    suspend fun validateSignField(params: ValidateSignFieldParams): Either<Failure, ValidateSignFieldData>
    suspend fun sendTemplate(params: SendTemplateParams): Either<Failure, ValidateSignFieldData>

}