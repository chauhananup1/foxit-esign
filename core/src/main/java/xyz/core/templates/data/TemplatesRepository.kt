package xyz.core.templates.data

import xyz.core.createdocuments.domain.CreateFolderData
import xyz.core.domain.Either
import xyz.core.domain.Failure
import xyz.core.templates.domain.*
import java.util.*
import kotlin.collections.ArrayList

class TemplatesRepository(private val dataSource: TemplatesDataSource) {

    suspend fun getTemplatesList(esignToken: String): Either<Failure, TemplatesListData> =
        dataSource.getTemplatesList(esignToken)

    suspend fun getMyTemplate(
        esignToken: String,
        templateId: Int,
    ): Either<Failure, MyTemplateData> =
        dataSource.getMyTemplate(esignToken, templateId)

    suspend fun getPageImage(esignToken: String, templateId: Int): Either<Failure, MyTemplateData> =
        dataSource.getPageImage(esignToken, templateId)

    suspend fun createTemplate(
        data: String,
        path: ArrayList<String>,
    ): Either<Failure, CreateTemplateData> {
        return dataSource.createTemplate(data, path)
    }

    suspend fun validateSignField(params: ValidateSignFieldParams): Either<Failure, ValidateSignFieldData> =
        dataSource.validateSignField(params)

    suspend fun sendTemplate(params: SendTemplateParams): Either<Failure, ValidateSignFieldData> =
        dataSource.sendTemplate(params)
}