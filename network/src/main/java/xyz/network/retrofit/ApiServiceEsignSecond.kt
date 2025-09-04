package xyz.network.retrofit

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.*
import xyz.core.auth.domain.EsignAccessTokenData
import xyz.core.auth.domain.GetUserByFingerprintData
import xyz.core.auth.domain.RegisterFingerprintUserParams
import xyz.core.createdocuments.domain.*
import xyz.core.documents.domain.DocumentsDetailsData
import xyz.core.documents.domain.GetAllDocumentsData
import xyz.core.documents.domain.GetDocumentsDraftData
import xyz.core.home.domain.HomeData
import xyz.core.templates.domain.*
import xyz.network.adapter.NetworkResponse
import xyz.network.modals.ErrorModel
import java.util.*

interface ApiServiceEsignSecond {

    //
//    @Headers(
//        "Authorization: Bearer 4a6d1de5de45484fa8afc181b286f72f",
//        "Content-Type: application/json"
//    )


    @GET("folders/list/count/all")
    suspend fun getAllDocuments(
        @Query("startindex") startindex: Int,
        @Query("access_token") esignToken: String,
    ): NetworkResponse<GetAllDocumentsData, ErrorModel>


    @GET("folders/list/count/waitingformysignature")
    suspend fun getAllWaitingDocuments(
        @Query("startindex") startindex: Int,
        @Query("access_token") esignToken: String,
    ): NetworkResponse<GetAllDocumentsData, ErrorModel>


    @GET("folders/list/count/waitingforothersignature")
    suspend fun getAllSentDocuments(
        @Query("startindex") startindex: Int,
        @Query("access_token") esignToken: String,
    ): NetworkResponse<GetAllDocumentsData, ErrorModel>


    @GET("folders/list/count/draft")
    suspend fun getAllDraftDocuments(
        @Query("startindex") startindex: Int,
        @Query("access_token") esignToken: String,
    ): NetworkResponse<GetAllDocumentsData, ErrorModel>


    @GET("folders/list/count/executed")
    suspend fun getAllExecutedDocuments(
        @Query("startindex") startindex: Int,
        @Query("access_token") esignToken: String,
    ): NetworkResponse<GetAllDocumentsData, ErrorModel>


    @GET("folders/list/all")
    suspend fun getAllDocumentsDetails(
        @Query("folderids") startindex: String,
        @Query("access_token") esignToken: String,
    ): NetworkResponse<DocumentsDetailsData, ErrorModel>


    @GET("folders/list/waitingformysignature")
    suspend fun getAllWaitingDocumentsDetails(
        @Query("folderids") startindex: String,
        @Query("access_token") esignToken: String,
    ): NetworkResponse<DocumentsDetailsData, ErrorModel>


    @GET("folders/list/waitingforothersignature")
    suspend fun getAllSendDocumentsDetails(
        @Query("folderids") startindex: String,
        @Query("access_token") esignToken: String,
    ): NetworkResponse<DocumentsDetailsData, ErrorModel>


    @GET("folders/list/draft")
    suspend fun getAllDraftDocumentsDetails(
        @Query("folderids") startindex: String,
        @Query("access_token") esignToken: String,
    ): NetworkResponse<DocumentsDetailsData, ErrorModel>


    @GET("folders/list/executed")
    suspend fun getAllExecutedDocumentsDetails(
        @Query("folderids") startindex: String,
        @Query("access_token") esignToken: String,
    ): NetworkResponse<DocumentsDetailsData, ErrorModel>


    @GET("folders/list/count/waitingformysignature/?startindex=0")
    suspend fun getWaitingForMySignature(
        @Header("Content-Type") type: String,
        @Header("Authorization") esignToken: String,
    ): NetworkResponse<HomeData, ErrorModel>


    @GET("folders/list/count/waitingforothersignature/?startindex=0")
    suspend fun getWaitingForOtherSignature(
        @Header("Content-Type") type: String,
        @Header("Authorization") esignToken: String,
    ): NetworkResponse<HomeData, ErrorModel>

    @GET("folders/list/count/draft/?startindex=0")
    suspend fun getDraft(
        @Header("Content-Type") type: String,
        @Header("Authorization") esignToken: String,
    ): NetworkResponse<HomeData, ErrorModel>

