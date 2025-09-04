package xyz.network.dataSources

import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import xyz.core.auth.domain.AuthFailure
import xyz.core.createdocuments.data.CreateDocumentsDataSource
import xyz.core.createdocuments.domain.*
import xyz.core.domain.Either
import xyz.core.domain.Failure
import xyz.database.SharedPreferenceManager
import xyz.network.adapter.NetworkResponse
import xyz.network.retrofit.ApiServiceEsignSecond
import java.io.File

class ServerAddSignerDataSource(
    private val apiServiceEsignSecond: ApiServiceEsignSecond,
    private val preferenceManager: SharedPreferenceManager,
) : CreateDocumentsDataSource {


    override suspend fun getAllPartyEmails(esignToken: String): Either<Failure, GetAllPartyEmailData> {
        return when (val response =
            apiServiceEsignSecond.getAllPartyEmails("Bearer $esignToken")) {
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


    override suspend fun getAllRecipient(esignToken: String): Either<Failure, GetAllRecipientsData> {
        return when (val response =
            apiServiceEsignSecond.getAllRecipient(esignToken)) {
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


    override suspend fun getTokenInfo(esignToken: String): Either<Failure, GetTokenInfoData> {
        return when (val response =
            apiServiceEsignSecond.getTokenInfo(esignToken)) {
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

    override suspend fun getAllEmailsGroups(esignToken: String): Either<Failure, GetAllEmailGroupsData> {
        return when (val response =
            apiServiceEsignSecond.getAllEmailsGroups("application/json", "Bearer $esignToken")) {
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

    override suspend fun getEmailTemplate(esignToken: String): Either<Failure, GetEmailTemplateData> {
        return when (val response =
            apiServiceEsignSecond.getEmailTemplate("Bearer $esignToken")) {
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

    override suspend fun createNewPartyId(params: CreateNewPartyParams): Either<Failure, CreateNewPartyData> {
        return when (val response = apiServiceEsignSecond.createNewPartyId(
            "Bearer ${preferenceManager.getEsignToken()}",
            params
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

    override suspend fun createFolder(
        data: String,
        path: ArrayList<String>,
    ): Either<Failure, CreateFolderData> {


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

        return when (val response = apiServiceEsignSecond.createFolder(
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

}