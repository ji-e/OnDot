@file:OptIn(ExperimentalForeignApi::class)

package com.jie.ondot.repository

import cocoapods.FirebaseFirestoreInternal.FIRFirestore
import com.jie.ondot.model.AppVersionConfig
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class VersionRepositoryImpl : VersionRepository {

    private val db by lazy { FIRFirestore.firestore() }

    override suspend fun getAppVersionConfig(platform: String): Result<AppVersionConfig> =
        suspendCancellableCoroutine { cont ->
            // platform은 "ios"로 들어옵니다. Firestore 문서 ID가 "ios"인지 꼭 확인하세요.
            db.collectionWithPath("versions")
                .documentWithPath(platform.lowercase())
                .getDocumentWithCompletion { snapshot, error ->
                    if (error != null) {
                        cont.resume(Result.failure(Exception(error.localizedDescription)))
                    } else if (snapshot != null && snapshot.exists()) {
                        val data = snapshot.data() as? Map<Any?, *>
                        val config = AppVersionConfig(
                            latestVersion = data?.get("latestVersion") as? String ?: "",
                            minVersion = data?.get("minVersion") as? String ?: "",
                            storeUrl = data?.get("storeUrl") as? String ?: ""
                        )
                        cont.resume(Result.success(config))
                    } else {
                        cont.resume(Result.failure(Exception("Version config not found for $platform")))
                    }
                }
        }
}
