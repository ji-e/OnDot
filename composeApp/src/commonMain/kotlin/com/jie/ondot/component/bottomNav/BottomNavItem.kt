package com.jie.ondot.component.bottomNav

import ondot.composeapp.generated.resources.Res
import ondot.composeapp.generated.resources.ic_circle
import ondot.composeapp.generated.resources.ic_history
import ondot.composeapp.generated.resources.ic_menu
import ondot.composeapp.generated.resources.ic_workspaces
import org.jetbrains.compose.resources.DrawableResource

/**
 * Bottom Navigation 항목을 정의하는 sealed class
 */
sealed class BottomNavItem(
    val route: String,
    val label: String,
    val icon: DrawableResource,
) {
    object Home : BottomNavItem(
        route = "home",
        label = "홈",
        icon = Res.drawable.ic_circle
    )

    object Trace : BottomNavItem(
        route = "trace",
        label = "흔적",
        icon = Res.drawable.ic_history
    )

    object Us : BottomNavItem(
        route = "us",
        label = "우리",
        icon = Res.drawable.ic_workspaces
    )

    object More : BottomNavItem(
        route = "more",
        label = "더보기",
        icon = Res.drawable.ic_menu
    )
}