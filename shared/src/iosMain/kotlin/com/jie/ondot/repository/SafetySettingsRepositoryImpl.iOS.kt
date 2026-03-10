@file:OptIn(ExperimentalForeignApi::class)

package com.jie.ondot.repository

import cocoapods.FirebaseFirestoreInternal.FIRFirestore
import cocoapods.FirebaseFirestoreInternal.FIRListenerRegistrationProtocol
import cocoapods.FirebaseFirestoreInternal.FIRQueryDocumentSnapshot
import com.jie.ondot.model.SafetySetting
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class SafetySettingsRepositoryImpl : BaseRepository(), SafetySettingsRepository {

    private val db by lazy { FIRFirestore.firestore() }

    override suspend fun setSafetySetting(
        familyId: String,
        myUid: String,
        targetUid: String,
        enabled: Boolean,
        thresholdHours: Int,
    ): Result<Unit> = safeCallbackCall(
        callName = "setSafetySetting",
        "familyId" to familyId,
        "myUid" to myUid,
        "targetUid" to targetUid,
        "enabled" to enabled,
        "thresholdHours" to thresholdHours
    ) { cont ->
        db.collectionWithPath("families")
            .documentWithPath(familyId)
            .collectionWithPath("safetySettings")
            .documentWithPath("${myUid}_${targetUid}")
            .setData(
                mapOf(
                    "observerUid" to myUid,
                    "targetUid" to targetUid,
                    "enabled" to enabled,
                    "thresholdHours" to thresholdHours.toLong()
                ) as Map<Any?, *>
            ) { error ->
                if (error != null) {
                    if (cont.isActive) cont.resumeWithException(Exception(error.localizedDescription))
                } else {
                    if (cont.isActive) cont.resume(Unit)
                }
            }
    }

    override fun observeMySafetySettings(
        familyId: String,
        myUid: String,
    ): Flow<Map<String, SafetySetting>> = callbackFlow {
        val listener = db.collectionWithPath("families")
            .documentWithPath(familyId)
            .collectionWithPath("safetySettings")
            .queryWhereField("observerUid", isEqualTo = myUid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyMap())
                    return@addSnapshotListener
                }
                val map = snapshot?.documents()?.mapNotNull { doc ->
                    val d = (doc as? FIRQueryDocumentSnapshot)?.data() ?: return@mapNotNull null
                    val targetUid = d["targetUid"] as? String ?: return@mapNotNull null
                    targetUid to SafetySetting(
                        targetUid = targetUid,
                        enabled = d["enabled"] as? Boolean ?: false,
                        thresholdHours = (d["thresholdHours"] as? Long)?.toInt() ?: 12
                    )
                }?.toMap() ?: emptyMap()
                trySend(map)
            }
        awaitClose { (listener as? FIRListenerRegistrationProtocol)?.remove() }
    }
}
