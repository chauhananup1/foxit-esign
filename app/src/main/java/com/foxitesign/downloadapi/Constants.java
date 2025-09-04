package com.foxitesign.downloadapi;


public class Constants {


    //    static final String BASE_URL = "https://na1.foxitqa.esigngenieinfo.com/api/";
    static final String BASE_URL = "https://na1.foxitesign.foxit.com/api/";

    static class Partials {

        static final String getImage = "templates/getpageimage";
        static final String getdocument = "folders/document/download";
        static final String deleteFolder = "folders/delete";
        static final String templatescreateFolder = "templates/createFolder";
    }

    static class Keys {
        static final String access_token = "access_token";
        static final String Authorization = "Authorization";
        static final String templateId = "templateId";
        static final String folderId = "folderId";
        static final String pageNumber = "pageNumber";
        static final String docNumber = "docNumber";
        static final String isMobileApp = "isMobileApp";
    }
}
