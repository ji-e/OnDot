package com.jie.ondot.feature.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.feature.home.component.EmojiSelectList
import com.jie.ondot.feature.home.component.FamilyMemberList
import com.jie.ondot.feature.home.component.SendOnDot
import com.jie.ondot.feature.invite.InviteSideEffect
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Clock

@Composable
fun HomeScreen(
    navController: NavController,
    myUid: String,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val sendState by viewModel.sendState.collectAsState()
//    val partnerStatus by viewModel
//        .observePartner(partnerUid)
//        .collectAsState(initial = null)


    BaseScreen(
        viewModel = viewModel,
        onSideEffect = { sideEffect ->
            when (sideEffect) {
                is InviteSideEffect.NavigateToHome -> {
                    navController.navigate("main/${sideEffect.myUid}") {
                        popUpTo("pair") { inclusive = true }
                    }
                }
            }
        }
    ) { uiState ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ODTopBar(
                title = TopBarItem.Title(""),
                readingItem = TopBarItem.ReadingItem().copy (
                    action = viewModel::leaveFamily
                )
            )

            FamilyMemberList(
                familyMemberList = uiState.familyMemberList
            )

            Spacer(modifier = Modifier.weight(1f))

            SendOnDot(
                modifier = Modifier,
                statusEmoji = uiState.statusEmoji ?: uiState.emojiList.first(),
                onTap = {
//                        viewModel.sendStatus()
                }
            )
            Spacer(modifier = Modifier.weight(1.5f))
            EmojiSelectList(
                selectedEmoji = uiState.statusEmoji ?: uiState.emojiList.first(),
                emojiList = uiState.emojiList,
                onSelect = viewModel::updateStatusEmoji
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

fun Long.toRelativeTime(): String {
    val diff = Clock.System.now()
        .toEpochMilliseconds() - this
    val minutes = diff / 60000
    return when {
        minutes < 1 -> "방금 전"
        minutes < 60 -> "${minutes}분 전"
        minutes < 1440 -> "${minutes / 60}시간 전"
        else -> "${minutes / 1440}일 전"
    }
}
