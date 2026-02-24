package com.jie.ondot.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.jie.ondot.model.Family
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class PairRepositoryImpl(
    private val authRepository: AuthRepository,
) : BaseRepository(), PairRepository {

    private val db = FirebaseFirestore.getInstance()

    override suspend fun createInviteCode(): Result<String> = safeSuspendCall(
        callName = "createInviteCode"
    ) {
        val uid = authRepository.getCurrentUid()
            ?: throw Exception("로그인이 필요합니다.")

        // 6자리 코드 생성
        val code = UUID.randomUUID()
            .toString()
            .replace("-", "")
            .take(6)
            .uppercase()

        val expiresAt = System.currentTimeMillis() + (48 * 60 * 60 * 1000) // 48시간

        db.collection("invites")
            .document(code)
            .set(
                mapOf(
                    "creatorUid" to uid,
                    "expiresAt" to expiresAt,
                    "used" to false
                )
            )
            .await()
        code
    }

    override suspend fun acceptInvite(code: String): Result<Unit> = safeSuspendCall(
        callName = "acceptInvite",
        "code" to code
    ) {
        val myUid = authRepository.getCurrentUid()
            ?: throw Exception("로그인이 필요합니다.")

        val inviteDoc = db.collection("invites")
            .document(code)
            .get()
            .await()

        // 유효성 검사
        if (!inviteDoc.exists())
            throw Exception("유효하지 않은 코드입니다.")

        val used = inviteDoc.getBoolean("used") ?: false
        if (used)
            throw Exception("이미 사용된 코드입니다.")

        val expiresAt = inviteDoc.getLong("expiresAt") ?: 0L
        if (System.currentTimeMillis() > expiresAt)
            throw Exception("만료된 코드입니다.")

        val creatorUid = inviteDoc.getString("creatorUid") ?: ""
        if (creatorUid == myUid)
            throw Exception("본인 코드는 사용할 수 없습니다.")

        // pair 생성
        val pairId = UUID.randomUUID().toString()
        db.collection("pairs")
            .document(pairId)
            .set(
                mapOf(
                    "pairId" to pairId,
                    "members" to listOf(creatorUid, myUid),
                    "alertHours" to 24,
                    "createdAt" to System.currentTimeMillis()
                )
            )
            .await()

        // 초대 코드 사용 처리
        db.collection("invites")
            .document(code)
            .update("used", true)
            .await()
        Unit
    }

    override fun observeMyFamily(): Flow<Family?> = callbackFlow {
        val uid = authRepository.getCurrentUid()
        if (uid == null) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val listener = db.collection("pairs")
            .whereArrayContains("members", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                val doc = snapshot?.documents?.firstOrNull()
                val family = doc?.let {
                    Family(
                        familyId = it.getString("pairId") ?: "",
                        name = it.getString("name") ?: "",
                        members = it["members"] as? List<String> ?: emptyList(),
                        alertHours = it.getLong("alertHours")?.toInt() ?: 24,
                        createdAt = it.getLong("createdAt") ?: 0L
                    )
                }
                trySend(family)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun getPartnerName(partnerUid: String): Result<String> = safeSuspendCall(
        callName = "getPartnerName",
        "partnerUid" to partnerUid
    ) {
        val doc = db.collection("users")
            .document(partnerUid)
            .get()
            .await()
        doc.getString("name") ?: "가족"
    }
}
