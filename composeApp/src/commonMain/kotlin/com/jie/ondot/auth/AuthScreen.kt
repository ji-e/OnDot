package com.jie.ondot.auth

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.koinInject

@Composable
fun AuthScreen(
    viewModel: AuthViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            // 로고 점
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(Color(0xFFC97D5B), CircleShape)
            )

            Spacer(Modifier.height(32.dp))

            Text(
                text = "온점",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E2E2E)
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "전화번호로 시작해요",
                fontSize = 15.sp,
                color = Color(0xFF8B7355)
            )

            Spacer(Modifier.height(48.dp))

            when (val state = uiState) {
                is AuthViewModel.UiState.PhoneInput -> PhoneInputSection(
                    onSendCode = { viewModel.sendCode(it) }
                )
                is AuthViewModel.UiState.CodeInput -> CodeInputSection(
                    onVerify = { code -> viewModel.verifyCode(state.verificationId, code) }
                )
                is AuthViewModel.UiState.Loading -> CircularProgressIndicator(
                    color = Color(0xFFC97D5B)
                )
                is AuthViewModel.UiState.Error -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = state.message,
                            color = Color(0xFFE63946),
                            fontSize = 14.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { viewModel.resetState() }) {
                            Text("다시 시도")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PhoneInputSection(onSendCode: (String) -> Unit) {
    var phone by remember { mutableStateOf("") }

    OutlinedTextField(
        value = phone,
        onValueChange = { phone = it },
        label = { Text("전화번호") },
        placeholder = { Text("010-0000-0000") },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Phone,
            imeAction = ImeAction.Done
        ),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(16.dp))

    Button(
        onClick = { onSendCode(phone) },
        modifier = Modifier.fillMaxWidth().height(52.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFC97D5B)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text("인증 코드 받기", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun CodeInputSection(onVerify: (String) -> Unit) {
    var code by remember { mutableStateOf("") }

    Text(
        text = "문자로 받은 6자리를 입력해주세요",
        fontSize = 14.sp,
        color = Color(0xFF8B7355)
    )

    Spacer(Modifier.height(16.dp))

    OutlinedTextField(
        value = code,
        onValueChange = { if (it.length <= 6) code = it },
        label = { Text("인증 코드") },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done
        ),
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(16.dp))

    Button(
        onClick = { onVerify(code) },
        enabled = code.length == 6,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFC97D5B)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text("확인", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}
