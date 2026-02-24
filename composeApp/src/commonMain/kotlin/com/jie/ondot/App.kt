package com.jie.ondot

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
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
            composable("main") {
                MainScreen(navController = navController)
            }
        }
    }
}
