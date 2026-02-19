package com.jie.ondot.fcm

import android.R
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.jie.ondot.model.StatusEmoji
import com.jie.ondot.repository.StatusRepository
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class OnDotFirebaseMessagingService : FirebaseMessagingService() {

    private val statusRepository: StatusRepository by inject()

    // 토큰 갱신 시 Firestore 업데이트 (변경된 경우에만)
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        
        val prefs = getSharedPreferences("ondot_prefs", Context.MODE_PRIVATE)
        val savedToken = prefs.getString("fcm_token", null)

        if (token != savedToken) {
            MainScope().launch {
                try {
                    statusRepository.saveFcmToken(token)
                    prefs.edit().putString("fcm_token", token).apply()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        // 포그라운드 알림 처리
        val emoji = message.data["emoji"] ?: return
        val senderName = message.data["senderName"] ?: "가족"
        showNotification(senderName, emoji)
    }

    private fun showNotification(senderName: String, emoji: String) {
        val label = StatusEmoji
            .entries
            .find { it.value == emoji }?.label ?: "안부를 보냈어요"

        val notification = NotificationCompat
            .Builder(this, "ondot_channel")
            .setSmallIcon(R.drawable.ic_dialog_info)
            .setContentTitle("온점")
            .setContentText("$senderName 님이 $label")
            .setAutoCancel(true)
            .build()

        val manager = getSystemService(NOTIFICATION_SERVICE)
                as NotificationManager
        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
