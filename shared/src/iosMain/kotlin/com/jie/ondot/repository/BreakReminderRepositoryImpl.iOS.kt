@file:OptIn(ExperimentalForeignApi::class)

package com.jie.ondot.repository

import cocoapods.FirebaseFirestoreInternal.FIRFirestore
import com.jie.ondot.model.BreakReminderSetting
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class BreakReminderRepositoryImpl : BaseRepository(), BreakReminderRepository {

    private val db by lazy { FIRFirestore.firestore() }

    override suspend fun setBreakReminderSetting(
        familyId: String,
        myUid: String,
        enabled: Boolean,
        startDate: Long,
        endDate: Long
    ): Result<Unit> = safeCallbackCall(
        callName = "setBreakReminderSetting",
        "familyId" to familyId,
        "myUid" to myUid,
        "enabled" to enabled
    ) { cont ->
        db.collectionWithPath("families")
            .documentWithPath(familyId)
            .collectionWithPath("breakReminderSettings")
            .documentWithPath(myUid)
            .setData(
                mapOf(
                    "enabled" to enabled,
                    "startDate" to startDate,
                    "endDate" to endDate
                ) as Map<Any?, *>
            ) { error ->
                if (error != null) {
                    if (cont.isActive) cont.resumeWithException(Exception(error.localizedDescription))
                } else {
                    if (cont.isActive) cont.resume(Unit)
                }
            }
    }

    override fun observeBreakReminderSetting(familyId: String, myUid: String): Flow<BreakReminderSetting?> = callbackFlow {
        val listener = db.collectionWithPath("families")
            .documentWithPath(familyId)
            .collectionWithPath("breakReminderSettings")
            .documentWithPath(myUid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(Exception(error.localizedDescription))
                    return@addSnapshotListener
                }

                val data = snapshot?.data() as? Map<String, Any?>
                if (data == null) {
                    trySend(null)
                    return@addSnapshotListener
                }

                val setting = BreakReminderSetting(
                    enabled = data["enabled"] as? Boolean ?: false,
                    startDate = data["startDate"] as? Long ?: 0L,
                    endDate = data["endDate"] as? Long ?: 0L
                )
                trySend(setting)
            }

        awaitClose { listener.remove() }
    }
}
