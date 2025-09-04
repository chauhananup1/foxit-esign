package xyz.network.dataSources

import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import xyz.core.auth.domain.AuthFailure
import xyz.core.domain.Either
import xyz.core.domain.Failure
import xyz.core.templates.data.TemplatesDataSource
import xyz.core.templates.domain.*
import xyz.database.SharedPreferenceManager
import xyz.network.adapter.NetworkResponse
import xyz.network.retrofit.ApiServiceEsignSecond
import java.io.File

class ServerTemplatesDataSourceEsign(
    private val apiServiceEsignSecond: ApiServiceEsignSecond,
    private val preferenceManager: SharedPreferenceManager,
) : TemplatesDataSource {


    override suspend fun getTemplatesList(esignToken: String): Either<Failure, TemplatesListData> {
        return when (val response =
            apiServiceEsignSecond.getTemplatesList(esignToken)) {
            is NetworkResponse.Success -> {
                return Either.Right(
                    response.body
                )
            }
            is NetworkResponse.ApiError -> Either.Left(AuthFailure.UnknownError(response.body.error))
            is NetworkResponse.NetworkError -> Either.Left(Failure.NetworkConnection)
            is NetworkResponse.UnknownError -> Either.Left(Failure.ServerError)
        }
    }

    override suspend fun getMyTemplate(
        esignToken: String,
        templateId: Int,
    ): Either<Failure, MyTemplateData> {
        return when (val response =
            apiServiceEsignSecond.getMyTemplate(esignToken, templateId)) {
            is NetworkResponse.Success -> {
                return Either.Right(
                    response.body
                )
            }
            is NetworkResponse.ApiError -> Either.Left(AuthFailure.UnknownError(response.body.error))
            is NetworkResponse.NetworkError -> Either.Left(Failure.NetworkConnection)
            is NetworkResponse.UnknownError -> Either.Left(Failure.ServerError)
        }
    }

    override suspend fun getPageImage(
        esignToken: String,
        templateId: Int,
    ): Either<Failure, MyTemplateData> {
        return when (val response =
            apiServiceEsignSecond.getPageImage(esignToken, templateId, 1)) {
            is NetworkResponse.Success -> {
                return Either.Right(
                    response.body
                )
            }
            is NetworkResponse.ApiError -> Either.Left(AuthFailure.UnknownError(response.body.error))
            is NetworkResponse.NetworkError -> Either.Left(Failure.NetworkConnection)
            is NetworkResponse.UnknownError -> Either.Left(Failure.ServerError)
        }
    }

    override suspend fun createTemplate(
        data: String,
        path: ArrayList<String>,
    ): Either<Failure, CreateTemplateData> {


//        val parts = ArrayList<MultipartBody.Part>()
//        if (path.size > 0) {
//            for (item in path) {
//                val imageFile = File(item)
//                val requestImageFile =
//                    imageFile.asRequestBody("application/octet-stream".toMediaTypeOrNull())
//                parts.add(MultipartBody.Part.createFormData("file",
//                    imageFile.name,
//                    requestImageFile))
//            }
//        }
//
//
//        val finalData: RequestBody = data.toRequestBody("text/plain".toMediaTypeOrNull())

        val parts = ArrayList<MultipartBody.Part>()
        if (path.size > 0) {
            for (item in path) {
                val imageFile = File(item)
                val requestImageFile =
                    imageFile.asRequestBody("application/octet-stream".toMediaTypeOrNull())
                parts.add(MultipartBody.Part.createFormData("file",
                    imageFile.name,
                    requestImageFile))
            }

        }

        val finalData: RequestBody = data.toRequestBody("text/plain".toMediaTypeOrNull())

        return when (val response = apiServiceEsignSecond.createTemplate(
            "Bearer ${preferenceManager.getEsignToken()}",
            finalData,
            parts
        )) {
            is NetworkResponse.Success -> {
                return Either.Right(
                    response.body
                )
            }
            is NetworkResponse.ApiError -> Either.Left(AuthFailure.UnknownError(response.body.error))
            is NetworkResponse.NetworkError -> Either.Left(Failure.NetworkConnection)
            is NetworkResponse.UnknownError -> Either.Left(Failure.ServerError)
        }
    }

    override suspend fun validateSignField(params: ValidateSignFieldParams): Either<Failure, ValidateSignFieldData> {
        return when (val response = apiServiceEsignSecond.validateSignField("application/json",
            "Bearer ${preferenceManager.getEsignToken()}", params)) {
            is NetworkResponse.Success -> {
                return Either.Right(
                    response.body
                )
            }
            is NetworkResponse.ApiError -> Either.Left(AuthFailure.UnknownError(response.body.error))
            is NetworkResponse.NetworkError -> Either.Left(Failure.NetworkConnection)
            is NetworkResponse.UnknownError -> Either.Left(Failure.ServerError)
        }
    }

    override suspend fun sendTemplate(params: SendTemplateParams): Either<Failure, ValidateSignFieldData> {
        return when (val response = apiServiceEsignSecond.sendTemplate("application/json",
            "Bearer ${preferenceManager.getEsignToken()}", params)) {
            is NetworkResponse.Success -> {
                return Either.Right(
                    response.body
                )
            }
            is NetworkResponse.ApiError -> Either.Left(AuthFailure.UnknownError(response.body.error))
            is NetworkResponse.NetworkError -> Either.Left(Failure.NetworkConnection)
            is NetworkResponse.UnknownError -> Either.Left(Failure.ServerError)
        }
    }


}