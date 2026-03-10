package com.jie.ondot.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.jie.ondot.model.SafetySetting
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class SafetySettingsRepositoryImpl : BaseRepository(), SafetySettingsRepository {

    private val db = FirebaseFirestore.getInstance()

    override suspend fun setSafetySetting(
        familyId: String,
        myUid: String,
        targetUid: String,
        enabled: Boolean,
        thresholdHours: Int,
    ): Result<Unit> = safeSuspendCall(
        callName = "setSafetySetting",
        "familyId" to familyId,
        "myUid" to myUid,
        "targetUid" to targetUid,
        "enabled" to enabled,
        "thresholdHours" to thresholdHours
    ) {
        // 내 설정만 저장 — 다른 사람 설정에 영향 없음
        db.collection("families")
            .document(familyId)
            .collection("safetySettings")
            .document("${myUid}_${targetUid}")  // 설정자_대상 복합키
            .set(
                mapOf(
                    "observerUid" to myUid,
                    "targetUid" to targetUid,
                    "enabled" to enabled,
                    "thresholdHours" to thresholdHours
                )
            )
            .await()
        Unit
    }

    override fun observeMySafetySettings(
        familyId: String,
        myUid: String,
    ): Flow<Map<String, SafetySetting>> = callbackFlow {
        val listener = db.collection("families")
            .document(familyId)
            .collection("safetySettings")
            .whereEqualTo("observerUid", myUid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyMap())
                    return@addSnapshotListener
                }

                val map = snapshot?.documents?.associate { doc ->
                    val targetUid = doc.getString("targetUid") ?: ""
                    targetUid to SafetySetting(
                        targetUid = targetUid,
                        enabled = doc.getBoolean("enabled") ?: false,
                        thresholdHours = doc.getLong("thresholdHours")?.toInt() ?: 12
                    )
                } ?: emptyMap()
                trySend(map)
            }
        awaitClose { listener.remove() }
    }
}
