package com.jie.ondot.component.bottomNav

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jie.ondot.component.ODText
import com.jie.ondot.theme.ColorBackground
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary
import org.jetbrains.compose.resources.painterResource

@Composable
fun BottomNavigation(
    selectedItem: String,
    onItemSelected: (String) -> Unit = { },
) {
    val navItems = listOf(
        BottomNavItem.Home,
        BottomNavItem.Trace,
        BottomNavItem.Us,
        BottomNavItem.More,
    )

    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
    ) {
        NavigationBar(
            containerColor = ColorBackground.Background_400,
        ) {
            navItems.forEach { item ->
                val isSelected = selectedItem == item.route
                NavigationBarItem(
                    icon = {
                        Icon(
                            painter = painterResource(item.icon),
                            modifier = Modifier.size(24.dp),
                            contentDescription = item.label
                        )
                    },
                    label = {
                        ODText(
                            text = item.label,
                            style = Typography().bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) ColorPrimary.Primary_700 else ColorGray.Gray_500
                        )
                    },
                    selected = isSelected,
                    colors = NavigationBarItemDefaults.colors().copy(
                        selectedIconColor = ColorPrimary.Primary_700,
                        selectedTextColor = ColorPrimary.Primary_700,
                        selectedIndicatorColor = ColorBackground.Background_600,
                        unselectedIconColor = ColorGray.Gray_500,
                        unselectedTextColor = ColorGray.Gray_500,
                    ),
                    onClick = { onItemSelected(item.route) },
                )
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
private fun BottomNavigationPreview() {
    BottomNavigation(selectedItem = BottomNavItem.Home.route)
}


