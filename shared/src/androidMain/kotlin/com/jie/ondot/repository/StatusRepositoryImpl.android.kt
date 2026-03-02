package com.jie.ondot.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.messaging.FirebaseMessaging
import com.jie.ondot.model.Emoji
import com.jie.ondot.model.Status
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class StatusRepositoryImpl(
    private val authRepository: AuthRepository,
) : StatusRepository {

    private val db = FirebaseFirestore.getInstance()

    override suspend fun sendStatus(emoji: Emoji): Result<Unit> {
        val uid = authRepository.getCurrentUid()
            ?: return Result.failure(Exception("로그인 필요"))

        return try {
            val sentAt = System.currentTimeMillis()
            val statusData = mapOf(
                "uid" to uid,
                "emoji" to emoji.emoji,
                "emojiLabel" to emoji.label,
                "sentAt" to sentAt,
                "seenAt" to null
            )
            val batch = db.batch()

            // latest 덮어쓰기
            val latestRef = db
                .collection("users")
                .document(uid)
                .collection("status")
                .document("latest")

            batch.set(latestRef, statusData)

            // history 누적
            val historyRef = db
                .collection("users")
                .document(uid)
                .collection("statusHistory")
                .document()

            batch.set(
                historyRef, mapOf(
                    "emoji" to emoji.emoji,
                    "emojiLabel" to emoji.label,
                    "sentAt" to sentAt
                )
            )

            batch.commit().await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observePartnerStatus(partnerUid: String): Flow<Status?> =
        callbackFlow {
            val listener: ListenerRegistration = db
                .collection("users")
                .document(partnerUid)
                .collection("status")
                .document("latest")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(null)
                        return@addSnapshotListener
                    }
                    val status = snapshot?.let {
                        Status(
                            uid = it.getString("uid") ?: "",
                            emoji = it.getString("emoji") ?: "alive",
                            emojiLabel = it.getString("emojiLabel"),
                            sentAt = it.getLong("sentAt") ?: 0L,
                            seenAt = it.getLong("seenAt")
                        )
                    }
                    trySend(status)
                }
            awaitClose { listener.remove() }
        }

    override fun observeMyHistory(): Flow<List<Status>> = callbackFlow {
        val uid = authRepository.getCurrentUid()
        if (uid == null) {
            trySend(emptyList()); close(); return@callbackFlow
        }

        val listener = db.collection("users").document(uid)
            .collection("statusHistory")
            .orderBy("sentAt", Query.Direction.DESCENDING)
            .limit(30)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList()); return@addSnapshotListener
                }
                val list = snapshot?.documents?.map {
                    Status(
                        uid = uid,
                        emoji = it.getString("emoji"),
                        emojiLabel = it.getString("emojiLabel"),
                        sentAt = it.getLong("sentAt")
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    // 특정 멤버 히스토리 구독
    override fun observeMemberHistory(uid: String): Flow<List<Status>> = callbackFlow {
        val listener = db.collection("users").document(uid)
            .collection("statusHistory")
            .orderBy("sentAt", Query.Direction.DESCENDING)
            .limit(30)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList()); return@addSnapshotListener
                }
                val list = snapshot?.documents?.map {
                    Status(
                        uid = uid,
                        emoji = it.getString("emoji"),
                        emojiLabel = it.getString("emojiLabel"),
                        sentAt = it.getLong("sentAt")
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun saveFcmToken(token: String): Result<Unit> {
        val uid = authRepository.getCurrentUid()
            ?: return Result.failure(Exception("로그인 필요"))

        return try {
            db.collection("users")
                .document(uid)
                .update("fcmToken", token)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            // 문서 없으면 set으로 fallback
            try {
                db.collection("users")
                    .document(uid)
                    .set(mapOf("fcmToken" to token))
                    .await()
                Result.success(Unit)
            } catch (e2: Exception) {
                Result.failure(e2)
            }
        }
    }

    override suspend fun getFcmToken(): String? {
        return try {
            FirebaseMessaging.getInstance().token.await()
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getEmojiList(): Result<List<Emoji>> {
        return try {
            val snapshot = db.collection("emoji").document("default").get().await()
            val list = snapshot.get("emojiList") as? List<Map<String, String>> ?: emptyList()
            val emojis = list.map {
                Emoji(
                    emoji = it["emoji"] ?: "",
                    label = it["label"] ?: ""
                )
            }
            Result.success(emojis)
        } catch (e: Exception) {
            Result.success(emptyList())
        }
    }
}
