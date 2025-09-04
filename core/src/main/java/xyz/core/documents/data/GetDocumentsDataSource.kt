package xyz.core.documents.data

import xyz.core.documents.domain.DocumentsDetailsData
import xyz.core.documents.domain.GetAllDocumentsData
import xyz.core.documents.domain.GetDocumentsDraftData
import xyz.core.domain.Either
import xyz.core.domain.Failure
import xyz.core.templates.domain.MyTemplateData

interface GetDocumentsDataSource {

    suspend fun getAllDocuments(
        startIndex: Int,
        esignToken: String,
    ): Either<Failure, GetAllDocumentsData>

    suspend fun getAllWaitingDocuments(
        startIndex: Int,
        esignToken: String,
    ): Either<Failure, GetAllDocumentsData>

    suspend fun getAllSentDocuments(
        startIndex: Int,
        esignToken: String,
    ): Either<Failure, GetAllDocumentsData>

    suspend fun getAllDraftDocuments(
        startIndex: Int,
        esignToken: String,
    ): Either<Failure, GetAllDocumentsData>


    suspend fun getAllExecutedDocuments(
        startIndex: Int,
        esignToken: String,
    ): Either<Failure, GetAllDocumentsData>

    suspend fun getAllDocumentsDetails(
        folderids: String,
        esignToken: String,
    ): Either<Failure, DocumentsDetailsData>

    suspend fun getAllWaitingDocumentsDetails(
        folderids: String,
        esignToken: String,
    ): Either<Failure, DocumentsDetailsData>

    suspend fun getAllSendDocumentsDetails(
        folderids: String,
        esignToken: String,
    ): Either<Failure, DocumentsDetailsData>


    suspend fun getAllDraftDocumentsDetails(
        folderids: String,
        esignToken: String,
    ): Either<Failure, DocumentsDetailsData>


    suspend fun getAllExecutedDocumentsDetails(
        folderids: String,
        esignToken: String,
    ): Either<Failure, DocumentsDetailsData>


    suspend fun downloadDocumentPdf(
        folderId: Int,
        esignToken: String,
    ): Either<Failure, MyTemplateData>

    suspend fun getDraftDocumentDetails(
        folderId: Int,
        esignToken: String,
    ): Either<Failure, GetDocumentsDraftData>

}