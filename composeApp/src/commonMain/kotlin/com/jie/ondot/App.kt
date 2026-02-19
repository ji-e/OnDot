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
                    StatusScreen(
                        partnerUid = "임시uid",   // 4단계 가족연결 완성 후 교체
                        partnerName = "엄마"       // 임시
                    )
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
