package com.jie.ondot.feature.more.notificationSetting.breakReminder

import androidx.lifecycle.viewModelScope
import com.jie.ondot.base.BaseViewModel
import com.jie.ondot.model.BreakReminderSetting
import com.jie.ondot.repository.AuthRepository
import com.jie.ondot.repository.BreakReminderRepository
import com.jie.ondot.repository.FamilyRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class BreakReminderViewModel(
    private val authRepository: AuthRepository,
    private val familyRepository: FamilyRepository,
    private val breakReminderRepository: BreakReminderRepository
) : BaseViewModel<BreakReminderUiState>() {

    private var familyId: String? = null
    private var myUid: String? = null

    override val initialState: BreakReminderUiState = BreakReminderUiState()

    init {
        loadData()
    }

    private fun loadData() {
        myUid = authRepository.getCurrentUid() ?: return

        viewModelScope.launch {
            familyRepository.observeMyFamily().collectLatest { family ->
                familyId = family?.familyId
                val currentFamilyId = familyId
                val currentMyUid = myUid

                if (currentFamilyId != null && currentMyUid != null) {
                    breakReminderRepository.observeBreakReminderSetting(currentFamilyId, currentMyUid)
                        .collectLatest { settings ->
                            reduceState { state ->
                                state.copy(settings = settings ?: BreakReminderSetting())
                            }
                        }
                }
            }
        }
    }

    fun navigateBack() {
        postSideEffect { BreakReminderSideEffect.NavigateBack }
    }

    fun updateSetting(
        enabled: Boolean,
        startDate: Long,
        endDate: Long,
    ) {
        val currentFamilyId = familyId ?: return
        val currentMyUid = myUid ?: return

        launchWithLoading {
            breakReminderRepository.setBreakReminderSetting(
                familyId = currentFamilyId,
                myUid = currentMyUid,
                enabled = enabled,
                startDate = startDate,
                endDate = endDate
            ).handleResult {
                showSnackbar("저장되었습니다.")
            }
        }
    }
}
