package com.jie.ondot.feature.us.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.jie.ondot.component.ODIconButton
import com.jie.ondot.component.ODText
import com.jie.ondot.theme.gangwonFontFamily
import ondot.composeapp.generated.resources.Res
import ondot.composeapp.generated.resources.ic_add

@Composable
fun UsHeader(
    modifier: Modifier = Modifier,
    familyCount: Int,
    onAddFamilyMember: () -> Unit,
) {
    val fontFamily = gangwonFontFamily()
    val rememberedFontFamily = remember(fontFamily) { fontFamily }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ODText(
            text = "우리 ${familyCount}명, 함께하는 중",
            style = MaterialTheme.typography.titleMedium,
            fontFamily = rememberedFontFamily,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )

        ODIconButton(
            iconRes = Res.drawable.ic_add,
            onClick = onAddFamilyMember,
            enabled = familyCount < 4
        )
    }
}