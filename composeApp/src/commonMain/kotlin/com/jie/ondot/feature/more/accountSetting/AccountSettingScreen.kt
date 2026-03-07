package com.jie.ondot.feature.more.accountSetting

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.ODText
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.theme.ColorGray
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AccountSettingScreen(
    navController: NavController,
    viewModel: AccountSettingViewModel = koinViewModel(),
) {
    BaseScreen(
        viewModel = viewModel,
        onSideEffect = { sideEffect ->
            when (sideEffect) {
                is AccountSettingSideEffect.NavigateBack -> navController.popBackStack()
            }
        }
    ) { state ->
        AccountSettingContent(
            onBackClick = { viewModel.navigateBack() },
            onLogoutClick = { viewModel.logout() },
            onDeleteAccountClick = { viewModel.deleteAccount() }
        )
    }
}

@Composable
private fun AccountSettingContent(
    onBackClick: () -> Unit,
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
                ODText(
                    text = "계정 관리",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                )

                SettingItem(
                    text = "로그아웃",
                    onClick = onLogoutClick
                )

                Spacer(modifier = Modifier.height(16.dp))

                SettingItem(
                    text = "서비스 탈퇴",
                    onClick = onDeleteAccountClick,
                    color = ColorGray.Gray_400
                )
            }
        }
    }
}

@Composable
private fun SettingItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: androidx.compose.ui.graphics.Color = ColorGray.Gray_700,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ODText(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = color
        )
    }
}
