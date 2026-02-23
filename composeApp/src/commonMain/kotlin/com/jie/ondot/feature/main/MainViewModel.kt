package com.jie.ondot.feature.main

import com.jie.ondot.base.BaseViewModel
import com.jie.ondot.component.bottomNav.BottomNavItem

class MainViewModel : BaseViewModel<MainUiState>() {

    override val initialState: MainUiState = MainUiState()

    fun setPartnerInfo(uid: String, name: String) {
        reduceState { state ->
            state.copy(
                partnerUid = uid,
                partnerName = name
            )
        }
    }

    fun onTabSelected(item: BottomNavItem) {
        reduceState { state ->
            state.copy(selectedItem = item)
        }
    }
}
