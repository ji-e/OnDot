package com.jie.ondot.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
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
}