    @GET("folders/list/count/executed/?startindex=0")
    suspend fun getExecuted(
        @Header("Content-Type") type: String,
        @Header("Authorization") esignToken: String,
    ): NetworkResponse<HomeData, ErrorModel>

    @GET("users/list?isMobileApp=true")
    suspend fun getAllPartyEmails(
        @Header("Authorization") esignToken: String,
    ): NetworkResponse<GetAllPartyEmailData, ErrorModel>

    @GET("users/getallrecepients")
    suspend fun getAllRecipient(
        @Query("access_token") esignToken: String,
    ): NetworkResponse<GetAllRecipientsData, ErrorModel>

    @GET("token/tokeninfo")
    suspend fun getTokenInfo(
        @Query("access_token") esignToken: String,
    ): NetworkResponse<GetTokenInfoData, ErrorModel>


    @POST("parties/getEmailGroups")
    suspend fun getAllEmailsGroups(
        @Header("Content-Type") type: String,
        @Header("Authorization") esignToken: String,
    ): NetworkResponse<GetAllEmailGroupsData, ErrorModel>

    @GET("templates/getEmailTemplate")
    suspend fun getEmailTemplate(
        @Header("Authorization") esignToken: String,
    ): NetworkResponse<GetEmailTemplateData, ErrorModel>


    @POST("folders/createNewParty")
    suspend fun createNewPartyId(
        @Header("Authorization") params1: String,
        @Body params: CreateNewPartyParams,
    ): NetworkResponse<CreateNewPartyData, ErrorModel>

    @Multipart
    @POST("folders/createfolder")
    suspend fun createFolder(
        @Header("Authorization") esignToken: String,
        @Part("data") data: RequestBody,
        @Part file: List<MultipartBody.Part>,

        ): NetworkResponse<CreateFolderData, ErrorModel>

    @Multipart
    @POST("templates/createtemplate")
    suspend fun createTemplate(
        @Header("Authorization") esignToken: String,
        @Part("data") data: RequestBody,
        @Part file: List<MultipartBody.Part>,

        ): NetworkResponse<CreateTemplateData, ErrorModel>

    @GET("templates/list")
    suspend fun getTemplatesList(
        @Query("access_token") esignToken: String,
    ): NetworkResponse<TemplatesListData, ErrorModel>

    @GET("templates/mytemplate")
    suspend fun getMyTemplate(
        @Query("access_token") esignToken: String,
        @Query("templateId") templateId: Int,

        ): NetworkResponse<MyTemplateData, ErrorModel>

    @GET("templates/getpageimage")
    suspend fun getPageImage(
        @Query("access_token") esignToken: String,
        @Query("templateId") templateId: Int,
        @Query("pageNumber") pageNumber: Int,

        ): NetworkResponse<MyTemplateData, ErrorModel>

    @GET("folders/document/download?")
    suspend fun downloadDocumentPdf(
        @Header("Authorization") esignToken: String,
        @Query("folderId") folderId: Int,
        @Query("docNumber") pageNumber: Int,
        @Query("isMobileApp") isMobileApp: Boolean,

        ): NetworkResponse<MyTemplateData, ErrorModel>


    @POST("templates/validateSignField")
    suspend fun validateSignField(
        @Header("Content-Type") type: String,
        @Header("Authorization") esignToken: String,
        @Body params: ValidateSignFieldParams,
    ): NetworkResponse<ValidateSignFieldData, ErrorModel>

    @POST("templates/validateSignField")
    suspend fun sendTemplate(
        @Header("Content-Type") type: String,
        @Header("Authorization") esignToken: String,
        @Body params: SendTemplateParams,
    ): NetworkResponse<ValidateSignFieldData, ErrorModel>


    @GET("folders/myfolder")
    suspend fun myfolder(
        @Header("Authorization") esignToken: String,
        @Query("folderId") startindex: Int,
        @Query("allowSourceFields") allowSourceFields: Boolean,
        @Query("isMobileApp") isMobileApp: Boolean,
    ): NetworkResponse<GetDocumentsDraftData, ErrorModel>
}