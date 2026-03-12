package com.jie.ondot.feature.more

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.ODText
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.feature.more.component.MoreEnum
import com.jie.ondot.feature.more.component.MoreHeaderMenu
import com.jie.ondot.feature.more.component.MoreMenu
import com.jie.ondot.theme.ColorPrimary
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MoreScreen(
    navController: NavController,
    viewModel: MoreViewModel = koinViewModel(),
) {
    val uiState by viewModel.container.uiState.collectAsStateWithLifecycle()

    BaseScreen(
        viewModel = viewModel,
        onSideEffect = { sideEffect ->
            when (sideEffect) {
                is MoreSideEffect.NavigateToSignIn -> {
                    navController.navigate("auth") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
        }
    ) { _ ->
        MoreContent(
            appVersion = uiState.appVersion,
            onAccountSettingClick = { navController.navigate("more/accountSetting") },
            onNotificationSettingClick = { navController.navigate("more/notificationSetting") },
            onPolicyClick = { navController.navigate("more/policy") },
            onNoticeClick = { navController.navigate("more/notice") }
        )
    }
}

@Composable
private fun MoreContent(
    appVersion: String,
    onAccountSettingClick: () -> Unit,
    onNotificationSettingClick: () -> Unit,
    onPolicyClick: () -> Unit,
    onNoticeClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 80.dp)
    ) {
        ODTopBar(
            title = TopBarItem.Title("더보기"),
            readingItem = null
        )

        MoreHeaderMenu(title = "설정")

        MoreEnum.setting.forEach {
            MoreMenu(
                label = it.displayName,
                onClick = {
                    when (it) {
                        MoreEnum.MY_SETTING -> onAccountSettingClick()
                        MoreEnum.SETTING_NOTIFICATION -> onNotificationSettingClick()
                        else -> Unit
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        MoreHeaderMenu(title = "지원")

        MoreEnum.help.forEach {
            MoreMenu(
                label = it.displayName,
                onClick = {
                    when (it) {
                        MoreEnum.NOTICE -> onNoticeClick()
                        MoreEnum.POLICY -> onPolicyClick()
                        else -> Unit
                    }
                }
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 32.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ODText(
                text = "버전",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )

            ODText(
                text = appVersion,
                style = MaterialTheme.typography.bodyLarge,
                color = ColorPrimary.Primary_700,
            )
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}
