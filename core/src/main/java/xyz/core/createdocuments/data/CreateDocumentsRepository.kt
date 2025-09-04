package xyz.core.createdocuments.data

import xyz.core.createdocuments.domain.*
import xyz.core.documents.domain.GetAllDocumentsData
import xyz.core.domain.Either
import xyz.core.domain.Failure

class CreateDocumentsRepository(private val dataSource: CreateDocumentsDataSource) {

    suspend fun getAllPartyEmails(esignToken: String): Either<Failure, GetAllPartyEmailData> =
        dataSource.getAllPartyEmails(esignToken)

    suspend fun getAllRecipient(esignToken: String): Either<Failure, GetAllRecipientsData> =
        dataSource.getAllRecipient(esignToken)


    suspend fun getTokenInfo(esignToken: String): Either<Failure, GetTokenInfoData> =
        dataSource.getTokenInfo(esignToken)

    suspend fun getAllEmailsGroups(esignToken: String): Either<Failure, GetAllEmailGroupsData> =
        dataSource.getAllEmailsGroups(esignToken)

    suspend fun getEmailTemplate(esignToken: String): Either<Failure, GetEmailTemplateData> =
        dataSource.getEmailTemplate(esignToken)


    suspend fun createNewPartyId(params: CreateNewPartyParams): Either<Failure, CreateNewPartyData> =
        dataSource.createNewPartyId(params)

    suspend fun createFolder(
        data: String,
        path: ArrayList<String>,
    ): Either<Failure, CreateFolderData> {
        return dataSource.createFolder(data, path)
    }

}