package com.jie.ondot.feature.more.accountSetting

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.ODDialog
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.feature.more.component.MoreMenu
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AccountSettingScreen(
    navController: NavController,
    viewModel: AccountSettingViewModel = koinViewModel(),
) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    BaseScreen(
        viewModel = viewModel,
        onSideEffect = { sideEffect ->
            when (sideEffect) {
                is AccountSettingSideEffect.NavigateBack -> navController.popBackStack()
                is AccountSettingSideEffect.NavigateToAuth -> {
                    navController.navigate("auth") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
        }
    ) { state ->
        AccountSettingContent(
            onBackClick = { viewModel.navigateBack() },
            onNicknameChangeClick = {
                navController.navigate("us/setting/${state.uid}?fromAccountSetting=true") {
                    popUpTo("more") { inclusive = false }
                }
            },
            onLogoutClick = { showLogoutDialog = true },
            onDeleteAccountClick = { showDeleteAccountDialog = true }
        )

        if (showLogoutDialog) {
            ODDialog(
                onDismissRequest = { showLogoutDialog = false },
                title = "로그아웃",
                message = "정말 로그아웃 하시겠습니까?",
                confirmText = "로그아웃",
                onConfirm = {
                    showLogoutDialog = false
                    viewModel.logout()
                },
                onCancel = { showLogoutDialog = false }
            )
        }

        if (showDeleteAccountDialog) {
            ODDialog(
                onDismissRequest = { showDeleteAccountDialog = false },
                title = "서비스 탈퇴",
                message = "정말 탈퇴하시겠습니까?\n탈퇴 시 모든 데이터가 삭제되며\n복구할 수 없습니다.",
                confirmText = "탈퇴하기",
                onConfirm = {
                    showDeleteAccountDialog = false
                    viewModel.deleteAccount()
                },
                onCancel = { showDeleteAccountDialog = false }
            )
        }
    }
}

@Composable
private fun AccountSettingContent(
    onBackClick: () -> Unit,
    onNicknameChangeClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onDeleteAccountClick: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        ODTopBar(
            title = TopBarItem.Title("계정 설정"),
            readingItem = TopBarItem.ReadingItem().copy { onBackClick() }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                MoreMenu(
                    label = "이름 수정",
                    onClick = onNicknameChangeClick
                )
                MoreMenu(
                    label = "로그아웃",
                    onClick = onLogoutClick
                )
                MoreMenu(
                    label = "서비스 탈퇴",
                    onClick = onDeleteAccountClick
                )
            }
        }
    }
}
