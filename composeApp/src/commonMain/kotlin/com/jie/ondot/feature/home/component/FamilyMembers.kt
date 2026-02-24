package com.jie.ondot.feature.home.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jie.ondot.component.ODText
import com.jie.ondot.model.FamilyMember
import com.jie.ondot.model.Status
import com.jie.ondot.theme.ColorGray
import com.jie.ondot.theme.ColorPrimary

@Composable
fun FamilyMemberList(
    familyMemberList: List<FamilyMember>,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(0.dp, Alignment.CenterHorizontally),
        contentPadding = PaddingValues(horizontal = 32.dp)
    ) {
        items(
            items = familyMemberList,
            key = { it.uid },
        ) { member ->
            FamilyMemberItem(member = member)
        }
    }
}

@Composable
private fun FamilyMemberItem(
    member: FamilyMember,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.width(60.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val hasStatus = member.status != null
        val emoji = member.status?.emoji ?: "∙"

        Box(
            modifier = Modifier.size(40.dp),
            contentAlignment = Alignment.Center
        ) {
            ODText(
                text = emoji,
                style = MaterialTheme.typography.headlineLarge,
                color = if (hasStatus) ColorPrimary.Primary_700 else ColorGray.Gray_300
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        ODText(
            text = member.name,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FamilyMemberListPreview() {
    FamilyMemberList(
        familyMemberList = listOf(
            FamilyMember(
                uid = "1",
                name = "아빠",
                status = Status(emoji = "😊")
            ),
            FamilyMember(
                uid = "2",
                name = "엄마",
            ),
            FamilyMember(
                uid = "3",
                name = "동생",
                status = Status(emoji = "●")
            )
        )
    )
}