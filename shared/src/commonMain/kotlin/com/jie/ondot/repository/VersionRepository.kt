package com.jie.ondot.repository

import com.jie.ondot.model.AppVersionConfig

interface VersionRepository {
    suspend fun getAppVersionConfig(platform: String): Result<AppVersionConfig>
}
