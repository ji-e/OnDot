package com.jie.ondot.fcm

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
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
        val senderUid = message.data["senderUid"] ?: return
        showNotification(senderName, emoji, senderUid)
    }

    private fun showNotification(senderName: String, emoji: String, senderUid: String) {
        val label = StatusEmoji
            .entries
            .find { it.value == emoji }?.label ?: "안부를 보냈어요"

        // shared 모듈에서는 :composeApp에 있는 MainActivity를 직접 참조할 수 없습니다.
        // 앱의 런처 인텐트를 가져오거나 클래스 이름을 문자열로 지정해야 합니다.
        val intent = packageManager.getLaunchIntentForPackage(packageName)?.apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("senderUid", senderUid)
        } ?: return
        
        val pendingIntent = PendingIntent.getActivity(
            this, 
            0, 
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat
            .Builder(this, "ondot_channel")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("온점")
            .setContentText("$senderName 님이 $label")
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = getSystemService(NOTIFICATION_SERVICE)
                as NotificationManager
        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
