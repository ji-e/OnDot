package com.jie.ondot

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.jie.ondot.component.ODDialog
import com.jie.ondot.feature.auth.AuthScreen
import com.jie.ondot.feature.main.MainScreen
import com.jie.ondot.feature.invite.InviteScreen
import com.jie.ondot.feature.more.accountSetting.AccountSettingScreen
import com.jie.ondot.feature.more.memberManagement.MemberManagementScreen
import com.jie.ondot.feature.more.notice.NoticeScreen
import com.jie.ondot.feature.more.notificationSetting.NotificationSettingScreen
import com.jie.ondot.feature.more.notificationSetting.breakReminder.BreakReminderScreen
import com.jie.ondot.feature.more.notificationSetting.dndNotificationSetting.DnDNotificationSettingScreen
import com.jie.ondot.feature.more.notificationSetting.safetyNotificationSetting.SafetyNotificationSettingScreen
import com.jie.ondot.feature.more.policy.PolicyScreen
import com.jie.ondot.feature.us.detail.UsDetailScreen
import com.jie.ondot.feature.us.setting.UsSettingScreen
import com.jie.ondot.theme.OnDotTheme
import com.jie.ondot.usecase.CheckVersionUseCase
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun App(initialSenderUid: String? = null) {
    val viewModel: AppViewModel = koinViewModel()
    val versionState by viewModel.versionState.collectAsState()
    var showUpdateDialog by remember { mutableStateOf(false) }

    LaunchedEffect(versionState) {
        if (versionState is CheckVersionUseCase.VersionResult.UpdateAvailable) {
            showUpdateDialog = true
        }
    }

    OnDotTheme {
        val navController = rememberNavController()

        if (showUpdateDialog) {
            val state = versionState as? CheckVersionUseCase.VersionResult.UpdateAvailable
            if (state != null) {
                ODDialog(
                    onDismissRequest = {
                        if (!state.isForce) {
                            showUpdateDialog = false
                        }
                    },
                    title = "업데이트 알림",
                    message = if (state.isForce) {
                        "필수 업데이트가 있습니다.\n계속하려면 업데이트를 진행해주세요."
                    } else {
                        "새로운 버전이 출시되었습니다.\n업데이트 하시겠습니까?"
                    },
                    confirmText = "업데이트",
                    cancelText = if (state.isForce) null else "취소",
                    onConfirm = {
                        getPlatform().openUrl(state.storeUrl)
                    },
                    onCancel = {
                        showUpdateDialog = false
                    },
                    properties = DialogProperties(
                        dismissOnBackPress = !state.isForce,
                        dismissOnClickOutside = !state.isForce
                    )
                )
            }
        }

        LaunchedEffect(initialSenderUid) {
            initialSenderUid?.let { uid ->
                navController.navigate("us/detail/$uid")
            }
        }

        NavHost(
            navController = navController,
            startDestination = "auth"
        ) {
            composable("auth") {
                AuthScreen(navController = navController)
            }
            composable("pair") {
                InviteScreen(navController = navController)
            }
            composable(
                route = "main/{myUid}",
                arguments = listOf(navArgument("myUid") { type = NavType.StringType })
            ) { backStackEntry ->
                val myUid = backStackEntry.savedStateHandle["myUid"] ?: ""
                MainScreen(
                    navController = navController,
                    myUid = myUid
                )
            }
            composable(
                route = "us/detail/{uid}",
                arguments = listOf(navArgument("uid") { type = NavType.StringType })
            ) {
                UsDetailScreen(navController = navController)
            }
            composable(
                route = "us/setting/{uid}?fromAccountSetting={fromAccountSetting}",
                arguments = listOf(
                    navArgument("uid") { type = NavType.StringType },
                    navArgument("fromAccountSetting") {
                        type = NavType.BoolType
                        defaultValue = false
                    }
                )
            ) {
                UsSettingScreen(navController = navController)
            }
            composable("more/memberManagement") {
                MemberManagementScreen(navController = navController)
            }
            composable("more/accountSetting") {
                AccountSettingScreen(navController = navController)
            }
            composable("more/notificationSetting") {
                NotificationSettingScreen(navController = navController)
            }
            composable("more/notificationSetting/safety") {
                SafetyNotificationSettingScreen(navController = navController)
            }
            composable("more/notificationSetting/dnd") {
                DnDNotificationSettingScreen(navController = navController)
            }
            composable("more/notificationSetting/breakReminder") {
                BreakReminderScreen(navController = navController)
            }
            composable("more/policy") {
                PolicyScreen(navController = navController)
            }
            composable("more/notice") {
                NoticeScreen(navController = navController)
            }
        }
    }
}
