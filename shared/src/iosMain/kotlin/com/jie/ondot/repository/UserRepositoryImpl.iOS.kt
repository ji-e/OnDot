@file:OptIn(ExperimentalForeignApi::class)

package com.jie.ondot.repository

import cocoapods.FirebaseFirestoreInternal.FIRFirestore
import kotlinx.cinterop.ExperimentalForeignApi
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
}