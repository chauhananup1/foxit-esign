package xyz.network.dataSources

import xyz.core.auth.domain.AuthFailure
import xyz.core.documents.data.GetDocumentsDataSource
import xyz.core.documents.domain.DocumentsDetailsData
import xyz.core.documents.domain.GetAllDocumentsData
import xyz.core.documents.domain.GetDocumentsDraftData
import xyz.core.domain.Either
import xyz.core.domain.Failure
import xyz.core.templates.domain.MyTemplateData
import xyz.network.adapter.NetworkResponse
import xyz.network.retrofit.ApiServiceEsignSecond

class ServerDocumentsDataSource(
    private val apiServiceEsignSecond: ApiServiceEsignSecond,
) : GetDocumentsDataSource {


    override suspend fun getAllDocuments(
        startIndex: Int,
        esignToken: String,
    ): Either<Failure, GetAllDocumentsData> {
        return when (val response =
            apiServiceEsignSecond.getAllDocuments(0, esignToken)) {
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


    override suspend fun getAllDocumentsDetails(
        folderids: String,
        esignToken: String,
    ): Either<Failure, DocumentsDetailsData> {
        return when (val response =
            apiServiceEsignSecond.getAllDocumentsDetails(folderids, esignToken)) {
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

    override suspend fun getAllWaitingDocuments(
        startIndex: Int,
        esignToken: String,
    ): Either<Failure, GetAllDocumentsData> {
        return when (val response =
            apiServiceEsignSecond.getAllWaitingDocuments(0, esignToken)) {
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

    override suspend fun getAllSentDocuments(
        startIndex: Int,
        esignToken: String,
    ): Either<Failure, GetAllDocumentsData> {
        return when (val response =
            apiServiceEsignSecond.getAllSentDocuments(0, esignToken)) {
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


    override suspend fun getAllDraftDocuments(
        startIndex: Int,
        esignToken: String,
    ): Either<Failure, GetAllDocumentsData> {
        return when (val response =
            apiServiceEsignSecond.getAllDraftDocuments(0, esignToken)) {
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


    override suspend fun getAllExecutedDocuments(
        startIndex: Int,
        esignToken: String,
    ): Either<Failure, GetAllDocumentsData> {
        return when (val response =
            apiServiceEsignSecond.getAllExecutedDocuments(0, esignToken)) {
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


    override suspend fun getAllWaitingDocumentsDetails(
        folderids: String,
        esignToken: String,
    ): Either<Failure, DocumentsDetailsData> {
        return when (val response =
            apiServiceEsignSecond.getAllWaitingDocumentsDetails(folderids, esignToken)) {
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

    override suspend fun getAllSendDocumentsDetails(
        folderids: String,
        esignToken: String,
    ): Either<Failure, DocumentsDetailsData> {
        return when (val response =
            apiServiceEsignSecond.getAllSendDocumentsDetails(folderids, esignToken)) {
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

    override suspend fun getAllDraftDocumentsDetails(
        folderids: String,
        esignToken: String,
    ): Either<Failure, DocumentsDetailsData> {
        return when (val response =
            apiServiceEsignSecond.getAllDraftDocumentsDetails(folderids, esignToken)) {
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


    override suspend fun getAllExecutedDocumentsDetails(
        folderids: String,
        esignToken: String,
    ): Either<Failure, DocumentsDetailsData> {
        return when (val response =
            apiServiceEsignSecond.getAllExecutedDocumentsDetails(folderids, esignToken)) {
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

    override suspend fun downloadDocumentPdf(
        folderId: Int,
        esignToken: String,
    ): Either<Failure, MyTemplateData> {
        return when (val response =
            apiServiceEsignSecond.downloadDocumentPdf("", folderId, 1, true)) {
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


    override suspend fun getDraftDocumentDetails(
        folderId: Int,
        esignToken: String,
    ): Either<Failure, GetDocumentsDraftData> {
        return when (val response =
            apiServiceEsignSecond.myfolder("Bearer $esignToken", folderId, true, true)) {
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