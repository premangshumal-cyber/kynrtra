package `in`.kynetra.app.data.repository

import `in`.kynetra.app.data.remote.api.KynetraApi
import `in`.kynetra.app.data.remote.dto.UpdateManifest
import `in`.kynetra.app.domain.model.UpdateInfo
import `in`.kynetra.app.domain.model.Result
import `in`.kynetra.app.domain.usecase.CheckForUpdates

class UpdateRepositoryImpl(
    private val api: KynetraApi
) : CheckForUpdates {

    override fun invoke(manual: Boolean = false): Result<UpdateInfo?> {
        return try {
            val manifest = api.getUpdateManifest().first()
            Result.Success(toDomain(manifest))
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    private fun toDomain(manifest: UpdateManifest): UpdateInfo =
        UpdateInfo(
            latestVersionCode = manifest.latestVersionCode,
            latestVersionName = manifest.latestVersionName,
            minSupportedVersionCode = manifest.minSupportedVersionCode,
            apkUrl = manifest.apkUrl,
            sha256 = manifest.sha256,
            releaseNotes = manifest.releaseNotes,
            forceUpdate = manifest.forceUpdate ?: false
        )
}
