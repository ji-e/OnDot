package com.jie.ondot.feature.more.memberManagement

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.jie.ondot.base.BackHandlerWrapper
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.ODButton
import com.jie.ondot.component.ODText
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.feature.us.component.InviteCode
import com.jie.ondot.model.FamilyMember
import com.jie.ondot.theme.ColorGray
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MemberManagementScreen(
    navController: NavController,
    viewModel: MemberManagementViewModel = koinViewModel(),
) {
    BaseScreen(
        viewModel = viewModel,
        onSideEffect = { sideEffect ->
            when (sideEffect) {
                is MemberManagementSideEffect.NavigateBack -> navController.popBackStack()
            }
        }
    ) { state ->
        BackHandlerWrapper(enabled = state.isInviteDialogVisible) {
            viewModel.hideInviteDialog()
        }

        MemberManagementContent(
            state = state,
            onBackClick = { viewModel.navigateBack() },
            onInviteClick = { viewModel.createInviteCode() },
            onLeaveFamilyClick = { viewModel.leaveFamily() },
            onDismissInvite = { viewModel.hideInviteDialog() },
            onCopyInviteCode = { viewModel.showSnackbar("초대 코드가 복사되었어요.") }
        )
    }
}

@Composable
private fun MemberManagementContent(
    state: MemberManagementUiState,
    onBackClick: () -> Unit,
    onInviteClick: () -> Unit,
    onLeaveFamilyClick: () -> Unit,
    onDismissInvite: () -> Unit,
    onCopyInviteCode: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            ODTopBar(
                title = TopBarItem.Title("구성원 관리"),
                readingItem = TopBarItem.ReadingItem().copy { onBackClick() }
            )

            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                item {
                    ODText(
                        text = "연결된 구성원",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                    )
                }

                items(state.members) { member ->
                    MemberItem(member = member)
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 24.dp),
                        thickness = 1.dp,
                        color = ColorGray.Gray_100
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(32.dp))

                    ODText(
                        text = "관리",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onLeaveFamilyClick)
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ODText(
                            text = "가족 연결 해제",
                            style = MaterialTheme.typography.bodyLarge,
                            color = ColorGray.Gray_700
                        )
                    }
                }
            }

            ODButton(
                label = "구성원 초대하기",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                onClick = onInviteClick
            )
        }

        // Dim Layer
        AnimatedVisibility(
            visible = state.isInviteDialogVisible,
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
            visible = state.isInviteDialogVisible,
            enter = slideInVertically { it },
            exit = slideOutVertically { it }
        ) {
            InviteCode(
                inviteCode = state.inviteCode,
                onCopy = onCopyInviteCode,
            )
        }
    }
}

@Composable
private fun MemberItem(
    member: FamilyMember,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier.size(40.dp),
            contentAlignment = Alignment.Center
        ) {
            ODText(
                text = member.status?.emoji ?: "∙",
                fontSize = 24.sp
            )
        }

        ODText(
            text = member.name,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = ColorGray.Gray_700
        )
    }
}
