package com.jie.ondot.feature.pair

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PairScreen(
    viewModel: PairViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val inviteCode by viewModel.inviteCode.collectAsState()
    var inputCode by remember { mutableStateOf("") }
    var showJoinSection by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAF8F4)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(Color(0xFFC97D5B), CircleShape)
            )
            Spacer(Modifier.height(24.dp))
            Text(
                text = "가족과 연결해요",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E2E2E)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "초대 링크를 카톡으로 보내거나\n받은 코드를 입력하세요",
                fontSize = 14.sp,
                color = Color(0xFF8B7355),
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
            Spacer(Modifier.height(40.dp))

            // 초대 코드 생성
            inviteCode?.let { code ->
                Text(
                    text = "초대 코드",
                    fontSize = 12.sp,
                    color = Color(0xFFA0A0A0)
                )
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .background(Color(0xFFF0EBE1), RoundedCornerShape(12.dp))
                        .padding(horizontal = 32.dp, vertical = 16.dp)
                ) {
                    Text(
                        text = code,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFC97D5B),
                        letterSpacing = 6.sp
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "48시간 후 만료돼요",
                    fontSize = 12.sp,
                    color = Color(0xFFA0A0A0)
                )
                Spacer(Modifier.height(24.dp))
            }

            // 초대 코드 생성 버튼
            Button(
                onClick = { viewModel.createInvite() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFC97D5B)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (inviteCode == null) "초대 코드 만들기" else "코드 새로 만들기",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(16.dp))

            // 코드 입력 토글
            Text(
                text = if (!showJoinSection) "받은 코드가 있어요" else "취소",
                fontSize = 14.sp,
                color = Color(0xFF8B7355),
                modifier = Modifier.clickable {
                    showJoinSection = !showJoinSection
                }
            )

            // 코드 입력 섹션
            AnimatedVisibility(visible = showJoinSection) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = inputCode,
                        onValueChange = { if (it.length <= 6) inputCode = it.uppercase() },
                        label = { Text("초대 코드 6자리") },
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Done
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.acceptInvite(inputCode) },
                        enabled = inputCode.length == 6,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF3D6B57)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("연결하기", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // 상태 표시
            Spacer(Modifier.height(16.dp))
            when (val state = uiState) {
                is PairViewModel.UiState.Loading -> CircularProgressIndicator(
                    color = Color(0xFFC97D5B),
                    modifier = Modifier.size(24.dp)
                )

                is PairViewModel.UiState.Error -> Text(
                    text = state.message,
                    color = Color(0xFFE63946),
                    fontSize = 14.sp
                )

                else -> Unit
            }
        }
    }
}
