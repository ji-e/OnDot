package com.jie.ondot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.jie.ondot.auth.AuthScreen
import com.jie.ondot.auth.AuthViewModel
import com.jie.ondot.model.AuthState
import com.jie.ondot.pair.PairScreen
import com.jie.ondot.pair.PairViewModel
import com.jie.ondot.status.StatusScreen
import com.jie.ondot.theme.ColorBackground
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun App() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .background(ColorBackground.Background_700)
                .safeContentPadding()
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val authViewModel = koinViewModel<AuthViewModel>()
            val authState by authViewModel.authState.collectAsState(initial = AuthState.Loading)

            when (authState) {
                is AuthState.Unauthenticated, is AuthState.Error -> {
                    AuthScreen(viewModel = authViewModel)
                }

                is AuthState.Authenticated -> {
                    val pairViewModel = koinViewModel<PairViewModel>()
                    val myPair by pairViewModel.myPair.collectAsState(initial = null)

                    if (myPair == null) {
                        // 연결된 가족 없음 → 연결 화면
                        PairScreen(viewModel = pairViewModel)
                    } else {
                        // 연결됨 → 홈 화면
                        val myUid = (authState as AuthState.Authenticated).uid
                        val partnerUid = myPair!!.members.first { it != myUid }

                        StatusScreen(
                            partnerUid = partnerUid,
                            partnerName = "가족"  // 5단계에서 실제 이름으로 교체
                        )
                    }
                }

                is AuthState.Loading -> {
                    Box(Modifier.fillMaxSize(), Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFFC97D5B))
                    }
                }
            }
        }
    }
}
