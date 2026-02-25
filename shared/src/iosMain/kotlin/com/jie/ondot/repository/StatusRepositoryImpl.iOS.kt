package com.jie.ondot.repository

import cocoapods.FirebaseFirestoreInternal.FIRDocumentSnapshot
import cocoapods.FirebaseFirestoreInternal.FIRFirestore
import cocoapods.FirebaseMessaging.FIRMessaging
import com.jie.ondot.model.Emoji
import com.jie.ondot.model.Status
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import platform.Foundation.NSDate
import platform.Foundation.NSError
import platform.Foundation.NSNumber
import platform.Foundation.timeIntervalSince1970
import kotlin.coroutines.resume

@OptIn(ExperimentalForeignApi::class)
class StatusRepositoryImpl(
    private val authRepository: AuthRepository,
) : StatusRepository {

    private val db: FIRFirestore by lazy { FIRFirestore.firestore() }

    override suspend fun sendStatus(emoji: String): Result<Unit> {
        val uid = authRepository.getCurrentUid()
            ?: return Result.failure(Exception("로그인 필요"))

        return kotlinx.coroutines.suspendCancellableCoroutine { cont ->
            val data: Map<Any?, *> = mapOf(
                "uid" to uid,
                "emoji" to emoji,
                "sentAt" to (NSDate().timeIntervalSince1970 * 1000).toLong(),
                "seenAt" to null
            )
            db.collectionWithPath("users")
                .documentWithPath(uid)
                .collectionWithPath("status")
                .documentWithPath("latest")
                .setData(data) { error: NSError? ->
                    if (error != null) {
                        cont.resume(Result.failure(Exception(error.localizedDescription)))
                    } else {
                        cont.resume(Result.success(Unit))
                    }
                }
        }
    }

    override fun observePartnerStatus(partnerUid: String): Flow<Status?> =
        callbackFlow {
            val listener = db
                .collectionWithPath("users")
                .documentWithPath(partnerUid)
                .collectionWithPath("status")
                .documentWithPath("latest")
                .addSnapshotListener { snapshot: FIRDocumentSnapshot?, error: NSError? ->
                    if (error != null) {
                        trySend(null)
                        return@addSnapshotListener
                    }
                    val data = snapshot?.data() as? Map<Any?, *>
                    val status = data?.let {
                        Status(
                            uid = it["uid"] as? String ?: "",
                            emoji = it["emoji"] as? String ?: "alive",
                            sentAt = (it["sentAt"] as? NSNumber)?.longValue ?: 0L,
                            seenAt = (it["seenAt"] as? NSNumber)?.longValue
                        )
                    }
                    trySend(status)
                }
            awaitClose { listener.remove() }
        }

    override suspend fun saveFcmToken(token: String): Result<Unit> {
        val uid = authRepository.getCurrentUid()
            ?: return Result.failure(Exception("로그인 필요"))

        return kotlinx.coroutines.suspendCancellableCoroutine { cont ->
            val data: Map<Any?, *> = mapOf("fcmToken" to token)
            db.collectionWithPath("users")
                .documentWithPath(uid)
                .setData(data, merge = true) { error: NSError? ->
                    if (error != null) {
                        cont.resume(Result.failure(Exception(error.localizedDescription)))
                    } else {
                        cont.resume(Result.success(Unit))
                    }
                }
        }
    }

    override suspend fun getFcmToken(): String? {
        return FIRMessaging.messaging().FCMToken
    }

    override suspend fun getEmojiList(): Result<List<Emoji>> {
        return kotlinx.coroutines.suspendCancellableCoroutine { cont ->
            db.collectionWithPath("emoji")
                .documentWithPath("default")
                .getDocumentWithCompletion { snapshot, error ->
                    if (error != null || snapshot == null) {
                        cont.resume(Result.success(emptyList()))
                        return@getDocumentWithCompletion
                    }

                    val data = snapshot.data() as? Map<Any?, *>
                    val list = data?.get("emojiList") as? List<Map<Any?, *>> ?: emptyList()

                    val emojiList = list.map {
                        Emoji(
                            emoji = it["emoji"] as? String ?: "",
                            label = it["label"] as? String ?: ""
                        )
                    }
                    cont.resume(Result.success(emojiList))
                }
        }
    }
}
