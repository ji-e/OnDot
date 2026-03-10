package com.jie.ondot.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import io.github.aakira.napier.Napier
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class UserRepositoryImpl : UserRepository {

    private val db = FirebaseFirestore.getInstance()

    override suspend fun saveName(uid: String, name: String): Result<Unit> {
        return try {
            db.collection("users")
                .document(uid)
                .set(mapOf("name" to name), SetOptions.merge())
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getName(uid: String): Result<String?> {
        return try {
            val doc = db.collection("users").document(uid).get().await()
            Result.success(doc.getString("name"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun hasName(uid: String): Boolean {
        return getName(uid).getOrNull()?.isNotBlank() == true
    }

    override suspend fun saveNickname(
        myUid: String,
        targetUid: String,
        nickname: String
    ): Result<Unit> {
        return try {
            db.collection("users")
                .document(myUid)
                .collection("nicknames")
                .document(targetUid)
                .set(mapOf("nickname" to nickname))
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getNickname(
        myUid: String,
        targetUid: String
    ): Result<String?> {
        return try {
            val doc = db.collection("users")
                .document(myUid)
                .collection("nicknames")
                .document(targetUid)
                .get().await()
            Result.success(doc.getString("nickname"))
        } catch (e: Exception) {
            Napier.e(e.message.toString())
            Result.failure(e)
        }
    }

    // 내 닉네임 목록 전체 구독
    override fun observeNicknames(myUid: String): Flow<Map<String, String>> =
        callbackFlow {
            val listener = db.collection("users")
                .document(myUid)
                .collection("nicknames")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) { trySend(emptyMap()); return@addSnapshotListener }
                    val map = snapshot?.documents?.associate {
                        it.id to (it.getString("nickname") ?: "")
                    } ?: emptyMap()
                    trySend(map)
                }
            awaitClose { listener.remove() }
        }

    override suspend fun updateLastPhoneUsedAt(uid: String, lastUsedAt: Long): Result<Unit> {
        return try {
            db.collection("users")
                .document(uid)
                .set(mapOf("lastPhoneUsedAt" to lastUsedAt), SetOptions.merge())
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}