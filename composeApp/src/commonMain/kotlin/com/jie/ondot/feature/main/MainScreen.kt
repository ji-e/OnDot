package com.jie.ondot.feature.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.jie.ondot.component.bottomNav.BottomNavigation
import com.jie.ondot.component.bottomNav.BottomNavItem
import com.jie.ondot.feature.home.HomeScreen
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MainScreen(
    navController: NavController,
    partnerUid: String,
    partnerName: String,
    viewModel: MainViewModel = koinViewModel(),
) {
    val uiState by viewModel.container.uiState.collectAsState()

    // 초기 파트너 정보 설정
    LaunchedEffect(partnerUid, partnerName) {
        viewModel.setPartnerInfo(partnerUid, partnerName)
    }

    Scaffold(
        bottomBar = {
            BottomNavigation(
                selectedItem = uiState.selectedItem.route,
                onItemSelected = { route ->
                    val item = when (route) {
                        BottomNavItem.Home.route -> BottomNavItem.Home
                        BottomNavItem.Trace.route -> BottomNavItem.Trace
                        BottomNavItem.Us.route -> BottomNavItem.Us
                        BottomNavItem.More.route -> BottomNavItem.More
                        else -> BottomNavItem.Home
                    }
                    viewModel.onTabSelected(item)
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (uiState.selectedItem) {
                BottomNavItem.Home -> {
                    HomeScreen(
                        partnerUid = partnerUid,
                        partnerName = partnerName
                    )
                }
                BottomNavItem.Trace -> {
                    // TODO: TraceScreen 구현 예정
                }
                BottomNavItem.Us -> {
                    // TODO: UsScreen 구현 예정
                }
                BottomNavItem.More -> {
                    // TODO: MoreScreen 구현 예정
                }
            }
        }
    }
}
