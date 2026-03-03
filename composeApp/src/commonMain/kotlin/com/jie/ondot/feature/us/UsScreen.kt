package com.jie.ondot.feature.us

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.jie.ondot.base.BackHandlerWrapper
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.feature.us.component.DayAttendance
import com.jie.ondot.feature.us.component.FamilyMemberList
import com.jie.ondot.feature.us.component.InviteCode
import com.jie.ondot.feature.us.component.ThisWeek
import com.jie.ondot.feature.us.component.UsHeader
import com.jie.ondot.model.FamilyMember
import com.jie.ondot.model.Status
import com.jie.ondot.theme.OnDotTheme
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Clock

@Composable
fun UsScreen(
    navController: NavController,
    viewModel: UsViewModel = koinViewModel(),
    onShowBottomBar: (Boolean) -> Unit = {},
) {

    BaseScreen(
        viewModel = viewModel,
    ) { uiState ->

        BackHandlerWrapper(enabled = uiState.isInviteCodeVisible) {
            viewModel.hideInviteCode()
        }

        LaunchedEffect(uiState.isInviteCodeVisible) {
            onShowBottomBar(uiState.isInviteCodeVisible.not())
        }

        val onCopy = remember { { viewModel.showSnackbar("초대 코드가 복사되었어요.") } }

        UsScreenContent(
            uiState = uiState,
            onInvite = viewModel::createInvite,
            onCopy = onCopy,
            onDismissInvite = viewModel::hideInviteCode,
            onMemberClick = { uid ->
                navController.navigate("us/detail/$uid")
            }
        )
    }
}

@Composable
fun UsScreenContent(
    uiState: UsUiState,
    onInvite: () -> Unit,
    onCopy: () -> Unit,
    onDismissInvite: () -> Unit,
    onMemberClick: (String) -> Unit = {},
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            val trailingCustomItem = remember(uiState.familyCount, onInvite) {
                TopBarItem.TrailingCustomItem {
                    UsHeader(
                        modifier = Modifier.padding(start = 20.dp, end = 4.dp),
                        familyCount = uiState.familyCount,
                        onAddFamilyMember = onInvite
                    )
                }
            }
            ODTopBar(
                title = TopBarItem.Title(""),
                readingItem = null,
                trailingCustomItem = trailingCustomItem
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 80.dp)
            ) {
                ThisWeek(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    totalFamilyCount = uiState.familyCount,
                    weeklyAttendance = uiState.weeklyAttendance
                )
                FamilyMemberList(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 20.dp),
                    familyMemberList = uiState.familyMemberList,
                    onMemberClick = onMemberClick
                )

                Spacer(modifier = Modifier.padding(bottom = 32.dp))
            }
        }
        // Dim Layer
        AnimatedVisibility(
            visible = uiState.isInviteCodeVisible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismissInvite
                    )
            )
        }
        AnimatedVisibility(
            modifier = Modifier.align(Alignment.BottomCenter),
            visible = uiState.isInviteCodeVisible,
            enter = slideInVertically { it },
            exit = slideOutVertically { it }
        ) {
            InviteCode(
                inviteCode = uiState.inviteCode,
                onCopy = onCopy,
            )
        }
    }
}

@Preview
@Composable
private fun UsScreenPreview() {
    OnDotTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            UsScreenContent(
                uiState = UsUiState(
                    familyCount = 3,
                    weeklyAttendance = listOf(
                        DayAttendance("월", 3),
                        DayAttendance("화", 1),
                        DayAttendance("수", 0),
                        DayAttendance("목", 3),
                        DayAttendance("금", 2),
                        DayAttendance("토", 3),
                        DayAttendance("오늘", 1)
                    ),
                    familyMemberList = listOf(
                        FamilyMember(
                            uid = "3",
                            name = "나",
                            status = Status(
                                emoji = "😊",
                                sentAt = Clock.System.now().toEpochMilliseconds()
                            )

                        ),
                        FamilyMember(
                            uid = "1",
                            name = "아빠",
                            status = Status(emoji = "😴", sentAt = 1739841600000L)
                        ),
                        FamilyMember(
                            uid = "2",
                            name = "엄마",
                        ),

                        ),
                ),
                onInvite = {},
                onCopy = {},
                onDismissInvite = {}
            )
        }
    }
}
