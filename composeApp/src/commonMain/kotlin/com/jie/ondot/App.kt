package com.jie.ondot

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.jie.ondot.feature.auth.AuthScreen
import com.jie.ondot.feature.main.MainScreen
import com.jie.ondot.feature.pair.PairScreen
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
                PairScreen(navController = navController)
            }
            composable(
                route = "main/{partnerUid}/{partnerName}",
                arguments = listOf(
                    navArgument("partnerUid") { type = NavType.StringType },
                    navArgument("partnerName") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val partnerUid: String = backStackEntry.savedStateHandle["partnerUid"] ?: ""
                val partnerName: String = backStackEntry.savedStateHandle["partnerName"] ?: ""
                MainScreen(
                    navController = navController,
                    partnerUid = partnerUid,
                    partnerName = partnerName
                )
            }
        }
    }
}
