package com.jie.ondot.repository

import cocoapods.FirebaseFirestoreInternal.FIRFirestore
import cocoapods.FirebaseFirestoreInternal.FIRQueryDocumentSnapshot
import cocoapods.FirebaseFirestoreInternal.FIRQuerySnapshot
import com.jie.ondot.model.Family
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import platform.Foundation.NSDate
import platform.Foundation.NSError
import platform.Foundation.NSUUID
import platform.Foundation.timeIntervalSince1970
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@OptIn(ExperimentalForeignApi::class)
class PairRepositoryImpl(
    private val authRepository: AuthRepository,
) : BaseRepository(), PairRepository {

    private val db by lazy { FIRFirestore.firestore() }

    override suspend fun createInviteCode(): Result<String> = safeCallbackCall(
        callName = "createInviteCode"
    ) { cont ->
        val uid = authRepository.getCurrentUid()
        if (uid == null) {
            cont.resumeWithException(Exception("로그인이 필요합니다."))
            return@safeCallbackCall
        }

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
                    cont.resumeWithException(Exception(error.localizedDescription))
                } else {
                    cont.resume(code)
                }
            }
    }

    override suspend fun acceptInvite(code: String): Result<Unit> = safeCallbackCall(
        callName = "acceptInvite",
        "code" to code
    ) { cont ->
        val myUid = authRepository.getCurrentUid()
        if (myUid == null) {
            cont.resumeWithException(Exception("로그인이 필요합니다."))
            return@safeCallbackCall
        }

        db.collectionWithPath("invites")
            .documentWithPath(code)
            .getDocumentWithCompletion { snapshot, error ->
                if (error != null || snapshot == null) {
                    cont.resumeWithException(Exception("유효하지 않은 코드입니다."))
                    return@getDocumentWithCompletion
                }

                val data = snapshot.data() ?: run {
                    cont.resumeWithException(Exception("유효하지 않은 코드입니다."))
                    return@getDocumentWithCompletion
                }

                val used = data["used"] as? Boolean ?: false
                if (used) {
                    cont.resumeWithException(Exception("이미 사용된 코드입니다."))
                    return@getDocumentWithCompletion
                }

                val expiresAt = data["expiresAt"] as? Long ?: 0L
                val now = NSDate().timeIntervalSince1970.toLong() * 1000
                if (now > expiresAt) {
                    cont.resumeWithException(Exception("만료된 코드입니다."))
                    return@getDocumentWithCompletion
                }

                val creatorUid = data["creatorUid"] as? String ?: ""
                if (creatorUid == myUid) {
                    cont.resumeWithException(Exception("본인 코드는 사용할 수 없습니다."))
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
                            cont.resumeWithException(Exception(err.localizedDescription))
                        } else {
                            // 초대 코드 사용 처리
                            db.collectionWithPath("invites")
                                .documentWithPath(code)
                                .updateData(mapOf("used" to true) as Map<Any?, *>) { _ ->
                                    cont.resume(Unit)
                                }
                        }
                    }
            }
    }

    override fun observeMyFamily(): Flow<Family?> = callbackFlow {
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
                val family = doc?.data()?.let {
                    Family(
                        familyId = it["pairId"] as? String ?: "",
                        name = it["name"] as? String ?: "",
                        members = it["members"] as? List<String> ?: emptyList(),
                        alertHours = (it["alertHours"] as? Long)?.toInt() ?: 24,
                        createdAt = it["createdAt"] as? Long ?: 0L
                    )
                }
                trySend(family)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun getPartnerName(partnerUid: String): Result<String> = safeCallbackCall(
        callName = "getPartnerName",
        "partnerUid" to partnerUid
    ) { cont ->
        db.collectionWithPath("users")
            .documentWithPath(partnerUid)
            .getDocumentWithCompletion { snapshot, error ->
                if (error != null) {
                    cont.resumeWithException(Exception(error.localizedDescription))
                } else {
                    val name = snapshot?.data()?.get("name") as? String ?: "가족"
                    cont.resume(name)
                }
            }
    }
}
