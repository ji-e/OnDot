package com.jie.ondot

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.jie.ondot.feature.auth.AuthScreen
import com.jie.ondot.feature.join.JoinScreen
import com.jie.ondot.pair.PairScreen
import com.jie.ondot.status.StatusScreen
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
            composable(
                route = "join/{uid}",
                arguments = listOf(navArgument("uid") { type = NavType.StringType }),
            ) { backStackEntry ->
                val uid: String = backStackEntry.savedStateHandle["uid"] ?: ""
                JoinScreen(
                    uid = uid,
                    onJoinSuccess = {
                        navController.navigate("pair") {
                            popUpTo("auth") { inclusive = true }
                        }
                    }
                )
            }
            composable("pair") {
                PairScreen()
            }
            composable(
                route = "status/{partnerUid}/{partnerName}",
                arguments = listOf(
                    navArgument("partnerUid") { type = NavType.StringType },
                    navArgument("partnerName") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val partnerUid: String = backStackEntry.savedStateHandle["partnerUid"] ?: ""
                val partnerName: String = backStackEntry.savedStateHandle["partnerName"] ?: ""
                StatusScreen(
                    partnerUid = partnerUid,
                    partnerName = partnerName
                )
            }
        }
    }
}
