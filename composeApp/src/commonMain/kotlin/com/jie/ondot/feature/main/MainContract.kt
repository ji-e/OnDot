package com.jie.ondot.feature.main

import com.jie.ondot.base.BaseUiState
import com.jie.ondot.component.bottomNav.BottomNavItem

data class MainUiState(
    val selectedItem: BottomNavItem = BottomNavItem.Home,
    val partnerUid: String = "",
    val partnerName: String = "",
) : BaseUiState
