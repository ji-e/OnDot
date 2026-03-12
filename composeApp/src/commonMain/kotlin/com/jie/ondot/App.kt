package com.jie.ondot

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.jie.ondot.feature.auth.AuthScreen
import com.jie.ondot.feature.main.MainScreen
import com.jie.ondot.feature.invite.InviteScreen
import com.jie.ondot.feature.more.accountSetting.AccountSettingScreen
import com.jie.ondot.feature.more.memberManagement.MemberManagementScreen
import com.jie.ondot.feature.more.notice.NoticeScreen
import com.jie.ondot.feature.more.notificationSetting.NotificationSettingScreen
import com.jie.ondot.feature.more.notificationSetting.dndNotificationSetting.DnDNotificationSettingScreen
import com.jie.ondot.feature.more.notificationSetting.safetyNotificationSetting.SafetyNotificationSettingScreen
import com.jie.ondot.feature.more.policy.PolicyScreen
import com.jie.ondot.feature.us.detail.UsDetailScreen
import com.jie.ondot.feature.us.setting.UsSettingScreen
import com.jie.ondot.theme.OnDotTheme

@Composable
fun App(initialSenderUid: String? = null) {
    OnDotTheme {
        val navController = rememberNavController()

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
            composable("more/policy") {
                PolicyScreen(navController = navController)
            }
            composable("more/notice") {
                NoticeScreen(navController = navController)
            }
        }
    }
}
