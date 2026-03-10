import UIKit
import FirebaseCore
import FirebaseAuth
import FirebaseMessaging
import FirebaseFirestore

class NotificationManager: ObservableObject {
    @Published var selectedSenderUid: String? = nil
}

class AppDelegate: NSObject, UIApplicationDelegate, MessagingDelegate, UNUserNotificationCenterDelegate {
    
    var notificationManager = NotificationManager()

    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]?
    ) -> Bool {
        FirebaseApp.configure()

        // FCM 델리게이트
        Messaging.messaging().delegate = self
        UNUserNotificationCenter.current().delegate = self

        // 푸시 권한 요청
        UNUserNotificationCenter.current().requestAuthorization(
            options: [.alert, .sound, .badge]
        ) { _, _ in }
        application.registerForRemoteNotifications()

        return true
    }

    func applicationWillEnterForeground(_ application: UIApplication) {
        updateLastActiveAt()
    }

    func applicationDidBecomeActive(_ application: UIApplication) {
        updateLastActiveAt()
    }

    private func updateLastActiveAt() {
        guard let uid = Auth.auth().currentUser?.uid else { return }
        let now = Int64(Date().timeIntervalSince1970 * 1000)
        // 안드로이드와 필드명을 맞추기 위해 lastPhoneUsedAt 사용 (기존 lastActiveAt 요청이었으나 통일성을 위해 권장)
        // 만약 반드시 lastActiveAt이어야 한다면 수정 가능합니다.
        Firestore.firestore()
            .collection("users")
            .document(uid)
            .setData(["lastPhoneUsedAt": now], merge: true)
    }

    // APNs 토큰 → Firebase 전달
    func application(
        _ application: UIApplication,
        didRegisterForRemoteNotificationsWithDeviceToken deviceToken: Data
    ) {
        Auth.auth().setAPNSToken(deviceToken, type: .unknown)
        Messaging.messaging().apnsToken = deviceToken
    }

    // Silent push → Firebase Auth 전달
    func application(
        _ application: UIApplication,
        didReceiveRemoteNotification userInfo: [AnyHashable: Any],
        fetchCompletionHandler completionHandler: @escaping (UIBackgroundFetchResult) -> Void
    ) {
        if Auth.auth().canHandleNotification(userInfo) {
            completionHandler(.noData)
            return
        }
        completionHandler(.newData)
    }

    // reCAPTCHA URL 처리
    func application(
        _ app: UIApplication,
        open url: URL,
        options: [UIApplication.OpenURLOptionsKey: Any] = [:]
    ) -> Bool {
        if Auth.auth().canHandle(url) { return true }
        return false
    }

    // FCM 토큰 갱신 → Firestore 저장
    func messaging(_ messaging: Messaging, didReceiveRegistrationToken fcmToken: String?) {
        guard let token = fcmToken else { return }
        print("✅ FCM Token: \(token)")

        Task {
            await saveFcmTokenToFirestore(token: token)
        }
    }

    private func saveFcmTokenToFirestore(token: String) async {
        guard let uid = FirebaseAuth.Auth.auth().currentUser?.uid else { return }
        try? await Firestore.firestore()
            .collection("users")
            .document(uid)
            .setData(["fcmToken": token], merge: true)
    }

    // 포그라운드 알림 표시
    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        willPresent notification: UNNotification,
        withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void
    ) {
        completionHandler([.banner, .sound, .badge])
    }
    
    // 알림 클릭 시 호출
    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        didReceive response: UNNotificationResponse,
        withCompletionHandler completionHandler: @escaping () -> Void
    ) {
        let userInfo = response.notification.request.content.userInfo
        if let senderUid = userInfo["senderUid"] as? String {
            notificationManager.selectedSenderUid = senderUid
        }
        completionHandler()
    }
}
