package com.jie.ondot.repository

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import com.jie.ondot.model.BreakReminderSetting
import com.jie.ondot.model.Family
import com.jie.ondot.model.FamilyMember
import com.jie.ondot.model.Status
import com.jie.ondot.utils.default
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FamilyRepositoryImpl(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
) : BaseRepository(), FamilyRepository {

    private val db = FirebaseFirestore.getInstance()

    private suspend fun setFamilyId(uid: String, familyId: String?): Result<Unit> =
        safeSuspendCall("setFamilyId") {
            if (familyId == null) {
                db.collection("users").document(uid)
                    .update("familyId", FieldValue.delete()).await()
            } else {
                db.collection("users").document(uid)
                    .set(mapOf("familyId" to familyId), SetOptions.merge()).await()
            }
        }

    private suspend fun getUserFamilyId(uid: String): String? {
        val snap = db.collection("families")
            .whereArrayContains("members", uid).get().await()
        return snap.documents.firstOrNull()?.getString("familyId")
    }

    override suspend fun createInviteCode(): Result<String> = safeSuspendCall("createInviteCode") {
        val uid = authRepository.getCurrentUid() ?: throw Exception("로그인이 필요합니다")
        val existingFamilyId = getUserFamilyId(uid)

        val code = UUID.randomUUID().toString().replace("-", "").take(6).uppercase()
        val expiresAt = System.currentTimeMillis() + (48 * 60 * 60 * 1000)

        db.collection("invites").document(code).set(
            mapOf(
                "creatorUid" to uid,
                "familyId" to existingFamilyId,
                "expiresAt" to expiresAt,
                "used" to false
            )
        ).await()
        code
    }

    override suspend fun joinFamily(code: String): Result<Unit> =
        safeSuspendCall("joinFamily", "code" to code) {
            val myUid = authRepository.getCurrentUid() ?: throw Exception("로그인이 필요합니다")

            val inviteDoc = db.collection("invites").document(code).get().await()
            if (!inviteDoc.exists()) throw Exception("유효하지 않은 코드입니다")
            if (inviteDoc.getBoolean("used") == true) throw Exception("이미 사용된 코드입니다")
            if (System.currentTimeMillis() > (inviteDoc.getLong("expiresAt")
                    ?: 0L)
            ) throw Exception("만료된 코드입니다")

            val creatorUid = inviteDoc.getString("creatorUid").default()
            if (creatorUid == myUid) throw Exception("본인 코드는 사용할 수 없습니다")

            val existingFamilyId = inviteDoc.getString("familyId")

            if (existingFamilyId != null) {
                // 기존 family 합류
                db.collection("families").document(existingFamilyId)
                    .update("members", FieldValue.arrayUnion(myUid)).await()
                setFamilyId(myUid, existingFamilyId).getOrThrow()
            } else {
                // 신규 family 생성
                val familyId = UUID.randomUUID().toString()
                db.collection("families").document(familyId).set(
                    mapOf(
                        "familyId" to familyId,
                        "name" to "",
                        "members" to listOf(creatorUid, myUid),
                        "alertHours" to 24,
                        "createdAt" to System.currentTimeMillis()
                    )
                ).await()

                setFamilyId(creatorUid, familyId).getOrThrow()
                setFamilyId(myUid, familyId).getOrThrow()
            }

            db.collection("invites").document(code).update("used", true).await()
            Unit
        }

    override fun observeMyFamily(): Flow<Family?> = callbackFlow {
        val uid = authRepository.getCurrentUid()
        if (uid == null) {
            trySend(null); close(); return@callbackFlow
        }

        val listener = db.collection("families")
            .whereArrayContains("members", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null); return@addSnapshotListener
                }
                val doc = snapshot?.documents?.firstOrNull()
                trySend(doc?.let {
                    Family(
                        familyId = it.getString("familyId").default(),
                        name = it.getString("name").default(),
                        members = it.get("members") as? List<String> ?: emptyList(),
                        alertHours = it.getLong("alertHours")?.toInt() ?: 24,
                        createdAt = it.getLong("createdAt") ?: 0L
                    )
                })
            }
        awaitClose { listener.remove() }
    }

    override fun observeMembersStatus(
        memberUids: List<String>,
        includeMe: Boolean,
    ): Flow<List<FamilyMember>> = callbackFlow {
        val myUid = authRepository.getCurrentUid() ?: ""
        val targets = if (includeMe) memberUids else memberUids.filter { it != myUid }
        
        if (targets.isEmpty()) {
            trySend(emptyList()); close(); return@callbackFlow
        }

        val membersMap = mutableMapOf<String, FamilyMember>()
        val baseNamesMap = mutableMapOf<String, String>()
        val nicknamesMap = mutableMapOf<String, String>()
        val listeners = mutableListOf<ListenerRegistration>()

        val nicknameJob = launch {
            userRepository.observeNicknames(myUid).collect { nicknames ->
                nicknamesMap.clear()
                nicknamesMap.putAll(nicknames)
                targets.forEach { uid ->
                    val baseName = baseNamesMap[uid] ?: if (uid == myUid) "나" else "가족"
                    val nickname = nicknamesMap[uid]
                    val finalName = if (!nickname.isNullOrBlank()) nickname else baseName
                    membersMap[uid] = (membersMap[uid] ?: FamilyMember(uid = uid)).copy(name = finalName)
                }
                trySend(targets.mapNotNull { membersMap[it] })
            }
        }

        targets.forEach { uid ->
            val statusListener = db.collection("users").document(uid)
                .collection("status").document("latest")
                .addSnapshotListener { snap, _ ->
                    val current = membersMap[uid] ?: FamilyMember(uid = uid)
                    membersMap[uid] = current.copy(
                        status = snap?.let {
                            Status(
                                uid = uid,
                                emoji = it.getString("emoji"),
                                sentAt = it.getLong("sentAt")
                            )
                        }
                    )
                    trySend(targets.mapNotNull { membersMap[it] })
                }

            val userListener = db.collection("users").document(uid)
                .addSnapshotListener { snap, _ ->
                    val baseName = snap?.getString("name") ?: if (uid == myUid) "나" else "가족"
                    baseNamesMap[uid] = baseName
                    
                    val nickname = nicknamesMap[uid]
                    val finalName = if (!nickname.isNullOrBlank()) nickname else baseName
                    
                    val current = membersMap[uid] ?: FamilyMember(uid = uid)
                    membersMap[uid] = current.copy(
                        name = finalName,
                        lastSeen = snap?.getLong("lastSeen") ?: 0L
                    )
                    trySend(targets.mapNotNull { membersMap[it] })
                }

            listeners.add(statusListener)
            listeners.add(userListener)
            
            // 휴식 알림 설정 구독 추가
            val familyIdJob = launch {
                observeMyFamily().collectLatest { family ->
                    val familyId = family?.familyId ?: return@collectLatest
                    val breakReminderListener = db.collection("families")
                        .document(familyId)
                        .collection("breakReminderSettings")
                        .document(uid)
                        .addSnapshotListener { snap, _ ->
                            val current = membersMap[uid] ?: FamilyMember(uid = uid)
                            membersMap[uid] = current.copy(
                                breakReminderSetting = snap?.toObject(BreakReminderSetting::class.java)
                            )
                            trySend(targets.mapNotNull { membersMap[it] })
                        }
                    listeners.add(breakReminderListener)
                }
            }
        }

        awaitClose { 
            listeners.forEach { it.remove() }
            nicknameJob.cancel()
        }
    }

    override suspend fun leaveFamily(): Result<Unit> = safeSuspendCall("leaveFamily") {
        val uid = authRepository.getCurrentUid() ?: throw Exception("로그인이 필요합니다")
        val familyId = getUserFamilyId(uid) ?: throw Exception("가족 그룹이 없습니다")

        db.collection("families").document(familyId)
            .update("members", FieldValue.arrayRemove(uid)).await()

        setFamilyId(uid, null).getOrThrow()
        Unit
    }
}
