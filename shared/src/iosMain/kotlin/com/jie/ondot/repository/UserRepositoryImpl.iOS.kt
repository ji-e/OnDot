@file:OptIn(ExperimentalForeignApi::class)

package com.jie.ondot.repository

import cocoapods.FirebaseFirestoreInternal.FIRFirestore
import cocoapods.FirebaseFirestoreInternal.FIRQueryDocumentSnapshot
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class UserRepositoryImpl : UserRepository {

    private val db by lazy { FIRFirestore.firestore() }

    override suspend fun saveName(uid: String, name: String): Result<Unit> =
        suspendCancellableCoroutine { cont ->
            db.collectionWithPath("users")
                .documentWithPath(uid)
                .setData(
                    mapOf("name" to name) as Map<Any?, *>,
                    merge = true
                ) { error ->
                    if (error != null)
                        cont.resume(Result.failure(Exception(error.localizedDescription)))
                    else
                        cont.resume(Result.success(Unit))
                }
        }

    override suspend fun getName(uid: String): Result<String?> =
        suspendCancellableCoroutine { cont ->
            db.collectionWithPath("users")
                .documentWithPath(uid)
                .getDocumentWithCompletion { snapshot, error ->
                    if (error != null)
                        cont.resume(Result.failure(Exception(error.localizedDescription)))
                    else
                        cont.resume(Result.success(snapshot?.data()?.get("name") as? String))
                }
        }

    override suspend fun hasName(uid: String): Boolean =
        getName(uid).getOrNull()?.isNotBlank() == true

    override suspend fun saveNickname(
        myUid: String,
        targetUid: String,
        nickname: String,
    ): Result<Unit> = suspendCancellableCoroutine { cont ->
        db.collectionWithPath("users")
            .documentWithPath(myUid)
            .collectionWithPath("nicknames")
            .documentWithPath(targetUid)
            .setData(
                mapOf("nickname" to nickname) as Map<Any?, *>,
                merge = true
            ) { error ->
                if (error != null)
                    cont.resume(Result.failure(Exception(error.localizedDescription)))
                else
                    cont.resume(Result.success(Unit))
            }
    }

    override suspend fun getNickname(
        myUid: String,
        targetUid: String,
    ): Result<String?> = suspendCancellableCoroutine { cont ->
        db.collectionWithPath("users")
            .documentWithPath(myUid)
            .collectionWithPath("nicknames")
            .documentWithPath(targetUid)
            .getDocumentWithCompletion { snapshot, error ->
                if (error != null)
                    cont.resume(Result.failure(Exception(error.localizedDescription)))
                else
                    cont.resume(Result.success(snapshot?.data()?.get("nickname") as? String))
            }
    }

    override fun observeNicknames(myUid: String): Flow<Map<String, String>> = callbackFlow {
        val listener = db.collectionWithPath("users")
            .documentWithPath(myUid)
            .collectionWithPath("nicknames")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyMap())
                    return@addSnapshotListener
                }
                val documents = snapshot?.documents()?.mapNotNull { it as? FIRQueryDocumentSnapshot }
                val map = documents?.associate {
                    it.documentID to (it.data()["nickname"] as? String ?: "")
                } ?: emptyMap()
                trySend(map)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun updateLastPhoneUsedAt(uid: String, lastUsedAt: Long): Result<Unit> =
        suspendCancellableCoroutine { cont ->
            db.collectionWithPath("users")
                .documentWithPath(uid)
                .setData(
                    mapOf("lastPhoneUsedAt" to lastUsedAt) as Map<Any?, *>,
                    merge = true
                ) { error ->
                    if (error != null)
                        cont.resume(Result.failure(Exception(error.localizedDescription)))
                    else
                        cont.resume(Result.success(Unit))
                }
        }
}
