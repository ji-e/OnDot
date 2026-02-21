package com.jie.ondot.repository

import cocoapods.FirebaseFirestoreInternal.FIRFirestore
import cocoapods.FirebaseFirestoreInternal.FIRQueryDocumentSnapshot
import cocoapods.FirebaseFirestoreInternal.FIRQuerySnapshot
import com.jie.ondot.model.Pair
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import platform.Foundation.NSDate
import platform.Foundation.NSError
import platform.Foundation.NSUUID
import platform.Foundation.timeIntervalSince1970
import kotlin.coroutines.resume

@OptIn(ExperimentalForeignApi::class)
class PairRepositoryImpl(
    private val authRepository: AuthRepository,
) : PairRepository {

    private val db by lazy { FIRFirestore.firestore() }

    override suspend fun createInviteCode(): Result<String> {
        val uid = authRepository.getCurrentUid()
            ?: return Result.failure(Exception("로그인 필요"))

        return kotlinx.coroutines.suspendCancellableCoroutine { cont ->
            val code = NSUUID().UUIDString()
                .replace("-", "")
                .take(6)
                .uppercase()

            val expiresAt = NSDate().timeIntervalSince1970.toLong() * 1000 + (48 * 60 * 60 * 1000)

            db.collectionWithPath("invites")
                .documentWithPath(code)
                .setData(
                    mapOf(
                        "creatorUid" to uid,
                        "expiresAt" to expiresAt,
                        "used" to false
                    ) as Map<Any?, *>
                ) { error ->
                    if (error != null) {
                        cont.resume(Result.failure(Exception(error.localizedDescription)))
                    } else {
                        cont.resume(Result.success(code))
                    }
                }
        }
    }

    override suspend fun acceptInvite(code: String): Result<Unit> {
        val myUid = authRepository.getCurrentUid()
            ?: return Result.failure(Exception("로그인 필요"))

        return kotlinx.coroutines.suspendCancellableCoroutine { cont ->
            db.collectionWithPath("invites")
                .documentWithPath(code)
                .getDocumentWithCompletion { snapshot, error ->
                    if (error != null || snapshot == null) {
                        cont.resume(Result.failure(Exception("유효하지 않은 코드예요")))
                        return@getDocumentWithCompletion
                    }

                    val data = snapshot.data() ?: run {
                        cont.resume(Result.failure(Exception("유효하지 않은 코드예요")))
                        return@getDocumentWithCompletion
                    }

                    val used = data["used"] as? Boolean ?: false
                    if (used) {
                        cont.resume(Result.failure(Exception("이미 사용된 코드예요")))
                        return@getDocumentWithCompletion
                    }

                    val expiresAt = data["expiresAt"] as? Long ?: 0L
                    val now = NSDate().timeIntervalSince1970.toLong() * 1000
                    if (now > expiresAt) {
                        cont.resume(Result.failure(Exception("만료된 코드예요")))
                        return@getDocumentWithCompletion
                    }

                    val creatorUid = data["creatorUid"] as? String ?: ""
                    if (creatorUid == myUid) {
                        cont.resume(Result.failure(Exception("본인 코드는 사용할 수 없어요")))
                        return@getDocumentWithCompletion
                    }

                    val pairId = NSUUID().UUIDString()
                    db.collectionWithPath("pairs")
                        .documentWithPath(pairId)
                        .setData(
                            mapOf(
                                "pairId" to pairId,
                                "members" to listOf(creatorUid, myUid),
                                "alertHours" to 24,
                                "createdAt" to now
                            ) as Map<Any?, *>
                        ) { err ->
                            if (err != null) {
                                cont.resume(Result.failure(Exception(err.localizedDescription)))
                            } else {
                                // 초대 코드 사용 처리
                                db.collectionWithPath("invites")
                                    .documentWithPath(code)
                                    .updateData(mapOf("used" to true) as Map<Any?, *>) { _ ->
                                        cont.resume(Result.success(Unit))
                                    }
                            }
                        }
                }
        }
    }

    override fun observeMyPair(): Flow<Pair?> = callbackFlow {
        val uid = authRepository.getCurrentUid()
        if (uid == null) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val listener = db.collectionWithPath("pairs")
            .queryWhereField("members", arrayContains = uid)
            .addSnapshotListener { snapshot: FIRQuerySnapshot?, error: NSError? ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                val doc = snapshot?.documents?.firstOrNull() as? FIRQueryDocumentSnapshot
                val pair = doc?.data()?.let {
                    Pair(
                        pairId = it["pairId"] as? String ?: "",
                        members = it["members"] as? List<String> ?: emptyList(),
                        alertHours = (it["alertHours"] as? Long)?.toInt() ?: 24,
                        createdAt = it["createdAt"] as? Long ?: 0L
                    )
                }
                trySend(pair)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun getPartnerName(partnerUid: String): Result<String> =
        kotlinx.coroutines.suspendCancellableCoroutine { cont ->
            db.collectionWithPath("users")
                .documentWithPath(partnerUid)
                .getDocumentWithCompletion { snapshot, error ->
                    if (error != null) {
                        cont.resume(Result.failure(Exception(error.localizedDescription)))
                    } else {
                        val name = snapshot?.data()?.get("name") as? String ?: "가족"
                        cont.resume(Result.success(name))
                    }
                }
        }
}