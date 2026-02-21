package com.jie.ondot

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.jie.ondot.feature.auth.AuthScreen
import com.jie.ondot.feature.auth.AuthViewModel
import com.jie.ondot.feature.join.JoinScreen
import com.jie.ondot.model.AuthState
import com.jie.ondot.pair.PairScreen
import com.jie.ondot.pair.PairViewModel
import com.jie.ondot.status.StatusScreen
import com.jie.ondot.theme.OnDotTheme
import io.github.aakira.napier.Napier
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun App() {
    OnDotTheme {

        Column(
            modifier = Modifier
                .safeContentPadding()
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val authViewModel = koinViewModel<AuthViewModel>()
            val authState by authViewModel.authState.collectAsState(initial = AuthState.Loading)

            Napier.e(authState.toString())
            when (val state = authState) {
                is AuthState.Unauthenticated, is AuthState.Error -> {
                    AuthScreen(viewModel = authViewModel)
                }

                is AuthState.Authenticated -> {
                    if (state.hasName.not()) {
                        JoinScreen(
                            uid = state.uid,
                            onJoinSuccess = {}
                        )
                    } else {
                        val pairViewModel = koinViewModel<PairViewModel>()
                        val myPair by pairViewModel.myPair.collectAsState(initial = null)

                        if (myPair == null) {
                            PairScreen(viewModel = pairViewModel)
                        } else {
                            val myUid = state.uid
                            val partnerUid = myPair!!.members.first { it != myUid }

                            StatusScreen(
                                partnerUid = partnerUid,
                                partnerName = "가족"
                            )
                        }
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
