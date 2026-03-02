package com.jie.ondot.feature.invite

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.jie.ondot.base.BaseScreen
import com.jie.ondot.component.ODText
import com.jie.ondot.component.topbar.ODTopBar
import com.jie.ondot.component.topbar.TopBarItem
import com.jie.ondot.feature.invite.component.CreateInviteCodeSection
import com.jie.ondot.feature.invite.component.InviteDots
import com.jie.ondot.feature.invite.component.InviteHeader
import com.jie.ondot.feature.invite.component.ReceivedInviteCodeSection
import com.jie.ondot.theme.noRippleClickable
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun InviteScreen(
    navController: NavController,
    viewModel: InviteViewModel = koinViewModel(),
) {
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
            modifier = Modifier.fillMaxSize()
        ) {
            ODTopBar(
                title = TopBarItem.Title(""),
                readingItem = null
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 32.dp)
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
            ) {
                Spacer(Modifier.height(100.dp))

                InviteDots()

                InviteHeader()

                if (uiState.inviteSection == InviteSection.CreateInviteCode) {
                    CreateInviteCodeSection(
                        inviteCode = uiState.inviteCode,
                        onCreateInviteCode = viewModel::createInvite,
                        onCopy = { viewModel.showSnackbar("초대 코드가 복사되었어요.") }
                    )
                } else {
                    ReceivedInviteCodeSection(
                        error = uiState.codeInputError,
                        onConnect = viewModel::joinFamily
                    )
                }

                Spacer(Modifier.height(16.dp))

                ODText(
                    text = if (uiState.inviteSection == InviteSection.CreateInviteCode) "받은 코드가 있어요" else "취소",
                    modifier = Modifier.noRippleClickable(onClick = viewModel::toggleInviteSection)
                )

                Spacer(Modifier.height(32.dp))
            }
        }
    }
}