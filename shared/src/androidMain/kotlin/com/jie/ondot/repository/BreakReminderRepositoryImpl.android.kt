package com.jie.ondot.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import com.jie.ondot.model.BreakReminderSetting
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class BreakReminderRepositoryImpl : BaseRepository(), BreakReminderRepository {

    private val db = FirebaseFirestore.getInstance()

    override suspend fun setBreakReminderSetting(
        familyId: String,
        myUid: String,
        enabled: Boolean,
        startDate: Long,
        endDate: Long
    ): Result<Unit> = safeSuspendCall(
        callName = "setBreakReminderSetting",
        "familyId" to familyId,
        "myUid" to myUid,
        "enabled" to enabled
    ) {
        db.collection("families")
            .document(familyId)
            .collection("breakReminderSettings")
            .document(myUid)
            .set(
                mapOf(
                    "enabled" to enabled,
                    "startDate" to startDate,
                    "endDate" to endDate
                )
            )
            .await()
        Unit
    }

    override fun observeBreakReminderSetting(familyId: String, myUid: String): Flow<BreakReminderSetting?> {
        return db.collection("families")
            .document(familyId)
            .collection("breakReminderSettings")
            .document(myUid)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(BreakReminderSetting::class.java)
                } else {
                    null
                }
            }
    }
}
