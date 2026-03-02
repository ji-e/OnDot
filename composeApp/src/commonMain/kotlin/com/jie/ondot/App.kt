package com.jie.ondot

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.jie.ondot.feature.auth.AuthScreen
import com.jie.ondot.feature.main.MainScreen
import com.jie.ondot.feature.invite.InviteScreen
import com.jie.ondot.feature.us.detail.UsDetailScreen
import com.jie.ondot.theme.OnDotTheme

@Composable
fun App() {
    OnDotTheme {
        val navController = rememberNavController()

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
        }
    }
}
