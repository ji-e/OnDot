package com.jie.ondot

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
import com.google.firebase.messaging.FirebaseMessaging
import com.jie.ondot.repository.AuthRepository
import com.jie.ondot.repository.StatusRepository
import com.jie.ondot.repository.UserRepository
import com.jie.ondot.utils.PhoneUsageTracker
import io.github.aakira.napier.DebugAntilog
import io.github.aakira.napier.Napier
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.core.context.loadKoinModules
import org.koin.dsl.module

class MainActivity : ComponentActivity() {

    private val statusRepository: StatusRepository by inject()
    private val authRepository: AuthRepository by inject()
    private val userRepository: UserRepository by inject()
    private var senderUid by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Napier 초기화: 디버그 빌드에서만 로그가 출력되도록 설정
        if (BuildConfig.DEBUG) {
            Napier.base(DebugAntilog())
        }

        loadKoinModules(
            module {
                single<android.app.Activity> { this@MainActivity }
            }
        )

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )

        handleIntent(intent)

        setContent {
            App(initialSenderUid = senderUid)
        }

        // 앱 시작 시 FCM 토큰 저장 (변경된 경우에만)
        checkAndSaveFcmToken()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "ondot_channel",
                "온점 알림",
                NotificationManager.IMPORTANCE_HIGH
            )
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    override fun onResume() {
        super.onResume()
        updateLastPhoneUsedAt()
    }

    private fun updateLastPhoneUsedAt() {
        val tracker = PhoneUsageTracker(this)
        lifecycleScope.launch {
            val uid = authRepository.getCurrentUid() ?: return@launch
            val lastUsed = if (tracker.hasUsagePermission()) {
                tracker.getLastPhoneUsedAt()
            } else {
                System.currentTimeMillis() // 권한 없으면 앱 실행 시간으로 대체
            }
            userRepository.updateLastPhoneUsedAt(uid, lastUsed)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        senderUid = intent?.getStringExtra("senderUid")
    }

    private fun checkAndSaveFcmToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                val prefs = getSharedPreferences("ondot_prefs", Context.MODE_PRIVATE)
                val savedToken = prefs.getString("fcm_token", null)

                if (token != null && token != savedToken) {
                    MainScope().launch {
                        try {
                            statusRepository.saveFcmToken(token)
                            prefs.edit().putString("fcm_token", token).apply()
                            Napier.d("FCM token saved: $token")
                        } catch (e: Exception) {
                            Napier.e("FCM token save failed", e)
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
