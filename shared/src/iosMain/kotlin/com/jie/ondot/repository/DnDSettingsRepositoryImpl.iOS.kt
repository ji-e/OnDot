@file:OptIn(ExperimentalForeignApi::class)

package com.jie.ondot.repository

import cocoapods.FirebaseFirestoreInternal.FIRFirestore
import com.jie.ondot.model.DnDNotificationSetting
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class DnDSettingsRepositoryImpl : BaseRepository(), DnDSettingsRepository {

    private val db by lazy { FIRFirestore.firestore() }

    override suspend fun setDnDSetting(
        familyId: String,
        myUid: String,
        enabled: Boolean,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        days: List<Int>
    ): Result<Unit> = safeCallbackCall(
        callName = "setDnDSetting",
        "familyId" to familyId,
        "myUid" to myUid,
        "enabled" to enabled
    ) { cont ->
        db.collectionWithPath("families")
            .documentWithPath(familyId)
            .collectionWithPath("dndSettings")
            .documentWithPath(myUid)
            .setData(
                mapOf(
                    "uid" to myUid,
                    "enabled" to enabled,
                    "startHour" to startHour.toLong(),
                    "startMinute" to startMinute.toLong(),
                    "endHour" to endHour.toLong(),
                    "endMinute" to endMinute.toLong(),
                    "days" to days.map { it.toLong() }
                ) as Map<Any?, *>
            ) { error ->
                if (error != null) {
                    if (cont.isActive) cont.resumeWithException(Exception(error.localizedDescription))
                } else {
                    if (cont.isActive) cont.resume(Unit)
                }
            }
    }

    override fun observeDnDSetting(familyId: String, myUid: String): Flow<DnDNotificationSetting?> = callbackFlow {
        val listener = db.collectionWithPath("families")
            .documentWithPath(familyId)
            .collectionWithPath("dndSettings")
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

                val setting = DnDNotificationSetting(
                    enabled = data["enabled"] as? Boolean ?: false,
                    startHour = (data["startHour"] as? Long)?.toInt() ?: 22,
                    startMinute = (data["startMinute"] as? Long)?.toInt() ?: 0,
                    endHour = (data["endHour"] as? Long)?.toInt() ?: 7,
                    endMinute = (data["endMinute"] as? Long)?.toInt() ?: 0,
                    days = (data["days"] as? List<Long>)?.map { it.toInt() } ?: listOf(1, 2, 3, 4, 5, 6, 7)
                )
                trySend(setting)
            }

        awaitClose { listener.remove() }
    }
}
