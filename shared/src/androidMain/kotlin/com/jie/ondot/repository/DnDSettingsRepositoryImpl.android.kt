package com.jie.ondot.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import com.jie.ondot.model.DnDNotificationSetting
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class DnDSettingsRepositoryImpl : BaseRepository(), DnDSettingsRepository {

    private val db = FirebaseFirestore.getInstance()

    override suspend fun setDnDSetting(
        familyId: String,
        myUid: String,
        enabled: Boolean,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        days: List<Int>
    ): Result<Unit> = safeSuspendCall(
        callName = "setDnDSetting",
        "familyId" to familyId,
        "myUid" to myUid,
        "enabled" to enabled
    ) {
        db.collection("families")
            .document(familyId)
            .collection("dndSettings")
            .document(myUid)
            .set(
                mapOf(
                    "enabled" to enabled,
                    "startHour" to startHour,
                    "startMinute" to startMinute,
                    "endHour" to endHour,
                    "endMinute" to endMinute,
                    "days" to days
                )
            )
            .await()
        Unit
    }

    override fun observeDnDSetting(familyId: String, myUid: String): Flow<DnDNotificationSetting?> {
        return db.collection("families")
            .document(familyId)
            .collection("dndSettings")
            .document(myUid)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(DnDNotificationSetting::class.java)
                } else {
                    null
                }
            }
    }
}
