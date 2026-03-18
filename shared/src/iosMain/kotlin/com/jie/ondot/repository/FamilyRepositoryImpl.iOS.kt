package com.jie.ondot.repository

import cocoapods.FirebaseFirestoreInternal.FIRFieldValue
import cocoapods.FirebaseFirestoreInternal.FIRFirestore
import cocoapods.FirebaseFirestoreInternal.FIRListenerRegistrationProtocol
import cocoapods.FirebaseFirestoreInternal.FIRQueryDocumentSnapshot
import com.jie.ondot.model.BreakReminderSetting
import com.jie.ondot.model.Family
import com.jie.ondot.model.FamilyMember
import com.jie.ondot.model.Status
import com.jie.ondot.utils.default
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSDate
import platform.Foundation.NSNull
import platform.Foundation.NSNumber
import platform.Foundation.NSUUID
import platform.Foundation.timeIntervalSince1970
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@OptIn(ExperimentalForeignApi::class)
class FamilyRepositoryImpl(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
) : BaseRepository(), FamilyRepository {

    private val db by lazy { FIRFirestore.firestore() }

    private fun currentTimeMillis(): Long = (NSDate().timeIntervalSince1970 * 1000).toLong()

    private suspend fun getUserFamilyId(uid: String): String? =
        suspendCancellableCoroutine { cont ->
            db.collectionWithPath("families")
                .queryWhereField("members", arrayContains = uid)
                .getDocumentsWithCompletion { snapshot, _ ->
                    val doc = snapshot?.documents()?.firstOrNull() as? FIRQueryDocumentSnapshot
                    cont.resume(doc?.documentID)
                }
        }

    private suspend fun setFamilyId(uid: String, familyId: String?): Result<Unit> =
        safeCallbackCall("setFamilyId") { cont ->
            val data = if (familyId == null) {
                mapOf("familyId" to FIRFieldValue.fieldValueForDelete())
            } else {
                mapOf("familyId" to familyId)
            }
            db.collectionWithPath("users").documentWithPath(uid)
                .setData(data as Map<Any?, *>, merge = true) { error ->
                    if (error != null) cont.resumeWithException(Exception(error.localizedDescription))
                    else cont.resume(Unit)
                }
        }

    override suspend fun createInviteCode(): Result<String> = safeSuspendCall("createInviteCode") {
        val uid = authRepository.getCurrentUid() ?: throw Exception("로그인이 필요합니다")
        val existingFamilyId = getUserFamilyId(uid)

        suspendCancellableCoroutine { cont ->
            val code = NSUUID().UUIDString().replace("-", "").take(6).uppercase()
            val expiresAt = currentTimeMillis() + (48 * 60 * 60 * 1000)

            val data = mapOf<Any?, Any?>(
                "creatorUid" to uid,
                "familyId" to (existingFamilyId ?: NSNull()),
                "expiresAt" to expiresAt,
                "used" to false
            )

            db.collectionWithPath("invites").documentWithPath(code)
                .setData(data as Map<Any?, *>) { error ->
                    if (error != null) cont.resumeWithException(Exception(error.localizedDescription))
                    else cont.resume(code)
                }
        }
    }

    override suspend fun joinFamily(code: String): Result<Unit> =
        safeSuspendCall("joinFamily", "code" to code) {
            val myUid = authRepository.getCurrentUid() ?: throw Exception("로그인이 필요합니다")

            val inviteData = suspendCancellableCoroutine<Map<Any?, Any?>> { cont ->
                db.collectionWithPath("invites").documentWithPath(code)
                    .getDocumentWithCompletion { snap, err ->
                        if (err != null || snap?.exists() != true) {
                            cont.resumeWithException(Exception("유효하지 않은 코드입니다"))
                        } else {
                            cont.resume(
                                snap.data() as? Map<Any?, Any?> ?: throw Exception("유효하지 않은 코드입니다")
                            )
                        }
                    }
            }

            if (inviteData["used"] as? Boolean == true) throw Exception("이미 사용된 코드입니다")
            val expiresAt = (inviteData["expiresAt"] as? NSNumber)?.longValue.default()
            if (currentTimeMillis() > expiresAt) throw Exception("만료된 코드입니다")

            val creatorUid = (inviteData["creatorUid"] as? String).default()
            if (creatorUid == myUid) throw Exception("본인 코드는 사용할 수 없습니다")

            val existingFamilyId = inviteData["familyId"] as? String

            if (existingFamilyId != null) {
                suspendCancellableCoroutine<Unit> { cont ->
                    db.collectionWithPath("families").documentWithPath(existingFamilyId)
                        .updateData(
                            mapOf(
                                "members" to FIRFieldValue.fieldValueForArrayUnion(
                                    listOf(
                                        myUid
                                    )
                                )
                            ) as Map<Any?, *>
                        ) { err ->
                            if (err != null) cont.resumeWithException(Exception(err.localizedDescription))
                            else cont.resume(Unit)
                        }
                }
                setFamilyId(myUid, existingFamilyId).getOrThrow()
            } else {
                val familyId = NSUUID().UUIDString()
                suspendCancellableCoroutine<Unit> { cont ->
                    db.collectionWithPath("families").documentWithPath(familyId)
                        .setData(
                            mapOf(
                                "familyId" to familyId,
                                "name" to "",
                                "members" to listOf(creatorUid, myUid),
                                "alertHours" to 24,
                                "createdAt" to currentTimeMillis()
                            ) as Map<Any?, *>
                        ) { err ->
                            if (err != null) cont.resumeWithException(Exception(err.localizedDescription))
                            else cont.resume(Unit)
                        }
                }
                setFamilyId(creatorUid, familyId).getOrThrow()
                setFamilyId(myUid, familyId).getOrThrow()
            }

            db.collectionWithPath("invites").documentWithPath(code)
                .updateData(mapOf("used" to true) as Map<Any?, *>) { _ -> }

            Unit
        }

    override fun observeMyFamily(): Flow<Family?> = callbackFlow {
        val uid = authRepository.getCurrentUid()
        if (uid == null) {
            trySend(null); close(); return@callbackFlow
        }

        val listener = db.collectionWithPath("families")
            .queryWhereField("members", arrayContains = uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null); return@addSnapshotListener
                }
                val doc = snapshot?.documents()?.firstOrNull() as? FIRQueryDocumentSnapshot
                trySend(doc?.data()?.let {
                    Family(
                        familyId = (it["familyId"] as? String).default(),
                        name = (it["name"] as? String).default(),
                        members = it["members"] as? List<String> ?: emptyList(),
                        alertHours = (it["alertHours"] as? NSNumber)?.intValue?.toInt() ?: 24,
                        createdAt = (it["createdAt"] as? NSNumber)?.longValue.default()
                    )
                })
            }
        awaitClose { (listener as? FIRListenerRegistrationProtocol)?.remove() }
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
        val listeners = mutableListOf<FIRListenerRegistrationProtocol>()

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
            val statusListener = db.collectionWithPath("users")
                .documentWithPath(uid)
                .collectionWithPath("status")
                .documentWithPath("latest")
                .addSnapshotListener { snap, _ ->
                    val current = membersMap[uid] ?: FamilyMember(uid = uid)
                    membersMap[uid] = current.copy(
                        status = snap?.data()?.let { d ->
                            Status(
                                uid = uid,
                                emoji = d["emoji"] as? String,
                                sentAt = (d["sentAt"] as? NSNumber)?.longValue
                            )
                        }
                    )
                    trySend(targets.mapNotNull { membersMap[it] })
                }

            val userListener = db.collectionWithPath("users")
                .documentWithPath(uid)
                .addSnapshotListener { snap, _ ->
                    val baseName = snap?.data()?.get("name") as? String ?: if (uid == myUid) "나" else "가족"
                    baseNamesMap[uid] = baseName
                    
                    val nickname = nicknamesMap[uid]
                    val finalName = if (!nickname.isNullOrBlank()) nickname else baseName
                    
                    val current = membersMap[uid] ?: FamilyMember(uid = uid)
                    membersMap[uid] = current.copy(
                        name = finalName,
                        lastSeen = (snap?.data()?.get("lastSeen") as? NSNumber)?.longValue.default()
                    )
                    trySend(targets.mapNotNull { membersMap[it] })
                }

            (statusListener as? FIRListenerRegistrationProtocol)?.let { listeners.add(it) }
            (userListener as? FIRListenerRegistrationProtocol)?.let { listeners.add(it) }
            
            // 휴식 알림 설정 구독 추가
            val familyIdJob = launch {
                observeMyFamily().collectLatest { family ->
                    val familyId = family?.familyId ?: return@collectLatest
                    val breakReminderListener = db.collectionWithPath("families")
                        .documentWithPath(familyId)
                        .collectionWithPath("breakReminderSettings")
                        .documentWithPath(uid)
                        .addSnapshotListener { snap, _ ->
                            val data = snap?.data() as? Map<String, Any?>
                            val current = membersMap[uid] ?: FamilyMember(uid = uid)
                            membersMap[uid] = current.copy(
                                breakReminderSetting = data?.let { d ->
                                    BreakReminderSetting(
                                        enabled = d["enabled"] as? Boolean ?: false,
                                        startDate = (d["startDate"] as? NSNumber)?.longValue ?: 0L,
                                        endDate = (d["endDate"] as? NSNumber)?.longValue ?: 0L
                                    )
                                }
                            )
                            trySend(targets.mapNotNull { membersMap[it] })
                        }
                    (breakReminderListener as? FIRListenerRegistrationProtocol)?.let { listeners.add(it) }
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

        suspendCancellableCoroutine<Unit> { cont ->
            db.collectionWithPath("families").documentWithPath(familyId)
                .updateData(mapOf("members" to FIRFieldValue.fieldValueForArrayRemove(listOf(uid))) as Map<Any?, *>) { err ->
                    if (err != null) cont.resumeWithException(Exception(err.localizedDescription))
                    else cont.resume(Unit)
                }
        }
        setFamilyId(uid, null).getOrThrow()
        Unit
    }
}
