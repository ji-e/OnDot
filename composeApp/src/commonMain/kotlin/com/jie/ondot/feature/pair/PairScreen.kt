package com.jie.ondot.feature.pair

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
import com.jie.ondot.feature.pair.component.CreateInviteCodeSection
import com.jie.ondot.feature.pair.component.PairDots
import com.jie.ondot.feature.pair.component.PairHeader
import com.jie.ondot.feature.pair.component.ReceivedInviteCodeSection
import com.jie.ondot.theme.noRippleClickable
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PairScreen(
    navController: NavController,
    viewModel: PairViewModel = koinViewModel(),
) {
    BaseScreen(
        viewModel = viewModel,
        onSideEffect = { sideEffect ->
            when (sideEffect) {
                is PairSideEffect.NavigateToStatus -> {
                    navController.navigate("status/${sideEffect.partnerUid}/${sideEffect.partnerName}") {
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
            ) {
                Spacer(Modifier.height(100.dp))

                PairDots()

                PairHeader()

                if (uiState.pairSection == PairSection.CreateInviteCode) {
                    CreateInviteCodeSection(
                        inviteCode = uiState.inviteCode,
                        onCreateInviteCode = viewModel::createInvite,
                        onCopy = { viewModel.showSnackbar("초대 코드가 복사되었어요.") }
                    )
                } else {
                    ReceivedInviteCodeSection(
                        error = uiState.codeInputError,
                        onConnect = viewModel::acceptInvite
                    )
                }

                Spacer(Modifier.height(16.dp))

                ODText(
                    text = if (uiState.pairSection == PairSection.CreateInviteCode) "받은 코드가 있어요" else "취소",
                    modifier = Modifier.noRippleClickable(onClick = viewModel::togglePairSection)
                )

                Spacer(Modifier.height(32.dp))
            }
        }
    }
}