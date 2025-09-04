package xyz.core.createdocuments.data

import xyz.core.createdocuments.domain.*
import xyz.core.domain.Either
import xyz.core.domain.Failure

interface CreateDocumentsDataSource {

    suspend fun getAllPartyEmails(esignToken: String): Either<Failure, GetAllPartyEmailData>
    suspend fun getAllRecipient(esignToken: String): Either<Failure, GetAllRecipientsData>


    suspend fun getTokenInfo(esignToken: String): Either<Failure, GetTokenInfoData>
    suspend fun getAllEmailsGroups(esignToken: String): Either<Failure, GetAllEmailGroupsData>
    suspend fun getEmailTemplate(esignToken: String): Either<Failure, GetEmailTemplateData>
    suspend fun createNewPartyId(params: CreateNewPartyParams): Either<Failure, CreateNewPartyData>
    suspend fun createFolder(
        data: String,
        path: ArrayList<String>,
    ): Either<Failure, CreateFolderData>
}