package com.jie.ondot.feature.more.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jie.ondot.component.ODText
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary
import ondot.composeapp.generated.resources.Res
import ondot.composeapp.generated.resources.ic_keyboard_arrow_right
import org.jetbrains.compose.resources.painterResource


@Composable
fun MoreHeaderMenu(
    modifier: Modifier = Modifier,
    title: String,
) {
    ODText(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = ColorPrimary.Primary_700,
        modifier = Modifier.padding(horizontal = 32.dp)
    )
}

@Composable
fun MoreMenu(
    modifier: Modifier = Modifier,
    more: MoreEnum,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp)
            .padding(start = 32.dp, end = 30.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ODText(
            text = more.displayName,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f)
        )

        Icon(
            painter = painterResource(Res.drawable.ic_keyboard_arrow_right),
            contentDescription = more.displayName,
            modifier = Modifier.size(24.dp),
            tint = ColorGray.Gray_500
        )
    }
}