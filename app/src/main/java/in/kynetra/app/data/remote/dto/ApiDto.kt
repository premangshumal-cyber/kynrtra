package `in`.kynetra.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NoticeResponse(
    @SerialName("version") val version: Int,
    @SerialName("items") val items: List<NoticeItem>?,
    @SerialName("item") val item: NoticeItem?,
    @SerialName("more") val more: Boolean?,
    @SerialName("terms") val terms: List<Term>?,
    @SerialName("regions") val regions: List<String>?
) {
    @Serializable
    data class NoticeItem(
        @SerialName("id") val id: String,
        @SerialName("title") val title: String,
        @SerialName("kind") val kind: String,
        @SerialName("status") val status: String,
        @SerialName("region") val region: String,
        @SerialName("closes") val closes: String?,
        @SerialName("description") val description: String,
        @SerialName("institution") val institution: String?,
        @SerialName("subject") val subject: String?,
        @SerialName("qualification") val qualification: String?,
        @SerialName("opens") val opens: String?,
        @SerialName("reference") val reference: String?,
        @SerialName("verified") val verified: String?,
        @SerialName("official_url") val officialUrl: String?,
        @SerialName("pdf_url") val pdfUrl: String?,
        @SerialName("application_url") val applicationUrl: String?,
        @SerialName("amendment_url") val amendmentUrl: String?,
        @SerialName("path") val path: String?,
        @SerialName("terms") val terms: List<Term>?
    )

    @Serializable
    data class Term(
        @SerialName("kind") val kind: String,
        @SerialName("name") val name: String
    )
}

@Serializable
data class UpdateManifest(
    @SerialName("latestVersionCode") val latestVersionCode: Int,
    @SerialName("latestVersionName") val latestVersionName: String,
    @SerialName("minSupportedVersionCode") val minSupportedVersionCode: Int,
    @SerialName("apkUrl") val apkUrl: String?,
    @SerialName("sha256") val sha256: String?,
    @SerialName("releaseNotes") val releaseNotes: String?,
    @SerialName("forceUpdate") val forceUpdate: Boolean?
)
