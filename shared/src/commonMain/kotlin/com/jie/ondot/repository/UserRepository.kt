package com.jie.ondot.repository

interface UserRepository {
    suspend fun saveName(uid: String, name: String): Result<Unit>
    suspend fun getName(uid: String): Result<String?>
    suspend fun hasName(uid: String): Boolean
}