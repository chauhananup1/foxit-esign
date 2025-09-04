package com.foxitesign.downloadapi;


import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.HeaderMap;
import retrofit2.http.POST;
import retrofit2.http.Query;


public interface DownloadImageApiInterface {


    @GET(Constants.Partials.getImage)
    Call<ResponseBody> getPageImage(
            @Query(Constants.Keys.access_token) String access_token,
            @Query(Constants.Keys.pageNumber) Integer pageNumber,
            @Query(Constants.Keys.templateId) Integer templateId
    );

    @GET(Constants.Partials.getdocument)
    Call<ResponseBody> downloadDocumentPdf(
            @Header(Constants.Keys.Authorization) String access_token,
            @Query(Constants.Keys.docNumber) Integer pageNumber,
            @Query(Constants.Keys.folderId) Integer templateId,
            @Query(Constants.Keys.isMobileApp) Boolean isMobile
    );

    @POST(Constants.Partials.templatescreateFolder)
    Call<SendTemplateResponseData> sendTemplate(
            @HeaderMap Map<String, String> headerMap,
            @Body SendTemplateParamsNew sendTemplateData
    );

    @POST(Constants.Partials.deleteFolder)
    Call<ResponseBody> deleteFolder(
            @HeaderMap Map<String, String> headerMap,
            @Body DeleteFolderParams deleteFolderParams
    );
}
