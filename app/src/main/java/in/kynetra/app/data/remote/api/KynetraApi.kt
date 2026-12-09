package `in`.kynetra.app.data.remote.api

import `in`.kynetra.app.data.remote.dto.NoticeResponse
import `in`.kynetra.app.data.remote.dto.UpdateManifest
import retrofit2.http.GET
import retrofit2.http.Query
import kotlinx.coroutines.flow.Flow

interface KynetraApi {
    @GET("/api/public-notices")
    fun getNotices(
        @Query("kind") kind: String?,
        @Query("q") query: String?,
        @Query("region") region: String?,
        @Query("subject") subject: String?,
        @Query("page") page: Int?,
        @Query("archive") archive: Int?
    ): Flow<NoticeResponse>

    @GET("/api/public-notices")
    fun getNoticeById(
        @Query("id") id: String
    ): Flow<NoticeResponse>

    @GET("/api/public-notices")
    fun searchNotices(
        @Query("q") query: String,
        @Query("page") page: Int?
    ): Flow<NoticeResponse>

    @GET("/api/public-notices")
    fun getTerms(): Flow<NoticeResponse>

    @GET("/version.json")
    fun getUpdateManifest(): Flow<UpdateManifest>
}
