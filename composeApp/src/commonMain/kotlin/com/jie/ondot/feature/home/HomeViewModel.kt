package com.jie.ondot.feature.home

import androidx.lifecycle.viewModelScope
import com.jie.ondot.base.BaseViewModel
import com.jie.ondot.model.Emoji
import com.jie.ondot.model.FamilyMember
import com.jie.ondot.model.Status
import com.jie.ondot.repository.AuthRepository
import com.jie.ondot.repository.FamilyRepository
import com.jie.ondot.repository.StatusRepository
import com.jie.ondot.utils.default
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

class HomeViewModel(
    private val statusRepository: StatusRepository,
    private val authRepository: AuthRepository,
    private val familyRepository: FamilyRepository,
) : BaseViewModel<HomeUiState>() {

    override val initialState: HomeUiState = HomeUiState()

    init {
        getEmojiList()
        observeHomeData()
    }

    private fun observeHomeData() {
        viewModelScope.launch {
            val myUid = authRepository.getCurrentUid() ?: return@launch
            combine(
                familyRepository.observeMyFamily(),
                statusRepository.observeMyHistory()
            ) { family, myHistory ->
                Triple(family, myHistory, myUid)
            }.collectLatest { (family, myHistory, myUid) ->
                family?.let { fam ->
                    familyRepository.observeMembersStatus(fam.members).collect { memberList ->
                        val systemTZ = TimeZone.currentSystemDefault()
                        val today = Clock.System.now().toLocalDateTime(systemTZ).date
                        val myTodayStatus = myHistory.firstOrNull {
                            it.sentAt?.let { ts ->
                                Instant.fromEpochMilliseconds(ts).toLocalDateTime(systemTZ).date == today
                            } ?: false
                        }

                        val message = generateWelcomeMessage(myHistory, memberList, myUid)
                        reduceState { state ->
                            state.copy(
                                familyMemberList = memberList,
                                message = message,
                                statusEmoji = myTodayStatus?.let {
                                    Emoji(
                                        emoji = it.emoji.default(),
                                        label = it.emojiLabel.default()
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun generateWelcomeMessage(
        myHistory: List<Status>,
        familyMembers: List<FamilyMember>,
        myUid: String,
    ): String {
        val now = Clock.System.now()
        val systemTZ = TimeZone.currentSystemDefault()
        val today = now.toLocalDateTime(systemTZ).date

        // 1. 계절/월 기반
        val currentMonth = today.month
        val currentDay = today.dayOfMonth
        if (currentMonth == Month.JANUARY && currentDay <= 7) return "새해에도 늘 무사히"
        if (currentMonth == Month.MAY && currentDay in 1..8) return "감사한 마음을 전해볼까요?"
        if (currentMonth == Month.DECEMBER && currentDay >= 25) return "한 해도 함께 무사히 보냈어요"

        // 2. 앱 사용 패턴 (주말)
        if (today.dayOfWeek == DayOfWeek.SATURDAY || today.dayOfWeek == DayOfWeek.SUNDAY) return "오늘은 푹 쉬어요"

        // 내 오늘 기록
        val myTodayHistory = myHistory.filter {
            it.sentAt?.let { ts ->
                Instant.fromEpochMilliseconds(ts).toLocalDateTime(systemTZ).date == today
            } ?: false
        }

        // 3. 안부 횟수/빈도 기반
        if (myTodayHistory.isEmpty()) {
            // 오늘 처음 접속 여부 (마지막 기록이 오늘이 아님)
            val lastSentAt = myHistory.firstOrNull()?.sentAt
            if (lastSentAt != null) {
                val lastDate =
                    Instant.fromEpochMilliseconds(lastSentAt).toLocalDateTime(systemTZ).date
                if (lastDate != today) {
                    val daysBetween = (today.toEpochDays() - lastDate.toEpochDays())
                    if (daysBetween >= 7) return "오랜만이에요, 잘 지냈나요?"
                }
            }

            // 연속 접속 일수 계산 (단순화: 최근 7일 내 기록 확인)
            var continuousDays = 0
            for (i in 0 until 30) {
                val targetDate = today.minus(i, DateTimeUnit.DAY)
                val hasRecord = myHistory.any {
                    it.sentAt?.let { ts ->
                        Instant.fromEpochMilliseconds(ts)
                            .toLocalDateTime(systemTZ).date == targetDate
                    } ?: false
                }
                if (hasRecord) continuousDays++ else if (i > 0) break
            }
            if (continuousDays >= 3) return "${continuousDays}일째 함께하고 있어요"

            return "오늘 하루도 시작해요"
        }

        if (myTodayHistory.size >= 3) return "오늘 유독 다정한 하루네요"

        // 4. 가족 상태 기반
        val othersTodayHistory = familyMembers
            .filter { it.uid != myUid }
            .mapNotNull { it.status }
            .filter {
                it.sentAt?.let { ts ->
                    Instant.fromEpochMilliseconds(ts).toLocalDateTime(systemTZ).date == today
                } ?: false
            }

        if (othersTodayHistory.isNotEmpty()) {
            val latestOtherStatus = familyMembers
                .filter { it.uid != myUid }
                .maxByOrNull { it.status?.sentAt.default() }

            val latestTime = latestOtherStatus?.status?.sentAt.default()
            if (now.toEpochMilliseconds() - latestTime < 10 * 60 * 1000) { // 10분 이내
                return "${latestOtherStatus?.name}님이 먼저 안부를 전했어요"
            }

            if (familyMembers.filter { it.uid != myUid }.all { member ->
                    member.status?.sentAt?.let { ts ->
                        Instant.fromEpochMilliseconds(ts).toLocalDateTime(systemTZ).date == today
                    } ?: false
                }) {
                return "모두의 안부를 받았어요"
            }
        }

        // 오랫동안 아무 안부 없음 (가족 모두 오늘 안 보냄)
        if (othersTodayHistory.isEmpty() && myTodayHistory.size == 1) {
            return "오늘 첫 온점의 주인공이 돼볼까요?"
        }

        // 특정 가족이 오래 안 보냄 (3일 이상)
        familyMembers.filter { it.uid != myUid }.forEach { member ->
            val lastTs = member.status?.sentAt
            if (lastTs != null) {
                val lastDate = Instant.fromEpochMilliseconds(lastTs).toLocalDateTime(systemTZ).date
                if (today.toEpochDays() - lastDate.toEpochDays() >= 3) {
                    return "${member.name}의 안부가 궁금한 날이에요"
                }
            }
        }

        // 늦은 시간
        val currentHour = now.toLocalDateTime(systemTZ).hour
        if (currentHour !in 3..<22) return "오늘 늦게까지 수고했나요?"

        return "오늘 하루도, 무사히"
    }

    fun updateStatusEmoji(emoji: Emoji) {
        reduceState { state ->
            state.copy(statusEmoji = emoji)
        }

        sendStatus(emoji)
    }

    private fun sendStatus(emoji: Emoji) {
        launchWithLoading {
            statusRepository.sendStatus(emoji).handleResult {
                showSnackbar("전송되었습니다.")
            }
        }
    }

    fun logout() {
        launchWithLoading {
            authRepository.signOut()
            postSideEffect { HomeSideEffect.NavigateToSignIn }
        }
    }

    private fun getEmojiList() {
        launchWithLoading {
            statusRepository.getEmojiList().handleResult { emojiList ->
                reduceState { state ->
                    state.copy(emojiList = emojiList)
                }
            }
        }
    }

    fun leaveFamily() {
        launchWithLoading {
            familyRepository.leaveFamily().handleResult {
                postSideEffect { HomeSideEffect.NavigateToSignIn }
            }
        }
    }
}
