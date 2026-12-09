package `in`.kynetra.app.domain.model

data class UpdateInfo(
    val latestVersionCode: Int,
    val latestVersionName: String,
    val minSupportedVersionCode: Int,
    val apkUrl: String?,
    val sha256: String?,
    val releaseNotes: String?,
    val forceUpdate: Boolean
)
