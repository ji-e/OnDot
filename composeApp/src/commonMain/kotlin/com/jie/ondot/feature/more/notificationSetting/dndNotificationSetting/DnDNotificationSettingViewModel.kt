package com.jie.ondot.feature.more.notificationSetting.dndNotificationSetting

import androidx.lifecycle.viewModelScope
import com.jie.ondot.base.BaseViewModel
import com.jie.ondot.repository.AuthRepository
import com.jie.ondot.repository.FamilyRepository
import com.jie.ondot.repository.DnDSettingsRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class DnDNotificationSettingViewModel(
    private val authRepository: AuthRepository,
    private val familyRepository: FamilyRepository,
    private val dndSettingsRepository: DnDSettingsRepository
) : BaseViewModel<DnDNotificationSettingUiState>() {

    override val initialState: DnDNotificationSettingUiState = DnDNotificationSettingUiState()

    init {
        loadData()
    }

    private fun loadData() {
        val myUid = authRepository.getCurrentUid() ?: return
        reduceState { it.copy(myUid = myUid) }

        viewModelScope.launch {
            familyRepository.observeMyFamily().collectLatest { family ->
                val familyId = family?.familyId
                reduceState { it.copy(familyId = familyId) }

                if (familyId != null) {
                    dndSettingsRepository.observeDnDSetting(familyId, myUid).collectLatest { settings ->
                        reduceState { it.copy(settings = settings) }
                    }
                }
            }
        }
    }

    fun updateSetting(
        enabled: Boolean,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        days: List<Int>
    ) {
        val state = container.uiState.value
        val familyId = state.familyId ?: return
        val myUid = state.myUid ?: return

        launchWithLoading {
            dndSettingsRepository.setDnDSetting(
                familyId = familyId,
                myUid = myUid,
                enabled = enabled,
                startHour = startHour,
                startMinute = startMinute,
                endHour = endHour,
                endMinute = endMinute,
                days = days
            ).handleResult {
                showSnackbar("저장되었습니다.")
            }
        }
    }

    fun navigateBack() {
        postSideEffect { DnDNotificationSettingSideEffect.NavigateBack }
    }
}
