package com.jie.ondot.usecase

import com.jie.ondot.getPlatform
import com.jie.ondot.repository.VersionRepository

class CheckVersionUseCase(
    private val versionRepository: VersionRepository
) {
    sealed class VersionResult {
        data object UpToDate : VersionResult()
        data class UpdateAvailable(val storeUrl: String, val isForce: Boolean) : VersionResult()
    }

    suspend operator fun invoke(): VersionResult {
        val platform = getPlatform()
        val platformName = if (platform.name.contains("Android", ignoreCase = true)) "android" else "ios"
        val currentVersion = platform.appVersion

        return versionRepository.getAppVersionConfig(platformName).fold(
            onSuccess = { config ->
                if (isUpdateRequired(currentVersion, config.minVersion)) {
                    VersionResult.UpdateAvailable(config.storeUrl, isForce = true)
                } else if (isUpdateRequired(currentVersion, config.latestVersion)) {
                    VersionResult.UpdateAvailable(config.storeUrl, isForce = false)
                } else {
                    VersionResult.UpToDate
                }
            },
            onFailure = {
                VersionResult.UpToDate
            }
        )
    }

    private fun isUpdateRequired(current: String, target: String): Boolean {
        if (target.isEmpty()) return false
        val currentParts = current.split(".").mapNotNull { it.toIntOrNull() }
        val targetParts = target.split(".").mapNotNull { it.toIntOrNull() }

        val length = maxOf(currentParts.size, targetParts.size)
        for (i in 0 until length) {
            val curr = currentParts.getOrNull(i) ?: 0
            val targ = targetParts.getOrNull(i) ?: 0
            if (targ > curr) return true
            if (targ < curr) return false
        }
        return false
    }
}
