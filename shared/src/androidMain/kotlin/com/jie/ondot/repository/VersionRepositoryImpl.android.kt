package com.jie.ondot.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.jie.ondot.model.AppVersionConfig
import kotlinx.coroutines.tasks.await

class VersionRepositoryImpl : BaseRepository(), VersionRepository {
    private val db = FirebaseFirestore.getInstance()

    override suspend fun getAppVersionConfig(platform: String): Result<AppVersionConfig> = safeSuspendCall(
        callName = "getAppVersionConfig",
        "platform" to platform
    ) {
        val snapshot = db.collection("versions")
            .document(platform.lowercase())
            .get()
            .await()

        if (snapshot.exists()) {
            AppVersionConfig(
                latestVersion = snapshot.getString("latestVersion") ?: "",
                minVersion = snapshot.getString("minVersion") ?: "",
                storeUrl = snapshot.getString("storeUrl") ?: ""
            )
        } else {
            throw Exception("Version config not found for $platform")
        }
    }
}
