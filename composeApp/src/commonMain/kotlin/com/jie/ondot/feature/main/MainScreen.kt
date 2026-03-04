package com.jie.ondot.feature.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.jie.ondot.component.bottomNav.BottomNavItem
import com.jie.ondot.component.bottomNav.BottomNavigation
import com.jie.ondot.feature.home.HomeScreen
import com.jie.ondot.feature.more.MoreScreen
import com.jie.ondot.feature.trace.TraceScreen
import com.jie.ondot.feature.us.UsScreen
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MainScreen(
    navController: NavController,
    myUid: String,
    viewModel: MainViewModel = koinViewModel(),
) {
    val uiState by viewModel.container.uiState.collectAsState()
    var isBottomBarVisible by remember { mutableStateOf(true) }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize()
        ) { _ ->
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                when (uiState.selectedItem) {
                    BottomNavItem.Home -> {
                        HomeScreen(
                            navController = navController,
                            onShowBottomBar = { isBottomBarVisible = it }
                        )
                    }

                    BottomNavItem.Trace -> {
                        TraceScreen(
                            navController = navController,
                        )
                    }

                    BottomNavItem.Us -> {
                        UsScreen(
                            navController = navController,
                            onShowBottomBar = { isBottomBarVisible = it }
                        )
                    }

                    BottomNavItem.More -> {
                        MoreScreen(
                            navController = navController
                        )
                    }
                }
            }
        }

        // BottomNavigation을 Scaffold 외부의 Box Overlay로 배치하여 컨텐츠 크기 변화를 방지합니다.
        AnimatedVisibility(
            modifier = Modifier.align(Alignment.BottomCenter),
            visible = isBottomBarVisible,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it })
        ) {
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
    }
}
