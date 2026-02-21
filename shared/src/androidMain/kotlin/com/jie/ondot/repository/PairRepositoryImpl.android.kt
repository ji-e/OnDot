package com.jie.ondot.repository


import com.google.firebase.firestore.FirebaseFirestore
import com.jie.ondot.model.Pair
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class PairRepositoryImpl(
    private val authRepository: AuthRepository,
) : PairRepository {

    private val db = FirebaseFirestore.getInstance()

    override suspend fun createInviteCode(): Result<String> {
        val uid = authRepository.getCurrentUid()
            ?: return Result.failure(Exception("로그인 필요"))

        return try {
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

            Result.success(code)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun acceptInvite(code: String): Result<Unit> {
        val myUid = authRepository.getCurrentUid()
            ?: return Result.failure(Exception("로그인 필요"))

        return try {
            val inviteDoc = db.collection("invites")
                .document(code)
                .get()
                .await()

            // 유효성 검사
            if (!inviteDoc.exists())
                return Result.failure(Exception("유효하지 않은 코드예요"))

            val used = inviteDoc.getBoolean("used") ?: false
            if (used)
                return Result.failure(Exception("이미 사용된 코드예요"))

            val expiresAt = inviteDoc.getLong("expiresAt") ?: 0L
            if (System.currentTimeMillis() > expiresAt)
                return Result.failure(Exception("만료된 코드예요"))

            val creatorUid = inviteDoc.getString("creatorUid") ?: ""
            if (creatorUid == myUid)
                return Result.failure(Exception("본인 코드는 사용할 수 없어요"))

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

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeMyPair(): Flow<Pair?> = callbackFlow {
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
                val pair = doc?.let {
                    Pair(
                        pairId = it.getString("pairId") ?: "",
                        members = it["members"] as? List<String> ?: emptyList(),
                        alertHours = it.getLong("alertHours")?.toInt() ?: 24,
                        createdAt = it.getLong("createdAt") ?: 0L
                    )
                }
                trySend(pair)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun getPartnerName(partnerUid: String): Result<String> {
        return try {
            val doc = db.collection("users")
                .document(partnerUid)
                .get()
                .await()
            val name = doc.getString("name") ?: "가족"
            Result.success(name)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}