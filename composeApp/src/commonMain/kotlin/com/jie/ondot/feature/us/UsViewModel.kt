package com.jie.ondot.feature.us

import androidx.lifecycle.viewModelScope
import com.jie.ondot.base.BaseViewModel
import com.jie.ondot.feature.us.component.DayAttendance
import com.jie.ondot.model.FamilyMember
import com.jie.ondot.model.Status
import com.jie.ondot.repository.AuthRepository
import com.jie.ondot.repository.FamilyRepository
import com.jie.ondot.repository.StatusRepository
import com.jie.ondot.utils.default
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class UsViewModel(
    private val familyRepository: FamilyRepository,
    private val statusRepository: StatusRepository,
    private val authRepository: AuthRepository,
) : BaseViewModel<UsUiState>() {

    override val initialState: UsUiState = UsUiState()

    init {
        observeFamilyInfo()
    }

    private fun observeFamilyInfo() {
        val myUid = authRepository.getCurrentUid() ?: ""
        viewModelScope.launch {
            familyRepository.observeMyFamily().flatMapLatest { family ->
                if (family == null || family.members.isEmpty()) {
                    flowOf(UsData(0, emptyList(), emptyList()))
                } else {
                    val memberUids = family.members
                    val statusHistoryFlows =
                        memberUids.map { statusRepository.observeMemberHistory(it) }
                    val familyMembersFlow =
                        familyRepository.observeMembersStatus(memberUids, includeMe = true)

                    combine(
                        combine(statusHistoryFlows) { histories -> histories.flatMap { it } },
                        familyMembersFlow
                    ) { allStatusHistory, familyMembers ->
                        val sortedMembers = familyMembers
                            .map { if (it.uid == myUid) it.copy(name = "나") else it }
                            .sortedByDescending { it.uid == myUid }
                        UsData(memberUids.size, allStatusHistory, sortedMembers)
                    }
                }
            }.collectLatest { data ->
                val weeklyAttendance = calculateWeeklyAttendance(data.statuses)
                reduceState { state ->
                    state.copy(
                        familyCount = data.familyCount,
                        weeklyAttendance = weeklyAttendance,
                        familyMemberList = data.members
                    )
                }
            }
        }
    }

    private fun calculateWeeklyAttendance(statuses: List<Status>): List<DayAttendance> {
        val systemTZ = TimeZone.currentSystemDefault()
        val now = Clock.System.now()
        val today = now.toLocalDateTime(systemTZ).date
        val startDate = today.minus(6, DateTimeUnit.DAY)

        // 유효한 날짜 범위 내의 UID를 날짜별로 수집 (HashSet으로 중복 자동 제거)
        val dailyUniqueCheckIns = mutableMapOf<LocalDate, MutableSet<String>>()

        statuses.forEach { status ->
            status.sentAt?.let { sentAt ->
                val date = Instant.fromEpochMilliseconds(sentAt).toLocalDateTime(systemTZ).date
                if (date in startDate..today) {
                    dailyUniqueCheckIns.getOrPut(date) { mutableSetOf() }.add(status.uid)
                }
            }
        }

        val weekDayLabels = listOf("월", "화", "수", "목", "금", "토", "일")

        return List(7) { i ->
            val date = startDate.plus(i, DateTimeUnit.DAY)
            val label = if (date == today) "오늘" else weekDayLabels[date.dayOfWeek.ordinal]
            DayAttendance(
                dayOfWeek = label,
                count = dailyUniqueCheckIns[date]?.size.default()
            )
        }
    }

    fun createInvite() {
        launchWithLoading {
            familyRepository.createInviteCode().handleResult { code ->
                reduceState { state ->
                    state.copy(
                        inviteCode = code,
                        isInviteCodeVisible = true
                    )
                }
            }
        }
    }

    fun hideInviteCode() {
        reduceState { state ->
            state.copy(isInviteCodeVisible = false)
        }
    }

    private data class UsData(
        val familyCount: Int,
        val statuses: List<Status>,
        val members: List<FamilyMember>,
    )
}
