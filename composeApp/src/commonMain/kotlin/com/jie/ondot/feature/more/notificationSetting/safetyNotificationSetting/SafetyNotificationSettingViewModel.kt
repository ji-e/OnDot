package com.jie.ondot.feature.more.notificationSetting.safetyNotificationSetting

import androidx.lifecycle.viewModelScope
import com.jie.ondot.base.BaseViewModel
import com.jie.ondot.repository.AuthRepository
import com.jie.ondot.repository.FamilyRepository
import com.jie.ondot.repository.SafetySettingsRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SafetyNotificationSettingViewModel(
    private val authRepository: AuthRepository,
    private val familyRepository: FamilyRepository,
    private val safetySettingsRepository: SafetySettingsRepository
) : BaseViewModel<SafetyNotificationSettingUiState>() {

    override val initialState: SafetyNotificationSettingUiState = SafetyNotificationSettingUiState()

    init {
        loadData()
    }

    private fun loadData() {
        val myUid = authRepository.getCurrentUid() ?: return
        reduceState { it.copy(myUid = myUid) }

        viewModelScope.launch {
            familyRepository.observeMyFamily().collectLatest { family ->
                if (family == null) return@collectLatest
                val familyId = family.familyId
                reduceState { it.copy(familyId = familyId) }

                // 멤버 목록 구독
                launch {
                    familyRepository.observeMembersStatus(family.members, includeMe = true)
                        .collectLatest { members ->
                            reduceState { it.copy(members = members) }
                        }
                }

                // 안심 알림 설정 구독
                launch {
                    safetySettingsRepository.observeMySafetySettings(familyId, myUid)
                        .collectLatest { settings ->
                            reduceState { it.copy(settings = settings) }
                        }
                }
            }
        }
    }

    fun updatePermissionStatus(granted: Boolean) {
        reduceState { it.copy(isUsagePermissionGranted = granted) }
    }

    fun requestUsagePermission() {
        postSideEffect { SafetyNotificationSettingSideEffect.OpenUsageSettings }
    }

    fun updateSetting(targetUid: String, enabled: Boolean, thresholdHours: Int) {
        val state = container.uiState.value
        val familyId = state.familyId ?: return
        val myUid = state.myUid ?: return

        viewModelScope.launch {
            safetySettingsRepository.setSafetySetting(
                familyId = familyId,
                myUid = myUid,
                targetUid = targetUid,
                enabled = enabled,
                thresholdHours = thresholdHours
            ).onFailure {
                postSideEffect { SafetyNotificationSettingSideEffect.ShowError("저장 실패") }
            }
        }
    }

    fun navigateBack() {
        postSideEffect { SafetyNotificationSettingSideEffect.NavigateBack }
    }
}
