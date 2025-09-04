package xyz.core.documents.data

import xyz.core.createdocuments.domain.*
import xyz.core.documents.domain.DocumentsDetailsData
import xyz.core.documents.domain.GetAllDocumentsData
import xyz.core.documents.domain.GetDocumentsDraftData
import xyz.core.domain.Either
import xyz.core.domain.Failure
import xyz.core.templates.domain.MyTemplateData

class GetDocumentsRepository(private val dataSource: GetDocumentsDataSource) {


    suspend fun getAllDocuments(
        startIndex: Int,
        esignToken: String,
    ): Either<Failure, GetAllDocumentsData> =
        dataSource.getAllDocuments(startIndex, esignToken)

    suspend fun getAllWaitingDocuments(
        startIndex: Int,
        esignToken: String,
    ): Either<Failure, GetAllDocumentsData> =
        dataSource.getAllWaitingDocuments(startIndex, esignToken)

    suspend fun getAllSentDocuments(
        startIndex: Int,
        esignToken: String,
    ): Either<Failure, GetAllDocumentsData> =
        dataSource.getAllSentDocuments(startIndex, esignToken)


  suspend fun getAllDraftDocuments(
        startIndex: Int,
        esignToken: String,
    ): Either<Failure, GetAllDocumentsData> =
        dataSource.getAllDraftDocuments(startIndex, esignToken)

    suspend fun getAllExecutedDocuments(
        startIndex: Int,
        esignToken: String,
    ): Either<Failure, GetAllDocumentsData> =
        dataSource.getAllExecutedDocuments(startIndex, esignToken)

    suspend fun getAllDocumentsDetails(
        folderids: String,
        esignToken: String,
    ): Either<Failure, DocumentsDetailsData> =
        dataSource.getAllDocumentsDetails(folderids, esignToken)

    suspend fun getAllWaitingDocumentsDetails(
        folderids: String,
        esignToken: String,
    ): Either<Failure, DocumentsDetailsData> =
        dataSource.getAllWaitingDocumentsDetails(folderids, esignToken)

    suspend fun getAllSendDocumentsDetails(
        folderids: String,
        esignToken: String,
    ): Either<Failure, DocumentsDetailsData> =
        dataSource.getAllSendDocumentsDetails(folderids, esignToken)


 suspend fun getAllDraftDocumentsDetails(
        folderids: String,
        esignToken: String,
    ): Either<Failure, DocumentsDetailsData> =
        dataSource.getAllDraftDocumentsDetails(folderids, esignToken)



 suspend fun getAllExecutedDocumentsDetails(
        folderids: String,
        esignToken: String,
    ): Either<Failure, DocumentsDetailsData> =
        dataSource.getAllExecutedDocumentsDetails(folderids, esignToken)


 suspend fun downloadDocumentPdf(
        folderId: Int,
        esignToken: String,
    ): Either<Failure, MyTemplateData> =
        dataSource.downloadDocumentPdf(folderId, esignToken)


 suspend fun getDraftDocumentDetails(
     folderId: Int,
        esignToken: String,
    ): Either<Failure, GetDocumentsDraftData> =
        dataSource.getDraftDocumentDetails(folderId, esignToken)


}