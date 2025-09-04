package xyz.network.retrofit

import retrofit2.http.*
import xyz.core.auth.domain.EsignAccessTokenData
import xyz.network.adapter.NetworkResponse
import xyz.network.modals.ErrorModel

interface ApiServiceEsign {

//dev RmqNI558BSteJRObUUs6xgpyzZng8TdWdeOP
    @FormUrlEncoded
    @Headers(
        "app_id: Dc8WAwbt0e1jMLdZuDj5DuqoLyy0nGNL3qsN",
        "Content-Type: application/x-www-form-urlencoded"
    )
    @POST("oauth2/access_token")
    suspend fun getEsignToken(
        @Field("foxit_access_token") foxit_access_token: String
    ): NetworkResponse<EsignAccessTokenData, ErrorModel>

}